package com.muzammil.jarvis.feature.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.database.entities.MemoryEntity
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
class MemoryViewModel @Inject constructor(
    private val memoryRepository: MemoryRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val memories: StateFlow<List<MemoryEntity>> = _query
        .flatMapLatest { q -> memoryRepository.search(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(value: String) {
        _query.value = value
    }

    fun addMemory(title: String, content: String, category: String = "general") {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            memoryRepository.create(
                title = title.ifBlank { content.take(48) },
                content = content.ifBlank { title },
                category = category,
            )
        }
    }

    fun toggleFavorite(id: Long) {
        viewModelScope.launch { memoryRepository.toggleFavorite(id) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { memoryRepository.delete(id) }
    }

    fun update(entity: MemoryEntity) {
        viewModelScope.launch { memoryRepository.update(entity) }
    }
}
