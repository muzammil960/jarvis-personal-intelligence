package com.muzammil.jarvis.feature.assistant.ui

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.common.model.AssistantState
import com.muzammil.jarvis.core.common.model.CommandEngine
import com.muzammil.jarvis.core.common.model.CommandRequest
import com.muzammil.jarvis.core.common.model.CommandResult
import com.muzammil.jarvis.core.common.model.CommandSource
import com.muzammil.jarvis.core.common.model.ParsedCommand
import com.muzammil.jarvis.core.database.dao.ActivityLogDao
import com.muzammil.jarvis.core.database.entities.ActivityLogEntity
import com.muzammil.jarvis.core.designsystem.components.JarvisIntelligenceCore
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton
import com.muzammil.jarvis.core.designsystem.components.SectionHeader
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import com.muzammil.jarvis.core.preferences.UserPreferences
import com.muzammil.jarvis.feature.assistant.AssistantStateManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatLine(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
)

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val commandEngine: CommandEngine,
    private val stateManager: AssistantStateManager,
    private val activityLogDao: ActivityLogDao,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val preferences = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    val assistantState = stateManager.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AssistantState.Standby)

    private val _lines = MutableStateFlow<List<ChatLine>>(
        listOf(ChatLine(0, false, "Systems online. Type a command, Sir.")),
    )
    val lines: StateFlow<List<ChatLine>> = _lines.asStateFlow()

    private val _pending = MutableStateFlow<ParsedCommand?>(null)
    val pending: StateFlow<ParsedCommand?> = _pending.asStateFlow()

    fun submit(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            append(true, trimmed)
            stateManager.setState(AssistantState.Processing)
            val result = commandEngine.process(
                CommandRequest(rawText = trimmed, source = CommandSource.Text),
            )
            handleResult(trimmed, result)
        }
    }

    fun confirmPending() {
        val pendingCmd = _pending.value ?: return
        viewModelScope.launch {
            _pending.value = null
            val result = commandEngine.confirm(pendingCmd)
            handleResult(pendingCmd.originalText, result)
        }
    }

    fun cancelPending() {
        _pending.value = null
        stateManager.setState(AssistantState.Standby)
        append(false, "Cancelled.")
    }

    private suspend fun handleResult(input: String, result: CommandResult) {
        when (result) {
            is CommandResult.Success -> {
                append(false, result.message)
                log(input, result.message, success = true, intentId = null)
                stateManager.setState(AssistantState.Standby)
            }
            is CommandResult.Failure -> {
                append(false, result.message)
                log(input, result.message, success = false, intentId = null)
                stateManager.setState(AssistantState.Error)
            }
            is CommandResult.Unknown -> {
                append(false, result.message)
                log(input, result.message, success = false, intentId = null)
                stateManager.setState(AssistantState.Standby)
            }
            is CommandResult.NeedsConfirmation -> {
                _pending.value = result.pending
                append(false, result.message)
                stateManager.setState(AssistantState.Standby)
            }
        }
    }

    private fun append(fromUser: Boolean, text: String) {
        _lines.value = _lines.value + ChatLine(System.nanoTime(), fromUser, text)
    }

    private suspend fun log(input: String, message: String, success: Boolean, intentId: String?) {
        activityLogDao.insert(
            ActivityLogEntity(
                source = CommandSource.Text.name,
                input = input,
                intentId = intentId,
                resultMessage = message,
                success = success,
            ),
        )
    }
}

@Composable
fun AssistantScreen(
    assistantName: String,
    assistantState: AssistantState,
    lines: List<ChatLine>,
    pending: ParsedCommand?,
    onSubmit: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        SectionHeader(title = assistantName, subtitle = "State · ${assistantState.name}")
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            JarvisIntelligenceCore(state = assistantState, size = 140.dp)
        }
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(lines, key = { it.id }) { line ->
                JarvisPanel {
                    Text(
                        text = if (line.fromUser) "You" else assistantName,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (line.fromUser) JarvisColors.HoloBlue else JarvisColors.ElectricCyan,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(line.text, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (pending != null) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JarvisPrimaryButton(
                    text = "Confirm",
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                )
                JarvisSecondaryButton(
                    text = "Cancel",
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Command") },
            singleLine = true,
        )
        Spacer(Modifier.height(8.dp))
        JarvisPrimaryButton(
            text = "Send",
            onClick = {
                val text = input
                input = ""
                onSubmit(text)
            },
        )
    }
}
