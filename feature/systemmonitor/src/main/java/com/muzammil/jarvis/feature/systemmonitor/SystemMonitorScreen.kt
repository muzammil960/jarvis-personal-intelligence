
package com.muzammil.jarvis.feature.systemmonitor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.components.JarvisLoading
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel

@Composable
fun SystemMonitorScreen(
    viewModel: SystemMonitorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stats = state.stats

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("System monitor", style = MaterialTheme.typography.headlineMedium)
        Text("Live device metrics · ${state.clock}", style = MaterialTheme.typography.bodySmall)
        if (stats == null) {
            JarvisLoading("Reading device stats…")
            return
        }
        JarvisPanel {
            Text("Battery", style = MaterialTheme.typography.titleMedium)
            Text("${stats.battery.percent}% · charging=${stats.battery.isCharging} · plugged=${stats.battery.plugged}")
        }
        JarvisPanel {
            Text("Memory", style = MaterialTheme.typography.titleMedium)
            Text("${stats.memory.availRamMb} / ${stats.memory.totalRamMb} MB free · used ${stats.memory.usedPercent}%")
        }
        JarvisPanel {
            Text("Storage", style = MaterialTheme.typography.titleMedium)
            val availGb = stats.storage.availBytes / (1024.0 * 1024.0 * 1024.0)
            val totalGb = stats.storage.totalBytes / (1024.0 * 1024.0 * 1024.0)
            Text("%.1f / %.1f GB free · used %d%%".format(availGb, totalGb, stats.storage.usedPercent))
        }
        JarvisPanel {
            Text("Network", style = MaterialTheme.typography.titleMedium)
            Text(
                "connected=${stats.network.connected} · ${stats.network.transport} · validated=${stats.network.validated}",
            )
        }
    }
}
