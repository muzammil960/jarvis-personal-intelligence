package com.muzammil.jarvis.feature.assistant

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.muzammil.jarvis.feature.assistant.ui.AssistantScreen
import com.muzammil.jarvis.feature.assistant.ui.AssistantViewModel
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AssistantRoute(
    viewModel: AssistantViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val state by viewModel.assistantState.collectAsStateWithLifecycle()
    val lines by viewModel.lines.collectAsStateWithLifecycle()
    val pending by viewModel.pending.collectAsStateWithLifecycle()

    AssistantScreen(
        assistantName = prefs.assistantName,
        assistantState = state,
        lines = lines,
        pending = pending,
        onSubmit = viewModel::submit,
        onConfirm = viewModel::confirmPending,
        onCancel = viewModel::cancelPending,
    )
}
