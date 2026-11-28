package com.muzammil.jarvis.feature.memory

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.database.entities.MemoryEntity
import com.muzammil.jarvis.core.designsystem.components.JarvisEmptyState
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.SectionHeader
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors

@Composable
fun MemoryRoute(
    viewModel: MemoryViewModel = hiltViewModel(),
) {
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    MemoryScreen(
        memories = memories,
        query = query,
        onQueryChange = viewModel::setQuery,
        onAdd = viewModel::addMemory,
        onToggleFavorite = viewModel::toggleFavorite,
        onDelete = viewModel::delete,
    )
}

@Composable
fun MemoryScreen(
    memories: List<MemoryEntity>,
    query: String,
    onQueryChange: (String) -> Unit,
    onAdd: (title: String, content: String, category: String) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("general") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        SectionHeader(title = "Memory", subtitle = "Notes, ideas, and searchable recall")
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search memories") },
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))

        JarvisPanel {
            Text("New memory", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            JarvisPrimaryButton(
                text = "Save memory",
                onClick = {
                    onAdd(title, content, category)
                    title = ""
                    content = ""
                },
            )
        }

        Spacer(Modifier.height(12.dp))

        if (memories.isEmpty()) {
            JarvisEmptyState(
                title = "No memories yet",
                message = "Save a note or search with different keywords.",
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(memories, key = { it.id }) { memory ->
                    MemoryRow(
                        memory = memory,
                        onToggleFavorite = { onToggleFavorite(memory.id) },
                        onDelete = { onDelete(memory.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryRow(
    memory: MemoryEntity,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
) {
    JarvisPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(memory.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    memory.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    memory.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = JarvisColors.ElectricCyan,
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (memory.favorite) Icons.Outlined.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (memory.favorite) "Unfavorite" else "Favorite",
                    tint = JarvisColors.WarningAmber,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete memory",
                    tint = JarvisColors.AlertRed,
                )
            }
        }
    }
}
