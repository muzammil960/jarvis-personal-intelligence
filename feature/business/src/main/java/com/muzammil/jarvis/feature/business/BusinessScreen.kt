
package com.muzammil.jarvis.feature.business

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton

@Composable
fun BusinessScreen(
    viewModel: BusinessViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Business workspace", style = MaterialTheme.typography.headlineMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Module enabled")
            Switch(checked = state.enabled, onCheckedChange = viewModel::setEnabled)
        }
        if (!state.enabled) {
            Text("Business module is toggled off in settings.")
            return
        }
        if (state.message.isNotBlank()) Text(state.message)

        JarvisPanel {
            Text("Shortcuts (intents only — no scraping)", style = MaterialTheme.typography.titleMedium)
            state.shortcuts.forEach { shortcut ->
                Spacer(Modifier.height(6.dp))
                JarvisPrimaryButton(
                    text = shortcut.title,
                    onClick = { viewModel.openShortcut(shortcut.url) },
                )
            }
        }

        JarvisPanel {
            Text("Notes / SEO snippets", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(state.noteTitle, viewModel::setNoteTitle, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(state.noteContent, viewModel::setNoteContent, label = { Text("Content") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(Modifier.height(6.dp))
            JarvisPrimaryButton("Save note", onClick = viewModel::saveNote)
            state.notes.forEach { note ->
                Spacer(Modifier.height(6.dp))
                Text(note.title, style = MaterialTheme.typography.titleSmall)
                Text(note.content, style = MaterialTheme.typography.bodySmall)
                JarvisSecondaryButton("Delete", onClick = { viewModel.deleteNote(note.id) })
            }
        }

        JarvisPanel {
            Text("Prompt templates", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(state.templateTitle, viewModel::setTemplateTitle, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(state.templateContent, viewModel::setTemplateContent, label = { Text("Template") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(state.templateTags, viewModel::setTemplateTags, label = { Text("Tags") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            JarvisPrimaryButton("Save template", onClick = viewModel::saveTemplate)
            state.templates.forEach { tmpl ->
                Spacer(Modifier.height(6.dp))
                Text(tmpl.title, style = MaterialTheme.typography.titleSmall)
                Text(tmpl.content, style = MaterialTheme.typography.bodySmall)
                if (tmpl.tags.isNotBlank()) Text("Tags: ${tmpl.tags}", style = MaterialTheme.typography.labelSmall)
                JarvisSecondaryButton("Delete", onClick = { viewModel.deleteTemplate(tmpl.id) })
            }
        }
    }
}
