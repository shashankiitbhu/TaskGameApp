package com.copsiitbhu.quidgametasks_android.data.model


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey val id: String,
    val title: String,
    val description: String? = null,
    val deadline: Long,
    val createdAt: Long,
    val denialCount: Int = 0,
    val points: Int = 100,
    val status: String = "active", // active, in_progress, completed, eliminated
    val lastReminderPercent: Int = 0,
    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val duration: Long? = null
)
