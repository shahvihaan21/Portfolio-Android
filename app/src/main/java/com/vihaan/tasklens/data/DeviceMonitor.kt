package com.vihaan.tasklens.data

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import android.provider.Settings
import com.vihaan.tasklens.model.AppRow
import com.vihaan.tasklens.model.Metric
import com.vihaan.tasklens.model.MetricStatus
import com.vihaan.tasklens.model.ProcessRow
import com.vihaan.tasklens.model.TelemetryState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

class DeviceMonitor(private val context: Context) {
    private val refreshTrigger = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    fun requestRefresh() {
        refreshTrigger.tryEmit(Unit)
    }

    /** Emits telemetry snapshots every second while collected, stopping when collection is cancelled. */
    fun observe(): Flow<TelemetryState> = flow {
        var previousCpu: CpuCounters? = null
        var previousAppCpu: AppCpuSample? = null
        var cachedApps: List<AppRow>? = null
        var lastAppsFetchMillis = 0L

        while (true) {
            val now = System.currentTimeMillis()
            val shouldRefreshApps = cachedApps == null || (now - lastAppsFetchMillis) >= APPS_REFRESH_INTERVAL_MS
            val snapshotResult = readSnapshot(
                previousCpu = previousCpu,
                previousAppCpu = previousAppCpu,
                cachedApps = if (shouldRefreshApps) null else cachedApps
            )
            previousCpu = snapshotResult.latestCpu
            previousAppCpu = snapshotResult.latestAppCpu
            if (shouldRefreshApps) {
                cachedApps = snapshotResult.state.apps
                lastAppsFetchMillis = now
            }
            emit(snapshotResult.state)

            val refreshed = withTimeoutOrNull(SAMPLE_INTERVAL_MS) {
                refreshTrigger.first()
                true
            } ?: false
            if (refreshed) {
                cachedApps = null
            }
        }
    }

    private data class AppCpuSample(val cpuTimeMillis: Long, val elapsedMillis: Long)

    private data class SnapshotResult(
        val state: TelemetryState,
        val latestCpu: CpuCounters?,
        val latestAppCpu: AppCpuSample?
    )

    private suspend fun readSnapshot(
        previousCpu: CpuCounters?,
        previousAppCpu: AppCpuSample?,
        cachedApps: List<AppRow>?
    ): SnapshotResult = withContext(Dispatchers.IO) {
        val activityManager = context.getSystemService(ActivityManager::class.java)
        val memory = ActivityManager.MemoryInfo()
        if (activityManager != null) {
            runCatching { activityManager.getMemoryInfo(memory) }
        }

        val cpuText = runCatching { File("/proc/stat").takeIf { it.canRead() }?.readText() }.getOrNull()
        val currentCpu = cpuText?.let(CpuStatParser::parseAggregate)
        val cpuUsage = if (currentCpu != null && previousCpu != null) {
            CpuStatParser.usagePercent(previousCpu, currentCpu)
        } else null
        val currentAppCpu = AppCpuSample(
            cpuTimeMillis = Process.getElapsedCpuTime(),
            elapsedMillis = SystemClock.elapsedRealtime()
        )
        val appCpuUsage = previousAppCpu?.let { previous ->
            CpuStatParser.processUsagePercent(
                previous.cpuTimeMillis,
                currentAppCpu.cpuTimeMillis,
                previous.elapsedMillis,
                currentAppCpu.elapsedMillis,
                Runtime.getRuntime().availableProcessors()
            )
        }

        val battery = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100 / scale) else null
        val batteryStatusCode = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = when (batteryStatusCode) {
            BatteryManager.BATTERY_STATUS_CHARGING,
            BatteryManager.BATTERY_STATUS_FULL -> true
            BatteryManager.BATTERY_STATUS_DISCHARGING,
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> false
            else -> null
        }
        val batteryStatusLabel = when (batteryStatusCode) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "On battery"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
            else -> "Unavailable"
        }

        val power = context.getSystemService(PowerManager::class.java)
        val thermal = if (power != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when (runCatching { power.currentThermalStatus }.getOrDefault(-1)) {
                PowerManager.THERMAL_STATUS_NONE -> "Normal"
                PowerManager.THERMAL_STATUS_LIGHT -> "Light"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
                PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                else -> "Unknown"
            }
        } else {
            "Unavailable"
        }

        val running = runCatching { activityManager?.runningAppProcesses.orEmpty() }
            .getOrDefault(emptyList())
            .map { p -> ProcessRow(p.processName ?: "Unknown", p.pid, importanceLabel(p.importance)) }
            .sortedBy { it.name }

        val apps = cachedApps ?: loadLaunchableApps()
        val usageGranted = hasUsageAccess()
        val usageTotal = if (usageGranted) queryUsageLast24Hours() else null

        val cpuMetricLabel = if (currentCpu != null) "SYSTEM CPU" else "APP CPU"
        val cpuMetric: Metric<Float> = when {
            cpuUsage != null -> Metric(cpuUsage, MetricStatus.AVAILABLE, "System-wide usage · /proc/stat")
            currentCpu != null -> Metric(null, MetricStatus.STALE, "Collecting system CPU baseline")
            appCpuUsage != null -> Metric(appCpuUsage, MetricStatus.ESTIMATED, "This app only · system-wide CPU access is restricted")
            else -> Metric(null, MetricStatus.STALE, "Collecting CPU baseline")
        }

        val processNote = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "Android restricts visibility; this is not a complete process list"
        } else {
            "Best-effort process list"
        }

        val diagnostics = listOf(
            "Android" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Manufacturer" to Build.MANUFACTURER,
            "Device" to Build.MODEL,
            "Build" to Build.DISPLAY,
            "CPU source" to if (currentCpu != null) "System-wide: /proc/stat" else "Fallback: this app process CPU time",
            "Process visibility" to processNote,
            "Usage access" to if (usageGranted) "Granted" else "Not granted",
            "Own process PID" to Process.myPid().toString()
        )

        val state = TelemetryState(
            isLoading = false,
            cpuPercent = cpuMetric,
            cpuMetricLabel = cpuMetricLabel,
            totalRamBytes = memory.totalMem,
            availableRamBytes = memory.availMem,
            lowMemory = memory.lowMemory,
            batteryPercent = batteryPercent,
            charging = charging,
            batteryStatusLabel = batteryStatusLabel,
            thermalStatus = thermal,
            lastUpdatedMillis = System.currentTimeMillis(),
            processes = running,
            apps = apps,
            usageAccessGranted = usageGranted,
            usageLast24hMillis = usageTotal,
            diagnostics = diagnostics
        )
        SnapshotResult(state = state, latestCpu = currentCpu ?: previousCpu, latestAppCpu = currentAppCpu)
    }

    private fun loadLaunchableApps(): List<AppRow> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return runCatching {
            context.packageManager.queryIntentActivities(intent, 0)
                .mapNotNull { resolve ->
                    val info = resolve.activityInfo?.applicationInfo ?: return@mapNotNull null
                    val label = runCatching { context.packageManager.getApplicationLabel(info).toString() }
                        .getOrDefault(info.packageName)
                    AppRow(label, info.packageName, (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0)
                }
                .distinctBy { it.packageName }
                .sortedBy { it.name.lowercase() }
        }.getOrDefault(emptyList())
    }

    private fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(AppOpsManager::class.java) ?: return false
        val mode = runCatching {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                context.applicationInfo.uid,
                context.packageName
            )
        }.getOrDefault(AppOpsManager.MODE_DEFAULT)
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun queryUsageLast24Hours(): Long? = runCatching {
        val manager = context.getSystemService(UsageStatsManager::class.java) ?: return@runCatching null
        val end = System.currentTimeMillis()
        manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, end - 24 * 60 * 60 * 1000L, end)
            .orEmpty()
            .sumOf { it.totalTimeInForeground }
    }.getOrNull()

    private fun importanceLabel(value: Int): String = when (value) {
        ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND -> "Foreground"
        ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE -> "Visible"
        ActivityManager.RunningAppProcessInfo.IMPORTANCE_PERCEPTIBLE -> "Perceptible"
        ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE -> "Service"
        ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED -> "Cached"
        else -> "Other ($value)"
    }

    fun openUsageAccessSettings(): Boolean = runCatching {
        context.startActivity(
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    }.getOrDefault(false)

    companion object {
        private const val SAMPLE_INTERVAL_MS = 1_000L
        private const val APPS_REFRESH_INTERVAL_MS = 20_000L
    }
}
