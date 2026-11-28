package com.muzammil.jarvis.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.common.Constants
import com.muzammil.jarvis.core.common.model.AssistantState
import com.muzammil.jarvis.core.designsystem.components.JarvisIntelligenceCore
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton
import com.muzammil.jarvis.core.designsystem.components.SectionHeader
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors
import com.muzammil.jarvis.feature.devicecontrol.DeviceStats
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardRoute(
    onOpenAssistant: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val assistantState by viewModel.assistantState.collectAsStateWithLifecycle()
    val recent by viewModel.recentActivity.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val clock by viewModel.clockMillis.collectAsStateWithLifecycle()

    DashboardScreen(
        ownerName = prefs.ownerName.ifBlank { Constants.DEFAULT_OWNER_NAME },
        assistantName = prefs.assistantName,
        assistantState = assistantState,
        stats = stats,
        clockMillis = clock,
        recentActivity = recent.map { "${it.intentId ?: "cmd"}: ${it.resultMessage}" },
        reminderTitles = reminders.take(5).map { it.title },
        formatBytes = viewModel::formatBytes,
        onRefresh = viewModel::refresh,
        onOpenAssistant = onOpenAssistant,
        onOpenSettings = onOpenSettings,
    )
}

@Composable
fun DashboardScreen(
    ownerName: String,
    assistantName: String,
    assistantState: AssistantState,
    stats: DeviceStats?,
    clockMillis: Long,
    recentActivity: List<String>,
    reminderTitles: List<String>,
    formatBytes: (Long) -> String,
    onRefresh: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val timeText = rememberTimeText(clockMillis)
    val greeting = greetingFor(clockMillis, ownerName)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(title = greeting, subtitle = timeText)

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            JarvisIntelligenceCore(
                state = assistantState,
                size = 168.dp,
                modifier = Modifier.semantics {
                    contentDescription = "Jarvis intelligence core state $assistantState"
                },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "$assistantName · ${assistantState.name}",
                style = MaterialTheme.typography.titleMedium,
                color = JarvisColors.ElectricCyan,
            )
        }

        JarvisPanel {
            Text("System status", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            if (stats == null) {
                Text("Reading device sensors…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                StatRow(
                    icon = Icons.Outlined.BatteryChargingFull,
                    label = "Battery",
                    value = buildString {
                        append("${stats.battery.percent}%")
                        if (stats.battery.isCharging) append(" · charging")
                        else if (stats.battery.plugged) append(" · plugged")
                    },
                    progress = stats.battery.percent / 100f,
                )
                StatRow(
                    icon = Icons.Outlined.Memory,
                    label = "Memory",
                    value = "${stats.memory.availRamMb} MB free / ${stats.memory.totalRamMb} MB",
                    progress = stats.memory.usedPercent / 100f,
                )
                StatRow(
                    icon = Icons.Outlined.SdStorage,
                    label = "Storage",
                    value = "${formatBytes(stats.storage.availBytes)} free",
                    progress = stats.storage.usedPercent / 100f,
                )
                StatRow(
                    icon = Icons.Outlined.Wifi,
                    label = "Network",
                    value = if (stats.network.connected) {
                        "${stats.network.transport}${if (stats.network.validated) " · validated" else ""}"
                    } else {
                        "offline"
                    },
                    progress = if (stats.network.connected) 1f else 0f,
                )
            }
        }

        JarvisPanel {
            Text("Quick actions", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            JarvisPrimaryButton(text = "Open assistant", onClick = onOpenAssistant)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JarvisSecondaryButton(
                    text = "Refresh",
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f),
                )
                JarvisSecondaryButton(
                    text = "Settings",
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        JarvisPanel {
            Text("Reminders", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            if (reminderTitles.isEmpty()) {
                Text("No upcoming reminders", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                reminderTitles.forEach { title ->
                    Text("• $title", color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        JarvisPanel {
            Text("Recent activity", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            if (recentActivity.isEmpty()) {
                Text("No commands yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                recentActivity.take(8).forEach { line ->
                    Text(line, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StatRow(
    icon: ImageVector,
    label: String,
    value: String,
    progress: Float,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .semantics { contentDescription = "$label $value" },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                tint = JarvisColors.ElectricCyan,
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = JarvisColors.ElectricCyan,
            trackColor = JarvisColors.Outline,
        )
    }
}

@Composable
private fun rememberTimeText(clockMillis: Long): String {
    val formatter = SimpleDateFormat("EEE, d MMM · HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(clockMillis))
}

private fun greetingFor(clockMillis: Long, ownerName: String): String {
    val hour = SimpleDateFormat("H", Locale.getDefault()).format(Date(clockMillis)).toIntOrNull() ?: 12
    val part = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Welcome back"
    }
    return "$part, $ownerName"
}
