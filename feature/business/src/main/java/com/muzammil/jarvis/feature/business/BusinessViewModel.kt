
package com.muzammil.jarvis.feature.business

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.database.entities.BusinessNoteEntity
import com.muzammil.jarvis.core.database.entities.PromptTemplateEntity
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BusinessUiState(
    val enabled: Boolean = true,
    val shortcuts: List<BusinessShortcut> = emptyList(),
    val notes: List<BusinessNoteEntity> = emptyList(),
    val templates: List<PromptTemplateEntity> = emptyList(),
    val noteTitle: String = "",
    val noteContent: String = "",
    val templateTitle: String = "",
    val templateContent: String = "",
    val templateTags: String = "",
    val message: String = "",
)

@HiltViewModel
class BusinessViewModel @Inject constructor(
    private val app: Application,
    private val repository: BusinessRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val noteTitle = MutableStateFlow("")
    private val noteContent = MutableStateFlow("")
    private val templateTitle = MutableStateFlow("")
    private val templateContent = MutableStateFlow("")
    private val templateTags = MutableStateFlow("")
    private val message = MutableStateFlow("")

    private val drafts = combine(noteTitle, noteContent, templateTitle, templateContent, templateTags) {
            nTitle, nContent, tTitle, tContent, tTags ->
        listOf(nTitle, nContent, tTitle, tContent, tTags)
    }

    val uiState: StateFlow<BusinessUiState> = combine(
        preferencesRepository.preferences,
        repository.observeNotes(),
        repository.observeTemplates(),
        drafts,
        message,
    ) { prefs, notes, templates, draft, msg ->
        BusinessUiState(
            enabled = prefs.businessModuleEnabled,
            shortcuts = repository.shortcuts,
            notes = notes,
            templates = templates,
            noteTitle = draft[0],
            noteContent = draft[1],
            templateTitle = draft[2],
            templateContent = draft[3],
            templateTags = draft[4],
            message = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BusinessUiState(shortcuts = repository.shortcuts))

    fun setNoteTitle(v: String) { noteTitle.value = v }
    fun setNoteContent(v: String) { noteContent.value = v }
    fun setTemplateTitle(v: String) { templateTitle.value = v }
    fun setTemplateContent(v: String) { templateContent.value = v }
    fun setTemplateTags(v: String) { templateTags.value = v }

    fun openShortcut(url: String) {
        try {
            app.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (t: Throwable) {
            message.value = t.message ?: "Unable to open"
        }
    }

    fun saveNote() {
        viewModelScope.launch {
            val title = noteTitle.value.trim()
            val content = noteContent.value.trim()
            if (title.isBlank() || content.isBlank()) {
                message.value = "Title and content required"
                return@launch
            }
            repository.addNote(title, content)
            noteTitle.value = ""
            noteContent.value = ""
            message.value = "Note saved (no scraping — local only)"
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { repository.deleteNote(id) }
    }

    fun saveTemplate() {
        viewModelScope.launch {
            val title = templateTitle.value.trim()
            val content = templateContent.value.trim()
            if (title.isBlank() || content.isBlank()) {
                message.value = "Template title and content required"
                return@launch
            }
            repository.addTemplate(title, content, templateTags.value)
            templateTitle.value = ""
            templateContent.value = ""
            templateTags.value = ""
            message.value = "Template saved"
        }
    }

    fun deleteTemplate(id: Long) {
        viewModelScope.launch { repository.deleteTemplate(id) }
    }

    fun setEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(businessModuleEnabled = enabled) }
        }
    }
}
