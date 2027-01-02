package com.example.jalon.ui.planning

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.jalon.data.local.TaskStatus
import com.example.jalon.ui.components.Chips
import com.example.jalon.ui.components.GlassPage
import com.example.jalon.ui.components.glass
import com.example.jalon.ui.tasks.pretty

@Composable
fun PlanningScreen(viewModel: PlanningViewModel = hiltViewModel()) {
    val period by viewModel.period.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()

    GlassPage("Planning") {
        Chips(listOf(false, true), period.weekly, { if (it) "Semaine" else "Jour" }) {
            viewModel.setWeekly(it)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { viewModel.shift(-1) }) { Text("‹ Avant") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = viewModel::today) { Text("Aujourd'hui") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { viewModel.shift(1) }) { Text("Après ›") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            period.days.forEach { day ->
                val ofDay = tasks.filter { it.task.plannedDate == day }
                item(key = day.toString()) {
                    val minutes = ofDay.sumOf { it.task.estimatedMinutes }
                    Text(
                        "${day.pretty()} · $minutes min",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                if (ofDay.isEmpty()) {
                    item(key = "empty-$day") { Text("Rien de prévu.") }
                }
                items(ofDay, key = { it.task.id }) { (task, subject) ->
                    Row(
                        Modifier
                            .animateItem()
                            .fillMaxWidth()
                            .glass(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = task.status == TaskStatus.DONE,
                            onCheckedChange = { viewModel.toggleDone(task) },
                        )
                        Column {
                            Text(task.title)
                            Text(subject.name, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}