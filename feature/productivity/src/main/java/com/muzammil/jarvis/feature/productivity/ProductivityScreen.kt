
package com.muzammil.jarvis.feature.productivity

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton

@Composable
fun ProductivityScreen(
    viewModel: ProductivityViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pomo = state.pomodoro
    val minutes = pomo.remainingSeconds / 60
    val seconds = pomo.remainingSeconds % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Productivity", style = MaterialTheme.typography.headlineMedium)
        if (state.message.isNotBlank()) Text(state.message)

        JarvisPanel {
            Text("Pomodoro", style = MaterialTheme.typography.titleMedium)
            Text(
                "%02d:%02d · %s".format(minutes, seconds, pomo.phase),
                style = MaterialTheme.typography.headlineLarge,
            )
            Text("Completed focus sessions: ${pomo.completedFocusSessions}")
            Text("Focus ${pomo.focusMinutes} min")
            Slider(
                value = pomo.focusMinutes.toFloat(),
                onValueChange = { viewModel.configurePomodoro(it.toInt(), pomo.breakMinutes) },
                valueRange = 5f..60f,
                enabled = !pomo.running,
            )
            Text("Break ${pomo.breakMinutes} min")
            Slider(
                value = pomo.breakMinutes.toFloat(),
                onValueChange = { viewModel.configurePomodoro(pomo.focusMinutes, it.toInt()) },
                valueRange = 1f..20f,
                enabled = !pomo.running,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JarvisPrimaryButton("Focus", onClick = viewModel::startFocus, modifier = Modifier.weight(1f), enabled = !pomo.running)
                JarvisPrimaryButton("Break", onClick = viewModel::startBreak, modifier = Modifier.weight(1f), enabled = !pomo.running)
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JarvisSecondaryButton("Pause", onClick = viewModel::pausePomodoro, modifier = Modifier.weight(1f))
                JarvisSecondaryButton("Reset", onClick = viewModel::resetPomodoro, modifier = Modifier.weight(1f))
            }
        }

        JarvisPanel {
            Text("Habits", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.draftHabit,
                onValueChange = viewModel::onDraftHabit,
                label = { Text("New habit") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            JarvisPrimaryButton(text = "Add habit", onClick = viewModel::addHabit)
            Spacer(Modifier.height(8.dp))
            state.habits.forEach { habit ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(habit.name, style = MaterialTheme.typography.titleSmall)
                        Text("Streak: ${habit.streak}", style = MaterialTheme.typography.bodySmall)
                    }
                    JarvisSecondaryButton(
                        text = "Done",
                        onClick = { viewModel.completeHabit(habit.id) },
                        modifier = Modifier.weight(0.45f),
                    )
                    JarvisSecondaryButton(
                        text = "Del",
                        onClick = { viewModel.deleteHabit(habit.id) },
                        modifier = Modifier.weight(0.35f),
                    )
                }
            }
        }
    }
}
