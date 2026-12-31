package com.example.jalon.di

import android.content.Context
import androidx.room.Room
import com.example.jalon.data.local.JalonDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): JalonDatabase =
        Room.databaseBuilder(context, JalonDatabase::class.java, "jalon.db").build()

    @Provides
    fun provideSubjectDao(db: JalonDatabase) = db.subjectDao()

    @Provides
    fun provideTaskDao(db: JalonDatabase) = db.taskDao()
}