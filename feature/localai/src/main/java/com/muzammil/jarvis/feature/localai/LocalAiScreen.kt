
package com.muzammil.jarvis.feature.localai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel

@Composable
fun LocalAiScreen(
    viewModel: LocalAiViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Local AI", style = MaterialTheme.typography.headlineMedium)
        JarvisPanel {
            Text("Standard (default)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Deterministic command registry. Fully offline. No neural model required.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        JarvisPanel {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Advanced Local AI", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Optional GGUF via a llama.cpp-compatible binding. User-initiated download only. " +
                            "Not included in the base APK. Untrusted model output is never executed directly — " +
                            "it must pass the validated command engine.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(checked = state.advancedEnabled, onCheckedChange = viewModel::setAdvanced)
            }
        }
        JarvisPanel {
            Text("Device capacity (live)", style = MaterialTheme.typography.titleMedium)
            Text("Available RAM: ${state.availRamMb} MB")
            Text("Available storage: ${state.availStorageMb} MB")
            Text("Local GGUF present: ${state.modelPresent}")
            Text(
                "Honest status: Advanced inference runtime is architecture-ready; " +
                    "download/run hooks are gated until a verified binding is wired. " +
                    "Standard mode remains the supported path for v1.0.0.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Text(state.status, style = MaterialTheme.typography.bodyMedium)
    }
}
