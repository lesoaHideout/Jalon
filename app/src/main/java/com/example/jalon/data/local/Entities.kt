package com.example.jalon.data.local

import androidx.room.*
import java.time.LocalDate

enum class Priority { LOW, MEDIUM, HIGH }
enum class TaskStatus { TODO, IN_PROGRESS, DONE }

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorIndex: Int = 0,
)

@Entity(
    tableName = "tasks",
    foreignKeys = [ForeignKey(
        entity = SubjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["subjectId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("subjectId")],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val title: String,
    val description: String = "",
    val dueDate: LocalDate,
    val plannedDate: LocalDate? = null,
    val priority: Priority = Priority.MEDIUM,
    val status: TaskStatus = TaskStatus.TODO,
    val estimatedMinutes: Int = 30,
)

data class SubjectWithTasks(
    @Embedded val subject: SubjectEntity,
    @Relation(parentColumn = "id", entityColumn = "subjectId")
    val tasks: List<TaskEntity>,
)

data class TaskWithSubject(
    @Embedded val task: TaskEntity,
    @Relation(parentColumn = "subjectId", entityColumn = "id")
    val subject: SubjectEntity,
)