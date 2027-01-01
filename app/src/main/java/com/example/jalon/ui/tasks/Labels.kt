package com.example.jalon.ui.tasks

import com.example.jalon.data.local.Priority
import com.example.jalon.data.local.TaskEntity
import com.example.jalon.data.local.TaskStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val Priority.label get() = when (this) {
    Priority.LOW -> "Basse"
    Priority.MEDIUM -> "Moyenne"
    Priority.HIGH -> "Haute"
}

val TaskStatus.label get() = when (this) {
    TaskStatus.TODO -> "À faire"
    TaskStatus.IN_PROGRESS -> "En cours"
    TaskStatus.DONE -> "Terminée"
}

val TaskEntity.isOverdue get() = status != TaskStatus.DONE && dueDate.isBefore(LocalDate.now())

private val dateFormat = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.FRENCH)
fun LocalDate.pretty(): String = format(dateFormat)