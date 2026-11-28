
package com.muzammil.jarvis.feature.files

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FilesUiState(
    val treeUri: Uri? = null,
    val entries: List<SafEntry> = emptyList(),
    val query: String = "",
    val selected: SafEntry? = null,
    val message: String = "Pick a folder via Storage Access Framework.",
    val pendingDelete: SafEntry? = null,
    val duplicates: Map<String, List<SafEntry>> = emptyMap(),
    val busy: Boolean = false,
)

@HiltViewModel
class FilesViewModel @Inject constructor(
    private val app: Application,
    private val browser: SafBrowser,
    private val resizer: ImageResizer,
) : ViewModel() {

    private val _ui = MutableStateFlow(FilesUiState())
    val uiState: StateFlow<FilesUiState> = _ui.asStateFlow()

    fun onTreePicked(uri: Uri?) {
        if (uri == null) return
        try {
            app.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        } catch (_: SecurityException) {
            // some providers only grant temporary access
        }
        _ui.update { it.copy(treeUri = uri, message = "Folder opened.") }
        refresh()
    }

    fun setQuery(query: String) {
        _ui.update { it.copy(query = query) }
        refresh()
    }

    fun refresh() {
        val tree = _ui.value.treeUri ?: return
        val entries = browser.list(tree, _ui.value.query)
        _ui.update { it.copy(entries = entries) }
    }

    fun select(entry: SafEntry) {
        _ui.update { it.copy(selected = entry) }
    }

    fun mkdir(name: String) {
        val tree = _ui.value.treeUri ?: return
        val ok = browser.mkdir(tree, name)
        _ui.update { it.copy(message = if (ok) "Created folder $name" else "mkdir failed") }
        refresh()
    }

    fun rename(newName: String) {
        val selected = _ui.value.selected ?: return
        val ok = browser.rename(selected.uri, newName)
        _ui.update { it.copy(message = if (ok) "Renamed" else "Rename failed", selected = null) }
        refresh()
    }

    fun requestDelete(entry: SafEntry) {
        _ui.update { it.copy(pendingDelete = entry) }
    }

    fun confirmDelete() {
        val entry = _ui.value.pendingDelete ?: return
        val ok = browser.delete(entry.uri)
        _ui.update {
            it.copy(
                pendingDelete = null,
                selected = null,
                message = if (ok) "Deleted ${entry.name}" else "Delete failed",
            )
        }
        refresh()
    }

    fun cancelDelete() {
        _ui.update { it.copy(pendingDelete = null) }
    }

    fun openSelected() {
        val selected = _ui.value.selected ?: return
        val ok = browser.open(selected.uri, selected.mimeType)
        if (!ok) _ui.update { it.copy(message = "No app can open this file") }
    }

    fun shareSelected() {
        val selected = _ui.value.selected ?: return
        browser.share(selected.uri, selected.mimeType)
    }

    fun copySelected() {
        val tree = _ui.value.treeUri ?: return
        val selected = _ui.value.selected ?: return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            val result = browser.copy(selected.uri, tree, "copy_${selected.name}")
            _ui.update {
                it.copy(
                    busy = false,
                    message = result.fold(
                        onSuccess = { "Copied" },
                        onFailure = { err -> err.message ?: "Copy failed" },
                    ),
                )
            }
            refresh()
        }
    }

    fun scanDuplicates() {
        val tree = _ui.value.treeUri ?: return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true, message = "Hashing files…") }
            val dupes = browser.findDuplicates(tree)
            _ui.update {
                it.copy(
                    busy = false,
                    duplicates = dupes,
                    message = if (dupes.isEmpty()) "No duplicates found" else "Found ${dupes.size} duplicate groups",
                )
            }
        }
    }

    fun resizeSelected(preset: ImageResizePreset) {
        val tree = _ui.value.treeUri ?: return
        val selected = _ui.value.selected ?: return
        if (selected.mimeType?.startsWith("image/") != true) {
            _ui.update { it.copy(message = "Select an image file first") }
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(busy = true, message = "Resizing to ${preset.label}…") }
            val result = resizer.resize(selected.uri, tree, preset)
            _ui.update {
                it.copy(
                    busy = false,
                    message = result.fold(
                        onSuccess = { "Saved ${preset.label} image" },
                        onFailure = { err -> err.message ?: "Resize failed" },
                    ),
                )
            }
            refresh()
        }
    }
}
