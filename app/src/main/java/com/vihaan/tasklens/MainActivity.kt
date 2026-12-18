package com.vihaan.tasklens

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.platform.LocalContext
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

private val Ink = Color(0xFF070B18)
private val Panel = Color(0xFF101A2D)
private val Accent = Color(0xFF42E8FF)
private val AccentBlue = Color(0xFF7187FF)
private val NeonGreen = Color(0xFF67F7B2)
private val Muted = Color(0xFF91A4C2)
private val BadgeBg = Color(0xFF12364A)
private val BorderGlow = Color(0xFF1B7187)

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
            .background(Ink)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "TASKLENS  /  DEVICE HEALTH",
                    color = Accent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Overview",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                color = Color(0xFF10382F),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    "LIVE",
                    color = NeonGreen,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh telemetry",
                    tint = Accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.size(5.dp))
        Text(
            "${Build.MANUFACTURER} ${Build.MODEL}  ·  Android ${Build.VERSION.RELEASE}",
            color = Muted,
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            state.lastUpdatedMillis?.let { "Last updated ${formatTime(it)}" } ?: "Collecting first readings…",
            color = Muted.copy(alpha = 0.75f),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun Overview(state: TelemetryState) {
    val usedBytes = (state.totalRamBytes - state.availableRamBytes).coerceAtLeast(0)
    val ramPercent = if (state.totalRamBytes > 0) {
        ((usedBytes.toDouble() / state.totalRamBytes.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    } else null
    val cpuValue = state.cpuPercent.value
    val cpuText = cpuValue?.let { String.format(Locale.US, "%.1f%%", it) } ?: "—"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CpuHeroCard(
                label = state.cpuMetricLabel,
                value = cpuText,
                detail = state.cpuPercent.detail ?: "Waiting for CPU sample",
                progress = cpuValue?.div(100f)?.coerceIn(0f, 1f) ?: 0f,
                isAvailable = cpuValue != null
            )
        }
        item {
            SectionTitle("System resources")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "MEMORY USED",
                    value = if (ramPercent != null) "$ramPercent%" else "—",
                    subtitle = if (ramPercent != null) "${usedBytes.toGb()} GB of ${state.totalRamBytes.toGb()} GB" else "Reading unavailable",
                    modifier = Modifier.weight(1f),
                    progress = ramPercent?.div(100f)
                )
                MetricCard(
                    title = "BATTERY",
                    value = state.batteryPercent?.let { "$it%" } ?: "—",
                    subtitle = state.batteryStatusLabel,
                    modifier = Modifier.weight(1f),
                    progress = state.batteryPercent?.div(100f)
                )
            }
        }
        item {
            MetricCard(
                title = "THERMAL CONDITION",
                value = state.thermalStatus,
                subtitle = "Android device thermal status",
                modifier = Modifier.fillMaxWidth(),
                progress = null
            )
        }
        item {
            SectionTitle("Live device details")
        }
        item {
            InfoCard {
                InfoLine("CPU metric", state.cpuMetricLabel)
                InfoLine("CPU reading", cpuText)
                InfoLine("Total memory", if (state.totalRamBytes > 0) "${state.totalRamBytes.toGb()} GB" else "Unavailable")
                InfoLine("Available memory", if (state.totalRamBytes > 0) "${state.availableRamBytes.toGb()} GB" else "Unavailable")
                InfoLine("Memory pressure", if (state.lowMemory) "Low-memory warning" else "Normal")
                InfoLine("Visible processes", state.processes.size.toString())
                InfoLine("Launchable apps", state.apps.size.toString())
            }
        }
        item {
            Text(
                "CPU readings are labelled by source. If Android blocks system-wide statistics, TaskLens shows this app's own CPU usage instead—not a fabricated device-wide value.",
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 3.dp)
            )
        }
    }
}

@Composable
private fun CpuHeroCard(
    label: String,
    value: String,
    detail: String,
    progress: Float,
    isAvailable: Boolean
) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF123A58), Color(0xFF142846), Color(0xFF101A2D))
                )
            )
            .border(1.dp, BorderGlow.copy(alpha = 0.75f), shape)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                if (isAvailable) "SAMPLING" else "WAITING",
                color = if (isAvailable) Color(0xFF8FE0BC) else Color(0xFFFFD18A),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            value,
            color = Color.White,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold
        )
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
            color = Accent,
            trackColor = Color.White.copy(alpha = 0.12f)
        )
        Text(detail, color = Color(0xFFB6C4DF), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AppsScreen(state: TelemetryState) {
    var filter by rememberSaveable { mutableStateOf(AppFilter.ALL) }
    var query by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val userCount = remember(state.apps) { state.apps.count { !it.systemApp } }
    val systemCount = remember(state.apps) { state.apps.count { it.systemApp } }
    val filteredApps = remember(state.apps, filter, query) {
        state.apps.filter { app ->
            val matchesFilter = when (filter) {
                AppFilter.ALL -> true
                AppFilter.USER -> !app.systemApp
                AppFilter.SYSTEM -> app.systemApp
            }
            matchesFilter && (app.name.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true))
        }.sortedBy { it.name.lowercase(Locale.ROOT) }
    }

    Column(Modifier.fillMaxSize()) {
        Text("Application library", color = Color.White,
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
        Text("Launcher-visible apps · tap an app to open it",
            color = Muted, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 18.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            singleLine = true, placeholder = { Text("Search apps or package names") },
            leadingIcon = { Icon(Icons.Default.Apps, contentDescription = null, tint = Accent) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent, unfocusedBorderColor = BorderGlow,
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                cursorColor = Accent
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppFilter.entries.forEach { option ->
                val count = when (option) {
                    AppFilter.ALL -> state.apps.size
                    AppFilter.USER -> userCount
                    AppFilter.SYSTEM -> systemCount
                }
                FilterChip(selected = filter == option, onClick = { filter = option },
                    label = { Text("${option.label} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BadgeBg, selectedLabelColor = Accent,
                        labelColor = Muted
                    ))
            }
        }
        if (filteredApps.isEmpty()) {
            InfoCard(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(if (state.isLoading) "Loading applications…" else "No matching applications.",
                    color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(filteredApps, key = { it.packageName }) { app ->
                    Surface(
                        color = Panel, shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.border(1.dp, BorderGlow.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    ) {
                        Row(Modifier.fillMaxWidth().clickable {
                            val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
                            if (launch != null) context.startActivity(launch)
                        }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
                                .background(Brush.linearGradient(listOf(Accent.copy(alpha = 0.25f), AccentBlue.copy(alpha = 0.25f)))),
                                contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Apps, contentDescription = null, tint = Accent)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(app.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(app.packageName, color = Muted, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(if (app.systemApp) "SYSTEM" else "USER",
                                color = if (app.systemApp) AccentBlue else NeonGreen,
                                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    progress: Float? = null
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier.border(1.dp, Color(0xFF2B3853), shape),
        color = Panel,
        shape = shape
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, style = MaterialTheme.typography.labelSmall)
            if (progress != null) {
                LinearProgressIndicator(
                    progress = progress.coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)),
                    color = Accent,
                    trackColor = Color(0xFF2A3550)
                )
            }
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
