package com.muzammil.jarvis.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.database.entities.TaskEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TasksViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _showCompleted = MutableStateFlow(true)
    val showCompleted: StateFlow<Boolean> = _showCompleted.asStateFlow()

    val tasks: StateFlow<List<TaskEntity>> = _query
        .flatMapLatest { q -> taskRepository.search(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(value: String) {
        _query.value = value
    }

    fun setShowCompleted(value: Boolean) {
        _showCompleted.value = value
    }

    fun addTask(title: String, notes: String = "", priority: Int = 1) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskRepository.create(title = title, notes = notes, priority = priority)
        }
    }

    fun toggleCompleted(id: Long) {
        viewModelScope.launch { taskRepository.toggleCompleted(id) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { taskRepository.delete(id) }
    }

    fun update(entity: TaskEntity) {
        viewModelScope.launch { taskRepository.update(entity) }
    }
}
