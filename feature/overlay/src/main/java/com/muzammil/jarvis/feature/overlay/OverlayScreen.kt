
package com.muzammil.jarvis.feature.overlay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton

@Composable
fun OverlayScreen(
    viewModel: OverlayViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val canDraw = viewModel.canDrawOverlays()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Overlays", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Overlays require SYSTEM_ALERT_WINDOW. Touches outside the bubble are not consumed. " +
                "Battery-saving reduces opacity.",
            style = MaterialTheme.typography.bodySmall,
        )
        if (!canDraw) {
            JarvisPanel {
                Text("Overlay permission not granted.")
                JarvisSecondaryButton("Open permission settings", onClick = viewModel::openOverlaySettings)
            }
        }
        JarvisPanel {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Floating MUZAMMIL name", style = MaterialTheme.typography.titleMedium)
                    Text("Movable brand overlay", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = prefs.floatingNameOverlayEnabled && canDraw,
                    onCheckedChange = viewModel::setNameOverlay,
                )
            }
        }
        JarvisPanel {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Assistant bubble", style = MaterialTheme.typography.titleMedium)
                    Text("Tap broadcasts a wake intent to the app", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = prefs.floatingAssistantEnabled && canDraw,
                    onCheckedChange = viewModel::setAssistantOverlay,
                )
            }
        }
        JarvisPanel {
            Text("Opacity ${"%.2f".format(prefs.overlayOpacity)}")
            Slider(value = prefs.overlayOpacity, onValueChange = viewModel::setOpacity, valueRange = 0.3f..1f)
            Text("Size ${"%.2f".format(prefs.overlaySize)}")
            Slider(value = prefs.overlaySize, onValueChange = viewModel::setSize, valueRange = 0.6f..2f)
        }
    }
}
