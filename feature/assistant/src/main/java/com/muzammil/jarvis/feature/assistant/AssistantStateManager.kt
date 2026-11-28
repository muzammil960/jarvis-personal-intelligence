package com.muzammil.jarvis.feature.assistant

import com.muzammil.jarvis.core.common.model.AssistantState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class AssistantStateManager @Inject constructor() {
    private val _state = MutableStateFlow(AssistantState.Standby)
    val state: StateFlow<AssistantState> = _state.asStateFlow()

    fun current(): AssistantState = _state.value

    fun setState(next: AssistantState) {
        _state.value = next
    }

    fun update(transform: (AssistantState) -> AssistantState) {
        _state.update(transform)
    }

    fun reset() {
        _state.value = AssistantState.Standby
    }
}
