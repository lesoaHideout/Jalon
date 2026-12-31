package com.example.jalon.data.local

import androidx.room.*
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromDate(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun toDate(day: Long?): LocalDate? = day?.let(LocalDate::ofEpochDay)
}

@Database(entities = [SubjectEntity::class, TaskEntity::class], version = 1)
@TypeConverters(Converters::class)
abstract class JalonDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun taskDao(): TaskDao
}