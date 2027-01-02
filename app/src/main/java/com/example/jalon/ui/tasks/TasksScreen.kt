package com.example.jalon.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.jalon.data.local.TaskWithSubject
import com.example.jalon.ui.components.GlassPage
import com.example.jalon.ui.components.glass
import com.example.jalon.ui.theme.Highlighters

@Composable
fun TasksScreen(viewModel: TasksViewModel = hiltViewModel()) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    GlassPage("Tâches") {
        FilterPanel(query, subjects, viewModel)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (tasks?.isEmpty() == true) {
                item { Text("Aucune tâche à afficher.") }
            }
            items(tasks.orEmpty(), key = { it.task.id }) { item ->
                TaskCard(item, viewModel, Modifier.animateItem())
            }
        }
        Button(onClick = { viewModel.openEditor() }, modifier = Modifier.fillMaxWidth()) {
            Text("Nouvelle tâche")
        }
    }

    viewModel.editor?.let { TaskForm(it, subjects, viewModel) }

    viewModel.pendingDelete?.let { task ->
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text("Supprimer la tâche ?") },
            text = { Text(task.title) },
            confirmButton = { TextButton(onClick = viewModel::confirmDelete) { Text("Supprimer") } },
            dismissButton = { TextButton(onClick = viewModel::cancelDelete) { Text("Annuler") } },
        )
    }
}

@Composable
private fun TaskCard(item: TaskWithSubject, viewModel: TasksViewModel, modifier: Modifier) {
    val (task, subject) = item
    val dateColor =
        if (task.isOverdue) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier
            .fillMaxWidth()
            .glass(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
            .clickable { viewModel.openEditor(task) }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(task.title, style = MaterialTheme.typography.titleLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            val color = Highlighters[subject.colorIndex % Highlighters.size]
            Box(Modifier.size(10.dp).background(color, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text("${subject.name} · ${task.priority.label} · ${task.estimatedMinutes} min")
        }
        Text(
            (if (task.isOverdue) "En retard · " else "") + task.dueDate.pretty(),
            color = dateColor,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            AssistChip(
                onClick = { viewModel.nextStatus(task) },
                label = { Text(task.status.label) },
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { viewModel.askDelete(task) }) { Text("Supprimer") }
        }
    }
}