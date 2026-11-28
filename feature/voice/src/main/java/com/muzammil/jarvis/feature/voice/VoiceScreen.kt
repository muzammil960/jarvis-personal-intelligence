
package com.muzammil.jarvis.feature.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.components.JarvisIntelligenceCore
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton

@Composable
fun VoiceScreen(
    viewModel: VoiceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.toggleListen()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Voice", style = MaterialTheme.typography.headlineMedium)
        JarvisIntelligenceCore(
            state = state.assistantState,
            audioLevel = state.audioLevel,
            size = 180.dp,
        )
        Text(state.statusMessage, style = MaterialTheme.typography.bodyMedium)
        if (state.partial.isNotBlank()) {
            Text("Heard: ${state.partial}", style = MaterialTheme.typography.titleMedium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JarvisPrimaryButton(
                text = if (state.listening) "Stop" else "Tap to speak",
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) viewModel.toggleListen()
                    else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                modifier = Modifier.weight(1f),
            )
            JarvisSecondaryButton(
                text = "Cancel",
                onClick = viewModel::cancelListen,
                modifier = Modifier.weight(1f),
            )
        }

        JarvisPanel {
            Text("Offline STT (Vosk)", style = MaterialTheme.typography.titleMedium)
            Text(
                "English model ~${VoskModelManager.APPROX_SIZE_MB} MB · License ${VoskModelManager.MODEL_LICENSE}. " +
                    "Roman Urdu aliases work in the command layer; full Urdu ASR is not claimed.",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            Text("Status: ${state.modelState.state} — ${state.modelState.message}")
            if (state.modelState.state == VoskModelState.Downloading && state.modelState.totalBytes > 0) {
                val pct = (state.modelState.bytesDownloaded * 100 / state.modelState.totalBytes).toInt()
                Text("Progress: $pct%")
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JarvisPrimaryButton(
                    text = "Download model",
                    onClick = viewModel::downloadModel,
                    modifier = Modifier.weight(1f),
                    enabled = state.modelState.state != VoskModelState.Downloading &&
                        state.modelState.state != VoskModelState.Ready,
                )
                JarvisSecondaryButton(
                    text = "Remove",
                    onClick = viewModel::deleteModel,
                    modifier = Modifier.weight(1f),
                    enabled = state.modelState.state == VoskModelState.Ready,
                )
            }
        }

        JarvisPanel {
            Text("TTS", style = MaterialTheme.typography.titleMedium)
            Text("Speech rate ${"%.1f".format(state.speechRate)}")
            Slider(
                value = state.speechRate,
                onValueChange = viewModel::setSpeechRate,
                valueRange = 0.5f..2f,
            )
            Text("Pitch ${"%.1f".format(state.pitch)}")
            Slider(
                value = state.pitch,
                onValueChange = viewModel::setPitch,
                valueRange = 0.5f..2f,
            )
            JarvisSecondaryButton(text = "Speak sample", onClick = viewModel::speakSample)
        }

        JarvisPanel {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Wake word “hey jarvis”", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Foreground service. OEM battery savers may interrupt listening.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = state.wakeWordEnabled,
                    onCheckedChange = viewModel::setWakeWordEnabled,
                )
            }
        }

        Text("History", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).height(180.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(state.history) { item ->
                JarvisPanel {
                    Text(item.transcript, style = MaterialTheme.typography.titleSmall)
                    Text(item.reply, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
