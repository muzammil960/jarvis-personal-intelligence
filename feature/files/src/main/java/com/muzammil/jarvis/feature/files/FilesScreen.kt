
package com.muzammil.jarvis.feature.files

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton

@Composable
fun FilesScreen(
    viewModel: FilesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var mkdirName by remember { mutableStateOf("") }
    var renameName by remember { mutableStateOf("") }
    val treeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> viewModel.onTreePicked(uri) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Files", style = MaterialTheme.typography.headlineMedium)
        Text(state.message, style = MaterialTheme.typography.bodyMedium)
        JarvisPrimaryButton(text = "Pick folder (SAF)", onClick = { treeLauncher.launch(null) })
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::setQuery,
            label = { Text("Search") },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.treeUri != null,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = mkdirName,
                onValueChange = { mkdirName = it },
                label = { Text("New folder") },
                modifier = Modifier.weight(1f),
            )
            JarvisSecondaryButton(
                text = "Mkdir",
                onClick = {
                    viewModel.mkdir(mkdirName)
                    mkdirName = ""
                },
                modifier = Modifier.weight(0.5f),
                enabled = state.treeUri != null,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JarvisSecondaryButton(
                text = "Scan duplicates",
                onClick = viewModel::scanDuplicates,
                modifier = Modifier.weight(1f),
                enabled = state.treeUri != null && !state.busy,
            )
            JarvisSecondaryButton(
                text = "Refresh",
                onClick = viewModel::refresh,
                modifier = Modifier.weight(1f),
                enabled = state.treeUri != null,
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(state.entries, key = { it.uri.toString() }) { entry ->
                JarvisPanel {
                    Column(Modifier.fillMaxWidth().clickable { viewModel.select(entry) }) {
                        Text(
                            "${if (entry.isDirectory) "[DIR]" else "[FILE]"} ${entry.name}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            if (entry.isDirectory) "Folder" else "${entry.size} bytes · ${entry.mimeType ?: "?"}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        state.selected?.let { selected ->
            JarvisPanel {
                Text("Selected: ${selected.name}", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JarvisSecondaryButton("Open", onClick = viewModel::openSelected, modifier = Modifier.weight(1f))
                    JarvisSecondaryButton("Share", onClick = viewModel::shareSelected, modifier = Modifier.weight(1f))
                    JarvisSecondaryButton("Copy", onClick = viewModel::copySelected, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = renameName,
                        onValueChange = { renameName = it },
                        label = { Text("Rename to") },
                        modifier = Modifier.weight(1f),
                    )
                    JarvisSecondaryButton(
                        text = "Rename",
                        onClick = {
                            viewModel.rename(renameName)
                            renameName = ""
                        },
                        modifier = Modifier.weight(0.5f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                JarvisSecondaryButton(
                    text = "Delete…",
                    onClick = { viewModel.requestDelete(selected) },
                )
                if (selected.mimeType?.startsWith("image/") == true) {
                    Spacer(Modifier.height(6.dp))
                    Text("Resize presets", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ImageResizePreset.entries.forEach { preset ->
                            JarvisPrimaryButton(
                                text = preset.label,
                                onClick = { viewModel.resizeSelected(preset) },
                                modifier = Modifier.weight(1f),
                                enabled = !state.busy,
                            )
                        }
                    }
                }
            }
        }

        if (state.duplicates.isNotEmpty()) {
            JarvisPanel {
                Text("Duplicates", style = MaterialTheme.typography.titleMedium)
                state.duplicates.forEach { (hash, files) ->
                    Text(hash.take(12) + "…", style = MaterialTheme.typography.labelSmall)
                    files.forEach { Text(" • ${it.name}") }
                }
            }
        }
    }

    state.pendingDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text("Delete file?") },
            text = { Text("Permanently delete “${pending.name}”?") },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDelete) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDelete) { Text("Cancel") }
            },
        )
    }
}
