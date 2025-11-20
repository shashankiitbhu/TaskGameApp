package com.copsiitbhu.quidgametasks_android.di

import android.content.Context
import androidx.room.Room
import com.copsiitbhu.quidgametasks_android.data.db.TaskDao
import com.copsiitbhu.quidgametasks_android.data.db.TaskDatabase
import com.copsiitbhu.quidgametasks_android.repository.TaskRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TaskDatabase {
        return Room.databaseBuilder(context, TaskDatabase::class.java, "tasks.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideTaskDao(db: TaskDatabase): TaskDao = db.taskDao()

    @Provides
    @Singleton
    fun provideRepository(dao: TaskDao, @ApplicationContext context: Context): TaskRepository {
        return TaskRepository(dao, context)
    }
}
