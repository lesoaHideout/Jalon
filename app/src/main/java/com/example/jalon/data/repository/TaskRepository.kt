package com.example.jalon.data.repository

import com.example.jalon.data.local.TaskDao
import com.example.jalon.data.local.TaskEntity
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(private val dao: TaskDao) {
    fun observeAll() = dao.observeAll()
    fun observePlanned(from: LocalDate, to: LocalDate) = dao.observePlanned(from, to)
    suspend fun save(task: TaskEntity) = dao.upsert(task)
    suspend fun delete(task: TaskEntity) = dao.delete(task)
}