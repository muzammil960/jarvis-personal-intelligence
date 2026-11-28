
package com.muzammil.jarvis.feature.systemmonitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.feature.devicecontrol.DeviceStats
import com.muzammil.jarvis.feature.devicecontrol.DeviceStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SystemMonitorUiState(
    val stats: DeviceStats? = null,
    val clock: String = "",
    val refreshing: Boolean = false,
)

@HiltViewModel
class SystemMonitorViewModel @Inject constructor(
    private val deviceStatsRepository: DeviceStatsRepository,
) : ViewModel() {

    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    val uiState: StateFlow<SystemMonitorUiState> = flow {
        while (true) {
            emit(
                SystemMonitorUiState(
                    stats = deviceStatsRepository.snapshot(),
                    clock = timeFmt.format(Date()),
                    refreshing = false,
                ),
            )
            delay(2_000)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SystemMonitorUiState(refreshing = true))
}
