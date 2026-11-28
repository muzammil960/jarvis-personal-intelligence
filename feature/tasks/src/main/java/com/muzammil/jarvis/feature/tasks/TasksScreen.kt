package com.muzammil.jarvis.feature.tasks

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.database.entities.TaskEntity
import com.muzammil.jarvis.core.designsystem.components.JarvisEmptyState
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.SectionHeader
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors

@Composable
fun TasksRoute(
    viewModel: TasksViewModel = hiltViewModel(),
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val showCompleted by viewModel.showCompleted.collectAsStateWithLifecycle()

    TasksScreen(
        tasks = tasks,
        query = query,
        showCompleted = showCompleted,
        onQueryChange = viewModel::setQuery,
        onShowCompletedChange = viewModel::setShowCompleted,
        onAdd = viewModel::addTask,
        onToggle = viewModel::toggleCompleted,
        onDelete = viewModel::delete,
    )
}

@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    query: String,
    showCompleted: Boolean,
    onQueryChange: (String) -> Unit,
    onShowCompletedChange: (Boolean) -> Unit,
    onAdd: (title: String, notes: String, priority: Int) -> Unit,
    onToggle: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var priority by remember { mutableFloatStateOf(1f) }

    val visible = if (showCompleted) tasks else tasks.filter { !it.completed }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        SectionHeader(title = "Tasks", subtitle = "Priorities, completion, and follow-ups")
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search tasks") },
            singleLine = true,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Show completed", modifier = Modifier.weight(1f))
            Switch(checked = showCompleted, onCheckedChange = onShowCompletedChange)
        }

        JarvisPanel {
            Text("New task", style = MaterialTheme.typography.titleMedium)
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
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Spacer(Modifier.height(8.dp))
            Text("Priority ${priority.toInt()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = priority,
                onValueChange = { priority = it },
                valueRange = 0f..3f,
                steps = 2,
            )
            JarvisPrimaryButton(
                text = "Add task",
                onClick = {
                    onAdd(title, notes, priority.toInt())
                    title = ""
                    notes = ""
                    priority = 1f
                },
            )
        }

        Spacer(Modifier.height(12.dp))

        if (visible.isEmpty()) {
            JarvisEmptyState(
                title = "No tasks",
                message = "Add a task or adjust filters to see items.",
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(visible, key = { it.id }) { task ->
                    TaskRow(
                        task = task,
                        onToggle = { onToggle(task.id) },
                        onDelete = { onDelete(task.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskRow(
    task: TaskEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    JarvisPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = task.completed, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                )
                if (task.notes.isNotBlank()) {
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "Priority ${task.priority}",
                    style = MaterialTheme.typography.labelMedium,
                    color = JarvisColors.ElectricCyan,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete task",
                    tint = JarvisColors.AlertRed,
                )
            }
        }
    }
}
