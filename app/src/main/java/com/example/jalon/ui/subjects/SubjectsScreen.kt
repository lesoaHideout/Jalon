package com.example.jalon.ui.subjects

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.jalon.ui.components.GlassPage
import com.example.jalon.ui.components.glass
import com.example.jalon.ui.theme.Highlighters

@Composable
fun SubjectsScreen(viewModel: SubjectsViewModel = hiltViewModel()) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    GlassPage("Matières") {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (subjects?.isEmpty() == true) {
                item { Text("Aucune matière. Ajoute la première.") }
            }
            items(subjects.orEmpty(), key = { it.subject.id }) { item ->
                SubjectCard(
                    item = item,
                    onClick = { viewModel.openEditor(item.subject) },
                    onDelete = { viewModel.askDelete(item) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
        Button(onClick = { viewModel.openEditor() }, modifier = Modifier.fillMaxWidth()) {
            Text("Nouvelle matière")
        }
    }

    viewModel.editor?.let { form ->
        EditorDialog(form, viewModel)
    }

    viewModel.pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text("Supprimer ${item.subject.name} ?") },
            text = { Text("Ses tâches (${item.total}) seront aussi supprimées.") },
            confirmButton = { TextButton(onClick = viewModel::confirmDelete) { Text("Supprimer") } },
            dismissButton = { TextButton(onClick = viewModel::cancelDelete) { Text("Annuler") } },
        )
    }
}

@Composable
private fun SubjectCard(
    item: SubjectItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = Highlighters[item.subject.colorIndex % Highlighters.size]
    val progress by animateFloatAsState(item.progress, label = "progress")

    Column(
        modifier
            .fillMaxWidth()
            .glass(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(14.dp).background(color, CircleShape))
            Spacer(Modifier.width(10.dp))
            Text(
                item.subject.name,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDelete) { Text("Supprimer") }
        }
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text("${item.done} / ${item.total} tâches terminées")
    }
}

@Composable
private fun EditorDialog(form: SubjectEditor, viewModel: SubjectsViewModel) {
    AlertDialog(
        onDismissRequest = viewModel::closeEditor,
        title = { Text(if (form.id == 0L) "Nouvelle matière" else "Modifier la matière") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("Nom") },
                    isError = form.showError,
                    supportingText = { if (form.showError) Text("Le nom est obligatoire") },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Highlighters.forEachIndexed { index, color ->
                        val selected = index == form.colorIndex
                        Box(
                            Modifier
                                .size(36.dp)
                                .border(
                                    width = if (selected) 3.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else color,
                                    shape = CircleShape,
                                )
                                .padding(5.dp)
                                .background(color, CircleShape)
                                .selectable(selected) { viewModel.onColorChange(index) }
                                .semantics { contentDescription = "Couleur ${index + 1}" },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = viewModel::save) { Text("Enregistrer") } },
        dismissButton = { TextButton(onClick = viewModel::closeEditor) { Text("Annuler") } },
    )
}