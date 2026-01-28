@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.taskmanager.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.taskmanager.data.Task
import com.example.taskmanager.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class Filter { ALL, ACTIVE, DONE }

@Composable
fun TaskListScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.collectAsState(initial = emptyList())

    var newTaskTitle by remember { mutableStateOf("") }

    // Edit dialog state
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }

    // Delete confirm state
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    // Filter state
    var filter by remember { mutableStateOf(Filter.ALL) }
    val filteredTasks = when (filter) {
        Filter.ALL -> tasks
        Filter.ACTIVE -> tasks.filter { !it.isDone }
        Filter.DONE -> tasks.filter { it.isDone }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("TaskManager") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == Filter.ALL,
                    onClick = { filter = Filter.ALL },
                    label = { Text("Összes") }
                )
                FilterChip(
                    selected = filter == Filter.ACTIVE,
                    onClick = { filter = Filter.ACTIVE },
                    label = { Text("Aktív") }
                )
                FilterChip(
                    selected = filter == Filter.DONE,
                    onClick = { filter = Filter.DONE },
                    label = { Text("Kész") }
                )
            }

            // Add new task
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Új feladat") },
                    singleLine = true
                )

                Button(
                    onClick = {
                        val title = newTaskTitle.trim()
                        if (title.isNotEmpty()) {
                            viewModel.insert(Task(title = title, description = ""))
                            newTaskTitle = ""
                        }
                    },
                    enabled = newTaskTitle.trim().isNotEmpty(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text("Add")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredTasks.isEmpty()) {
                EmptyState(
                    modifier = Modifier.fillMaxSize(),
                    text = "Nincs feladat"
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        ModernTaskCard(
                            task = task,
                            onToggleDone = { checked -> viewModel.setDone(task, checked) },
                            onDelete = { taskToDelete = task },
                            onEdit = {
                                editingTask = task
                                editTitle = task.title
                                editDescription = task.description
                            }
                        )
                    }
                }
            }
        }

        // Edit dialog
        if (editingTask != null) {
            AlertDialog(
                onDismissRequest = { editingTask = null },
                title = { Text("Feladat szerkesztése") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = editTitle,
                            onValueChange = { editTitle = it },
                            label = { Text("Cím") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editDescription,
                            onValueChange = { editDescription = it },
                            label = { Text("Leírás") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val t = editingTask!!
                            viewModel.update(
                                t.copy(
                                    title = editTitle.trim(),
                                    description = editDescription.trim()
                                )
                            )
                            editingTask = null
                        },
                        enabled = editTitle.trim().isNotEmpty()
                    ) { Text("Mentés") }
                },
                dismissButton = {
                    OutlinedButton(onClick = { editingTask = null }) { Text("Mégse") }
                }
            )
        }

        // Delete confirm dialog
        if (taskToDelete != null) {
            AlertDialog(
                onDismissRequest = { taskToDelete = null },
                title = { Text("Törlés") },
                text = { Text("Biztosan törlöd?\n\n„${taskToDelete!!.title}”") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.delete(taskToDelete!!)
                            taskToDelete = null
                        }
                    ) { Text("Törlés") }
                },
                dismissButton = {
                    OutlinedButton(onClick = { taskToDelete = null }) { Text("Mégse") }
                }
            )
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier, text: String) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.List,
            contentDescription = null,
            modifier = Modifier.size(52.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Adj hozzá egy újat felül.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ModernTaskCard(
    task: Task,
    onToggleDone: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val dateText = remember(task.createdAt) {
        SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault())
            .format(Date(task.createdAt))
    }

    val containerColor by animateColorAsState(
        targetValue = if (task.isDone)
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        else
            MaterialTheme.colorScheme.surface,
        animationSpec = tween(220),
        label = "containerColor"
    )

    val titleColor by animateColorAsState(
        targetValue = if (task.isDone)
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
        else
            MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(220),
        label = "titleColor"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onToggleDone(it) }
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Törlés"
                )
            }
        }
    }
}









