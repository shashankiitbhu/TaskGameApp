package com.copsiitbhu.quidgametasks_android.data.db

import androidx.room.*
import com.copsiitbhu.quidgametasks_android.data.model.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Task>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllOnce(): List<Task>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): Task?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task)

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE status = 'completed'")
    suspend fun getCompletedCount(): Int
}
