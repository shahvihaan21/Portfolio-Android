package com.vihaan.tasklens.model

data class Metric<T>(val value: T?, val status: MetricStatus, val detail: String? = null)
enum class MetricStatus { AVAILABLE, UNAVAILABLE, RESTRICTED, ESTIMATED, STALE }

data class ProcessRow(val name: String, val pid: Int, val importance: String)
data class AppRow(val name: String, val packageName: String, val systemApp: Boolean)

data class TelemetryState(
    val isLoading: Boolean = true,
    val cpuPercent: Metric<Float> = Metric(null, MetricStatus.UNAVAILABLE, "Waiting for first CPU sample"),
    val cpuMetricLabel: String = "SYSTEM CPU",
    val totalRamBytes: Long = 0,
    val availableRamBytes: Long = 0,
    val lowMemory: Boolean = false,
    val batteryPercent: Int? = null,
    val charging: Boolean? = null,
    val batteryStatusLabel: String = "Unavailable",
    val thermalStatus: String = "Unknown",
    val cpuSource: String = "/proc/stat (experimental)",
    val lastUpdatedMillis: Long? = null,
    val processes: List<ProcessRow> = emptyList(),
    val apps: List<AppRow> = emptyList(),
    val usageAccessGranted: Boolean = false,
    val usageLast24hMillis: Long? = null,
    val diagnostics: List<Pair<String, String>> = emptyList()
)
