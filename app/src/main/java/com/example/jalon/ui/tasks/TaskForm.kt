package com.example.jalon.ui.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.jalon.data.local.*
import com.example.jalon.ui.components.Chips
import com.example.jalon.ui.components.DateField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskForm(form: TaskEditor, subjects: List<SubjectEntity>, viewModel: TasksViewModel) {
    ModalBottomSheet(
        onDismissRequest = viewModel::closeEditor,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (form.id == 0L) "Nouvelle tâche" else "Modifier la tâche",
                style = MaterialTheme.typography.headlineMedium,
            )
            OutlinedTextField(
                value = form.title,
                onValueChange = { value -> viewModel.edit { copy(title = value) } },
                label = { Text("Titre") },
                isError = form.titleError,
                supportingText = { if (form.titleError) Text("Le titre est obligatoire") },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(if (subjects.isEmpty()) "Crée d'abord une matière." else "Matière")
            Chips(subjects, subjects.find { it.id == form.subjectId }, { it.name }) {
                viewModel.edit { copy(subjectId = it.id) }
            }
            if (form.subjectError) {
                Text("Choisis une matière", color = MaterialTheme.colorScheme.error)
            }
            OutlinedTextField(
                value = form.description,
                onValueChange = { value -> viewModel.edit { copy(description = value) } },
                label = { Text("Description") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            DateField("Échéance", form.dueDate, { date ->
                if (date != null) viewModel.edit { copy(dueDate = date) }
            })
            DateField("Planifiée", form.plannedDate, { date ->
                viewModel.edit { copy(plannedDate = date) }
            }, clearable = true)
            Text("Priorité")
            Chips(Priority.entries, form.priority, { it.label }) {
                viewModel.edit { copy(priority = it) }
            }
            Text("Statut")
            Chips(TaskStatus.entries, form.status, { it.label }) {
                viewModel.edit { copy(status = it) }
            }
            OutlinedTextField(
                value = form.minutes,
                onValueChange = { value ->
                    viewModel.edit { copy(minutes = value.filter(Char::isDigit)) }
                },
                label = { Text("Temps estimé (minutes)") },
                isError = form.minutesError,
                supportingText = { if (form.minutesError) Text("Entre 1 et 1440") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) {
                Text("Enregistrer")
            }
        }
    }
}