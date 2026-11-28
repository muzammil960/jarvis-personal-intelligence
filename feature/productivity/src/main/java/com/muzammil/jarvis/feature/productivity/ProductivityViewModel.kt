
package com.muzammil.jarvis.feature.productivity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.database.entities.HabitEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProductivityUiState(
    val pomodoro: PomodoroState = PomodoroState(),
    val habits: List<HabitEntity> = emptyList(),
    val draftHabit: String = "",
    val message: String = "",
)

@HiltViewModel
class ProductivityViewModel @Inject constructor(
    private val pomodoroTimer: PomodoroTimer,
    private val habitRepository: HabitRepository,
) : ViewModel() {

    private val draftHabit = MutableStateFlow("")
    private val message = MutableStateFlow("")

    val uiState: StateFlow<ProductivityUiState> = combine(
        pomodoroTimer.state,
        habitRepository.observeHabits(),
        draftHabit,
        message,
    ) { pomo, habits, draft, msg ->
        ProductivityUiState(pomo, habits, draft, msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductivityUiState())

    fun onDraftHabit(value: String) {
        draftHabit.value = value
    }

    fun addHabit() {
        viewModelScope.launch {
            val name = draftHabit.value.trim()
            if (name.isBlank()) return@launch
            habitRepository.add(name)
            draftHabit.value = ""
            message.value = "Habit added"
        }
    }

    fun completeHabit(id: Long) {
        viewModelScope.launch {
            habitRepository.completeToday(id)
            message.value = "Marked complete — streak updated from real events"
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch { habitRepository.delete(id) }
    }

    fun startFocus() = pomodoroTimer.startFocus()
    fun startBreak() = pomodoroTimer.startBreak()
    fun pausePomodoro() = pomodoroTimer.pause()
    fun resetPomodoro() = pomodoroTimer.reset()
    fun configurePomodoro(focus: Int, brk: Int) = pomodoroTimer.configure(focus, brk)
}
