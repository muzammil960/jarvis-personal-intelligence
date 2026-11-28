package com.muzammil.jarvis.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.common.model.AssistantState
import com.muzammil.jarvis.core.database.dao.ActivityLogDao
import com.muzammil.jarvis.core.database.dao.ReminderDao
import com.muzammil.jarvis.core.database.entities.ActivityLogEntity
import com.muzammil.jarvis.core.database.entities.ReminderEntity
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import com.muzammil.jarvis.core.preferences.UserPreferences
import com.muzammil.jarvis.feature.assistant.AssistantStateManager
import com.muzammil.jarvis.feature.devicecontrol.DeviceStats
import com.muzammil.jarvis.feature.devicecontrol.DeviceStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DashboardUiState(
    val preferences: UserPreferences = UserPreferences(),
    val stats: DeviceStats? = null,
    val assistantState: AssistantState = AssistantState.Standby,
    val recentActivity: List<ActivityLogEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val clockMillis: Long = System.currentTimeMillis(),
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val deviceStatsRepository: DeviceStatsRepository,
    private val preferencesRepository: PreferencesRepository,
    private val assistantStateManager: AssistantStateManager,
    activityLogDao: ActivityLogDao,
    reminderDao: ReminderDao,
) : ViewModel() {

    private val _stats = MutableStateFlow<DeviceStats?>(null)
    private val _clock = MutableStateFlow(System.currentTimeMillis())

    val preferences = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    val assistantState = assistantStateManager.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AssistantState.Standby)

    val recentActivity = activityLogDao.observeRecent(12)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reminders = reminderDao.observePending()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stats: StateFlow<DeviceStats?> = _stats.asStateFlow()
    val clockMillis: StateFlow<Long> = _clock.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                _stats.value = deviceStatsRepository.snapshot()
                _clock.value = System.currentTimeMillis()
                delay(2_000)
            }
        }
    }

    fun formatBytes(bytes: Long): String = deviceStatsRepository.formatBytes(bytes)

    fun refresh() {
        viewModelScope.launch {
            _stats.value = deviceStatsRepository.snapshot()
            _clock.value = System.currentTimeMillis()
        }
    }
}
