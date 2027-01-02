package com.example.jalon.ui.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import com.example.jalon.data.local.SubjectEntity
import com.example.jalon.data.local.TaskStatus
import com.example.jalon.ui.components.Chips

@Composable
fun FilterPanel(query: TaskQuery, subjects: List<SubjectEntity>, viewModel: TasksViewModel) {
    var open by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(onClick = { open = !open }) {
            Text(if (open) "Masquer les filtres" else "Filtrer et trier")
        }
        AnimatedVisibility(open) {
            Column {
                Chips(
                    options = listOf(null) + subjects.map { it.id },
                    selected = query.subjectId,
                    label = { id -> subjects.find { it.id == id }?.name ?: "Toutes matières" },
                ) { viewModel.updateQuery { copy(subjectId = it) } }
                Chips(
                    options = listOf(null) + TaskStatus.entries,
                    selected = query.status,
                    label = { it?.label ?: "Tous statuts" },
                ) { viewModel.updateQuery { copy(status = it) } }
                Text("Trier par")
                Chips(TaskSort.entries, query.sort, { it.label }) {
                    viewModel.updateQuery { copy(sort = it) }
                }
            }
        }
    }
}