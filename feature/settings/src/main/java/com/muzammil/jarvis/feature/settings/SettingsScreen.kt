package com.muzammil.jarvis.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.muzammil.jarvis.core.common.Constants
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton
import com.muzammil.jarvis.core.designsystem.components.SectionHeader
import com.muzammil.jarvis.core.preferences.UserPreferences

@Composable
fun SettingsRoute(
    onOpenModule: (String) -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    SettingsScreen(
        preferences = prefs,
        onUpdate = viewModel::update,
        onOpenModule = onOpenModule,
    )
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onUpdate: ((UserPreferences) -> UserPreferences) -> Unit,
    onOpenModule: (String) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            title = "Settings",
            subtitle = "${Constants.APP_FULL_NAME} · v${Constants.VERSION_NAME}",
        )

        JarvisPanel {
            Text("Identity", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = preferences.ownerName,
                onValueChange = { value -> onUpdate { it.copy(ownerName = value.uppercase()) } },
                label = { Text("Owner name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = preferences.assistantName,
                onValueChange = { value -> onUpdate { it.copy(assistantName = value) } },
                label = { Text("Assistant name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }

        JarvisPanel {
            Text("Appearance", style = MaterialTheme.typography.titleLarge)
            SettingsSwitch("Dark theme", preferences.darkTheme) { checked ->
                onUpdate { it.copy(darkTheme = checked) }
            }
            SettingsSwitch("Reduce motion", preferences.reduceMotion) { checked ->
                onUpdate { it.copy(reduceMotion = checked) }
            }
            SettingsSwitch("Battery saving", preferences.batterySaving) { checked ->
                onUpdate { it.copy(batterySaving = checked) }
            }
        }

        JarvisPanel {
            Text("Startup & brand", style = MaterialTheme.typography.titleLarge)
            SettingsSwitch("Startup animation", preferences.startupAnimationEnabled) { checked ->
                onUpdate { it.copy(startupAnimationEnabled = checked) }
            }
            Text("Duration ${preferences.startupAnimationDurationMs} ms", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = preferences.startupAnimationDurationMs.toFloat(),
                onValueChange = { value ->
                    onUpdate { it.copy(startupAnimationDurationMs = value.toInt().coerceIn(800, 6000)) }
                },
                valueRange = 800f..6000f,
            )
            SettingsSwitch("Name animation", preferences.nameAnimationEnabled) { checked ->
                onUpdate { it.copy(nameAnimationEnabled = checked) }
            }
            Text("Speed ${"%.1f".format(preferences.nameAnimationSpeed)}x", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = preferences.nameAnimationSpeed,
                onValueChange = { value -> onUpdate { it.copy(nameAnimationSpeed = value) } },
                valueRange = 0.4f..2f,
            )
        }

        JarvisPanel {
            Text("Voice", style = MaterialTheme.typography.titleLarge)
            SettingsSwitch("Wake word (Hey Jarvis)", preferences.wakeWordEnabled) { checked ->
                onUpdate { it.copy(wakeWordEnabled = checked) }
            }
            Text("Speech rate ${"%.1f".format(preferences.voiceSpeechRate)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = preferences.voiceSpeechRate,
                onValueChange = { value -> onUpdate { it.copy(voiceSpeechRate = value) } },
                valueRange = 0.5f..1.5f,
            )
            Text("Pitch ${"%.1f".format(preferences.voicePitch)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = preferences.voicePitch,
                onValueChange = { value -> onUpdate { it.copy(voicePitch = value) } },
                valueRange = 0.5f..1.5f,
            )
        }

        JarvisPanel {
            Text("Overlays", style = MaterialTheme.typography.titleLarge)
            SettingsSwitch("Floating name overlay", preferences.floatingNameOverlayEnabled) { checked ->
                onUpdate { it.copy(floatingNameOverlayEnabled = checked) }
            }
            SettingsSwitch("Floating assistant", preferences.floatingAssistantEnabled) { checked ->
                onUpdate { it.copy(floatingAssistantEnabled = checked) }
            }
            Text("Opacity ${"%.0f".format(preferences.overlayOpacity * 100)}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = preferences.overlayOpacity,
                onValueChange = { value -> onUpdate { it.copy(overlayOpacity = value) } },
                valueRange = 0.3f..1f,
            )
        }

        JarvisPanel {
            Text("Modules", style = MaterialTheme.typography.titleLarge)
            SettingsSwitch("Business workspace", preferences.businessModuleEnabled) { checked ->
                onUpdate { it.copy(businessModuleEnabled = checked) }
            }
            SettingsSwitch("Local AI (optional)", preferences.localAiEnabled) { checked ->
                onUpdate { it.copy(localAiEnabled = checked) }
            }
            Spacer(Modifier.height(8.dp))
            val modules = listOf(
                "voice" to "Voice & speech models",
                "automation" to "Automation builder",
                "files" to "File manager",
                "productivity" to "Productivity & focus",
                "business" to "Business workspace",
                "overlay" to "Floating overlays",
                "localai" to "Local AI",
                "systemmonitor" to "System monitor",
            )
            modules.forEach { (route, label) ->
                JarvisSecondaryButton(
                    text = label,
                    onClick = { onOpenModule(route) },
                )
                Spacer(Modifier.height(6.dp))
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
