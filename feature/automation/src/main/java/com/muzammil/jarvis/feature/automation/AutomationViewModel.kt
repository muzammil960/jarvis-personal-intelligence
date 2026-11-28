
package com.muzammil.jarvis.feature.automation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AutomationViewModel @Inject constructor(
    private val repository: WorkflowRepository,
    private val executor: WorkflowExecutor,
) : ViewModel() {

    private val selectedId = MutableStateFlow<Long?>(null)
    private val running = MutableStateFlow(false)
    private val message = MutableStateFlow("")
    private val draftName = MutableStateFlow("")
    private val draftTrigger = MutableStateFlow("")

    private val selectedDetail = selectedId.flatMapLatest { id ->
        if (id == null) flowOf(null) else repository.observeDetail(id)
    }

    private val runs = selectedId.flatMapLatest { id ->
        if (id == null) repository.observeRuns() else repository.observeRuns(id)
    }

    val uiState: StateFlow<AutomationUiState> = combine(
        repository.observeWorkflows(),
        selectedDetail,
        runs,
        running,
        message,
    ) { workflows, selected, runList, isRunning, msg ->
        AutomationUiState(
            workflows = workflows,
            selected = selected,
            runs = runList.take(20),
            running = isRunning,
            message = msg,
            draftName = draftName.value,
            draftTrigger = draftTrigger.value,
        )
    }.combine(draftName) { state, name -> state.copy(draftName = name) }
        .combine(draftTrigger) { state, trigger -> state.copy(draftTrigger = trigger) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AutomationUiState())

    fun onDraftName(value: String) {
        draftName.value = value
    }

    fun onDraftTrigger(value: String) {
        draftTrigger.value = value
    }

    fun select(id: Long) {
        selectedId.value = id
    }

    fun createWorkflow() {
        viewModelScope.launch {
            val name = draftName.value.trim().ifBlank { "New workflow" }
            val id = repository.createWorkflow(
                name = name,
                triggerPhrase = draftTrigger.value.trim(),
                actions = listOf(
                    WorkflowActionType.SPEAK to ActionPayload(text = "Workflow $name starting"),
                    WorkflowActionType.VOLUME to ActionPayload(percent = 40),
                    WorkflowActionType.DELAY to ActionPayload(millis = 500),
                ),
            )
            draftName.value = ""
            draftTrigger.value = ""
            selectedId.value = id
            message.value = "Created workflow #$id"
        }
    }

    fun toggleEnabled(id: Long, enabled: Boolean) {
        viewModelScope.launch { repository.setEnabled(id, enabled) }
    }

    fun duplicate(id: Long) {
        viewModelScope.launch {
            val copy = repository.duplicate(id)
            message.value = if (copy != null) "Duplicated as #$copy" else "Duplicate failed"
            if (copy != null) selectedId.value = copy
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            repository.deleteWorkflow(id)
            if (selectedId.value == id) selectedId.value = null
            message.value = "Deleted"
        }
    }

    fun addAction(type: WorkflowActionType) {
        val id = selectedId.value ?: return
        viewModelScope.launch {
            val payload = when (type) {
                WorkflowActionType.VOLUME -> ActionPayload(percent = 50)
                WorkflowActionType.OPEN_APP -> ActionPayload(app = "com.android.settings")
                WorkflowActionType.OPEN_URL -> ActionPayload(url = "https://www.google.com")
                WorkflowActionType.DELAY -> ActionPayload(millis = 1000)
                WorkflowActionType.SPEAK -> ActionPayload(text = "Hello from Jarvis")
                WorkflowActionType.DND -> ActionPayload(enabled = true)
                WorkflowActionType.TIMER_NOTE -> ActionPayload(millis = 2000, label = "Focus block")
            }
            repository.addAction(id, type, payload)
            message.value = "Added ${type.id}"
        }
    }

    fun testRun(id: Long) {
        viewModelScope.launch {
            running.value = true
            message.value = "Executing…"
            val result = executor.execute(id)
            running.value = false
            message.value = if (result.success) "Success: ${result.message}" else "Failed: ${result.message}"
        }
    }
}
