package com.example.jalon.data.repository

import com.example.jalon.data.local.SubjectDao
import com.example.jalon.data.local.SubjectEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectRepository @Inject constructor(private val dao: SubjectDao) {
    fun observeAll() = dao.observeAll()
    suspend fun save(subject: SubjectEntity) = dao.upsert(subject)
    suspend fun delete(subject: SubjectEntity) = dao.delete(subject)
}