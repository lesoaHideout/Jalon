package com.example.jalon.data.local

import androidx.room.*
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Transaction
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<SubjectWithTasks>>

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun findById(id: Long): SubjectEntity?

    @Upsert
    suspend fun upsert(subject: SubjectEntity)

    @Delete
    suspend fun delete(subject: SubjectEntity)
}

@Dao
interface TaskDao {
    @Transaction
    @Query("SELECT * FROM tasks ORDER BY dueDate")
    fun observeAll(): Flow<List<TaskWithSubject>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE plannedDate BETWEEN :from AND :to ORDER BY plannedDate")
    fun observePlanned(from: LocalDate, to: LocalDate): Flow<List<TaskWithSubject>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun findById(id: Long): TaskEntity?

    @Upsert
    suspend fun upsert(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)
}