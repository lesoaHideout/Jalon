package com.example.jalon.ui.tasks

import com.example.jalon.data.local.TaskStatus
import com.example.jalon.data.local.TaskWithSubject

enum class TaskSort(val label: String) { DUE_DATE("Échéance"), PRIORITY("Priorité") }

data class TaskQuery(
    val subjectId: Long? = null,
    val status: TaskStatus? = null,
    val sort: TaskSort = TaskSort.DUE_DATE,
) {
    fun apply(tasks: List<TaskWithSubject>): List<TaskWithSubject> {
        val filtered = tasks.filter {
            (subjectId == null || it.task.subjectId == subjectId) &&
                    (status == null || it.task.status == status)
        }
        return when (sort) {
            TaskSort.DUE_DATE -> filtered.sortedBy { it.task.dueDate }
            TaskSort.PRIORITY -> filtered.sortedWith(
                compareByDescending<TaskWithSubject> { it.task.priority }
                    .thenBy { it.task.dueDate },
            )
        }
    }
}