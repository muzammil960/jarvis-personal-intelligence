
package com.muzammil.jarvis.feature.automation

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.components.JarvisEmptyState
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton

@Composable
fun AutomationScreen(
    viewModel: AutomationViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Automation", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Ordered allowlisted actions only — no arbitrary shell.",
            style = MaterialTheme.typography.bodySmall,
        )
        if (state.message.isNotBlank()) {
            Text(state.message, style = MaterialTheme.typography.bodyMedium)
        }

        JarvisPanel {
            Text("Create workflow", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.draftName,
                onValueChange = viewModel::onDraftName,
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.draftTrigger,
                onValueChange = viewModel::onDraftTrigger,
                label = { Text("Trigger phrase (optional)") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            JarvisPrimaryButton(text = "Create with starter actions", onClick = viewModel::createWorkflow)
        }

        if (state.workflows.isEmpty()) {
            JarvisEmptyState(
                title = "No workflows",
                message = "Create a workflow to chain volume, open app/URL, delay, speak, DND, or timer notes.",
            )
        } else {
            state.workflows.forEach { wf ->
                JarvisPanel {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.select(wf.id) },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(wf.name, style = MaterialTheme.typography.titleMedium)
                            if (wf.triggerPhrase.isNotBlank()) {
                                Text("Trigger: ${wf.triggerPhrase}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Switch(
                            checked = wf.enabled,
                            onCheckedChange = { viewModel.toggleEnabled(wf.id, it) },
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JarvisPrimaryButton(
                            text = if (state.running) "Running…" else "Test",
                            onClick = { viewModel.testRun(wf.id) },
                            enabled = !state.running && wf.enabled,
                            modifier = Modifier.weight(1f),
                        )
                        JarvisSecondaryButton(
                            text = "Copy",
                            onClick = { viewModel.duplicate(wf.id) },
                            modifier = Modifier.weight(1f),
                        )
                        JarvisSecondaryButton(
                            text = "Delete",
                            onClick = { viewModel.delete(wf.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        state.selected?.let { detail ->
            JarvisPanel {
                Text("Selected: ${detail.workflow.name}", style = MaterialTheme.typography.titleMedium)
                detail.actions.forEach { action ->
                    Text("${action.orderIndex + 1}. ${action.actionType} ${action.payloadJson}")
                }
                Spacer(Modifier.height(8.dp))
                Text("Add action", style = MaterialTheme.typography.titleSmall)
                WorkflowActionType.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { type ->
                            JarvisSecondaryButton(
                                text = type.id,
                                onClick = { viewModel.addAction(type) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        JarvisPanel {
            Text("Execution history", style = MaterialTheme.typography.titleMedium)
            if (state.runs.isEmpty()) {
                Text("No runs yet.")
            } else {
                state.runs.forEach { run ->
                    Text(
                        "#${run.id} wf=${run.workflowId} " +
                            "${if (run.success) "OK" else "FAIL"} — ${run.message}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
