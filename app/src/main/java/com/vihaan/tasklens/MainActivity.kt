package com.vihaan.tasklens

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vihaan.tasklens.data.DeviceMonitor
import com.vihaan.tasklens.model.MetricStatus
import com.vihaan.tasklens.model.TelemetryState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF0B1020)
private val Panel = Color(0xFF151D32)
private val Accent = Color(0xFF8DA8FF)
private val Muted = Color(0xFF9AA8C4)
private val BadgeBg = Color(0xFF1E3150)

private enum class AppFilter(val label: String) {
    ALL("All"),
    USER("User"),
    SYSTEM("System")
}

class MainActivity : ComponentActivity() {
    private val monitor by lazy { DeviceMonitor(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val telemetryFlow = remember(monitor) { monitor.observe() }
            val state by telemetryFlow.collectAsStateWithLifecycle(initialValue = TelemetryState())
            var selected by rememberSaveable { mutableIntStateOf(0) }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent,
                    background = Ink,
                    surface = Panel
                )
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Ink,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        NavigationBar(
                            containerColor = Ink,
                            contentColor = Accent,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            NavigationBarItem(
                                selected = selected == 0,
                                onClick = { selected = 0 },
                                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Overview") },
                                label = { Text("Overview") }
                            )
                            NavigationBarItem(
                                selected = selected == 1,
                                onClick = { selected = 1 },
                                icon = { Icon(Icons.Default.Apps, contentDescription = "Apps") },
                                label = { Text("Apps") }
                            )
                            NavigationBarItem(
                                selected = selected == 2,
                                onClick = { selected = 2 },
                                icon = { Icon(Icons.Default.Info, contentDescription = "Diagnostics") },
                                label = { Text("Diagnostics") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .statusBarsPadding()
                    ) {
                        Header(state = state, onRefresh = { monitor.requestRefresh() })
                        if (state.isLoading) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = Accent,
                                trackColor = Panel
                            )
                        }
                        when (selected) {
                            0 -> Overview(state)
                            1 -> AppsScreen(state)
                            else -> DiagnosticsScreen(
                                state = state,
                                onUsageAccess = { monitor.openUsageAccessSettings() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(state: TelemetryState, onRefresh: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "TASKLENS",
                    color = Accent,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Device monitor",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(color = BadgeBg, shape = RoundedCornerShape(50)) {
                Text(
                    "M0 · 0.1.0",
                    color = Accent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh telemetry",
                    tint = Accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        val updatedLabel = state.lastUpdatedMillis?.let { "Updated ${formatTime(it)}" } ?: "Sampling..."
        Text(
            "${Build.MANUFACTURER} ${Build.MODEL}  •  Android ${Build.VERSION.RELEASE}  •  $updatedLabel",
            color = Muted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun Overview(state: TelemetryState) {
    val usedBytes = (state.totalRamBytes - state.availableRamBytes).coerceAtLeast(0)
    val ramPercent = if (state.totalRamBytes > 0) {
        ((usedBytes.toDouble() / state.totalRamBytes.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    } else {
        null
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val cpuValue = when {
                    state.cpuPercent.value != null -> String.format(Locale.US, "%.1f%%", state.cpuPercent.value)
                    state.cpuPercent.status == MetricStatus.UNAVAILABLE -> "N/A"
                    else -> "—"
                }
                MetricCard(
                    title = "CPU",
                    value = cpuValue,
                    subtitle = state.cpuPercent.detail ?: "Source: /proc/stat",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "RAM IN USE",
                    value = if (state.totalRamBytes > 0) "${usedBytes.toGb()} GB" else "—",
                    subtitle = if (ramPercent != null) {
                        "$ramPercent% of ${state.totalRamBytes.toGb()} GB (${state.availableRamBytes.toGb()} GB free)"
                    } else {
                        "Unavailable"
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "BATTERY",
                    value = state.batteryPercent?.let { "$it%" } ?: "N/A",
                    subtitle = state.batteryStatusLabel,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "THERMAL",
                    value = state.thermalStatus,
                    subtitle = "Android thermal status",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item { SectionTitle("Live monitoring") }
        item {
            InfoCard {
                InfoLine(
                    "CPU telemetry",
                    state.cpuPercent.value?.let { String.format(Locale.US, "%.1f%%", it) }
                        ?: state.cpuPercent.detail
                        ?: "Unavailable"
                )
                InfoLine("Total RAM", if (state.totalRamBytes > 0) "${state.totalRamBytes.toGb()} GB" else "Unavailable")
                InfoLine("Available RAM", if (state.totalRamBytes > 0) "${state.availableRamBytes.toGb()} GB" else "Unavailable")
                InfoLine(
                    "Memory pressure",
                    if (state.lowMemory) "Low-memory condition reported" else "No low-memory condition reported"
                )
                InfoLine("Visible processes", state.processes.size.toString())
                InfoLine("Launchable apps", state.apps.size.toString())
            }
        }
        item {
            Text(
                "Important: Android does not grant ordinary apps unrestricted access to other apps' CPU, RAM or process controls. This build reports only data the OS exposes.",
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun AppsScreen(state: TelemetryState) {
    var filter by rememberSaveable { mutableStateOf(AppFilter.ALL) }
    val userCount = remember(state.apps) { state.apps.count { !it.systemApp } }
    val systemCount = remember(state.apps) { state.apps.count { it.systemApp } }
    val filteredApps = remember(state.apps, filter) {
        when (filter) {
            AppFilter.ALL -> state.apps
            AppFilter.USER -> state.apps.filter { !it.systemApp }
            AppFilter.SYSTEM -> state.apps.filter { it.systemApp }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Launchable applications",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
        )
        Text(
            "This is the launcher-visible inventory, not every installed package.",
            color = Muted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 18.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppFilter.entries.forEach { option ->
                val count = when (option) {
                    AppFilter.ALL -> state.apps.size
                    AppFilter.USER -> userCount
                    AppFilter.SYSTEM -> systemCount
                }
                FilterChip(
                    selected = filter == option,
                    onClick = { filter = option },
                    label = { Text("${option.label} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BadgeBg,
                        selectedLabelColor = Accent,
                        labelColor = Muted
                    )
                )
            }
        }
        if (filteredApps.isEmpty()) {
            InfoCard(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    if (state.isLoading) "Loading launcher-visible applications..." else "No applications match the selected filter.",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(app.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(app.packageName, color = Muted, style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (app.systemApp) "SYSTEM" else "USER",
                                color = Accent,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsScreen(state: TelemetryState, onUsageAccess: () -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionTitle("Device diagnostics") }
        item {
            InfoCard {
                InfoLine("App version", "0.1.0-m0")
                state.diagnostics.forEach { (key, value) -> InfoLine(key, value) }
                InfoLine("CPU reading", state.cpuPercent.status.name)
                InfoLine("CPU note", state.cpuPercent.detail ?: "Sampling active")
                InfoLine("Last updated", state.lastUpdatedMillis?.let(::formatTime) ?: "Pending")
            }
        }
        item { SectionTitle("Process visibility") }
        item {
            InfoCard {
                Text(
                    "The process list is best-effort and may be incomplete on modern Android. Per-process memory for other apps is not exposed to ordinary apps.",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall
                )
                if (state.processes.isEmpty()) {
                    Text(
                        "No running app processes reported by ActivityManager.",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    state.processes.take(30).forEach { InfoLine("${it.name} (PID ${it.pid})", it.importance) }
                }
            }
        }
        item { SectionTitle("App usage access") }
        item {
            InfoCard {
                InfoLine("Permission", if (state.usageAccessGranted) "Granted" else "Not granted")
                InfoLine(
                    "Foreground time total, last 24h",
                    state.usageLast24hMillis?.let { "${it / 60_000} minutes" } ?: "Unavailable"
                )
                Button(onClick = onUsageAccess, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Usage Access settings")
                }
                Text(
                    "Grant access only if you want usage statistics. The permission is optional.",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        item {
            Text(
                "No root, Shizuku, accessibility service, force-stop or hidden API is used by this build.",
                color = Muted,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Panel, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun InfoCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(modifier = modifier, color = Panel, shape = RoundedCornerShape(18.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(label, color = Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(
            value,
            color = Color.White,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = Color.White,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp)
    )
}

private fun Long.toGb(): String = String.format(Locale.US, "%.2f", this / (1024.0 * 1024.0 * 1024.0))

private fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(millis))
