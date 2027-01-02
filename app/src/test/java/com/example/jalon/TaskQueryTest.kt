package com.example.jalon

import com.example.jalon.data.local.*
import com.example.jalon.ui.tasks.TaskQuery
import com.example.jalon.ui.tasks.TaskSort
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskQueryTest {
    private val subject = SubjectEntity(id = 1, name = "Maths")

    private fun task(id: Long, priority: Priority, day: Int) = TaskWithSubject(
        TaskEntity(id, 1, "T$id", dueDate = LocalDate.of(2027, 1, day), priority = priority),
        subject,
    )

    @Test
    fun `le tri par priorite place la haute en premier`() {
        val tasks = listOf(task(1, Priority.LOW, 3), task(2, Priority.HIGH, 9))

        val result = TaskQuery(sort = TaskSort.PRIORITY).apply(tasks)

        assertEquals(listOf(2L, 1L), result.map { it.task.id })
    }
}