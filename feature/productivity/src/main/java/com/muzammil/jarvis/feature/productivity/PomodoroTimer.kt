
package com.muzammil.jarvis.feature.productivity

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class PomodoroPhase { Focus, Break, Idle }

data class PomodoroState(
    val phase: PomodoroPhase = PomodoroPhase.Idle,
    val remainingSeconds: Int = 25 * 60,
    val focusMinutes: Int = 25,
    val breakMinutes: Int = 5,
    val completedFocusSessions: Int = 0,
    val running: Boolean = false,
)

@Singleton
class PomodoroTimer @Inject constructor() {
    private val scope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null

    private val _state = MutableStateFlow(PomodoroState())
    val state: StateFlow<PomodoroState> = _state.asStateFlow()

    fun configure(focusMinutes: Int, breakMinutes: Int) {
        val focus = focusMinutes.coerceIn(1, 90)
        val brk = breakMinutes.coerceIn(1, 30)
        _state.update {
            it.copy(
                focusMinutes = focus,
                breakMinutes = brk,
                remainingSeconds = if (!it.running) focus * 60 else it.remainingSeconds,
            )
        }
    }

    fun startFocus() {
        start(PomodoroPhase.Focus, _state.value.focusMinutes * 60)
    }

    fun startBreak() {
        start(PomodoroPhase.Break, _state.value.breakMinutes * 60)
    }

    fun pause() {
        job?.cancel()
        job = null
        _state.update { it.copy(running = false) }
    }

    fun reset() {
        pause()
        _state.update {
            it.copy(
                phase = PomodoroPhase.Idle,
                remainingSeconds = it.focusMinutes * 60,
                running = false,
            )
        }
    }

    private fun start(phase: PomodoroPhase, seconds: Int) {
        job?.cancel()
        _state.update {
            it.copy(phase = phase, remainingSeconds = seconds, running = true)
        }
        job = scope.launch {
            while (isActive) {
                delay(1000)
                val current = _state.value
                if (!current.running) break
                if (current.remainingSeconds <= 1) {
                    val completed = if (current.phase == PomodoroPhase.Focus) {
                        current.completedFocusSessions + 1
                    } else {
                        current.completedFocusSessions
                    }
                    _state.update {
                        it.copy(
                            remainingSeconds = 0,
                            running = false,
                            phase = PomodoroPhase.Idle,
                            completedFocusSessions = completed,
                        )
                    }
                    break
                } else {
                    _state.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                }
            }
        }
    }
}
