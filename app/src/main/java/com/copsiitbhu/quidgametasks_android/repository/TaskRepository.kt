package com.copsiitbhu.quidgametasks_android.repository


import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.copsiitbhu.quidgametasks_android.data.db.TaskDao
import com.copsiitbhu.quidgametasks_android.data.model.Task
import com.copsiitbhu.quidgametasks_android.worker.NotificationWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.math.max

data class StatsResult(val totalScore:Int, val totalDenials:Int, val totalFocusTimeMs:Long, val playerId:Int)

class TaskRepository @Inject constructor(
    private val dao: TaskDao,
    private val context: Context
) {
    fun getAllTasksFlow() = dao.getAll()

    suspend fun getTaskById(id: String): Task? = withContext(Dispatchers.IO) { dao.getById(id) }

    suspend fun addTask(task: Task) = withContext(Dispatchers.IO) {
        dao.insert(task)
        scheduleReminders(task)
    }

    suspend fun updateTask(task: Task) = withContext(Dispatchers.IO) {
        dao.update(task)
    }

    suspend fun deleteTask(task: Task) = withContext(Dispatchers.IO) {
        dao.delete(task)
    }

    suspend fun getAggregatedStats(): StatsResult = withContext(Dispatchers.IO) {
        val all = dao.getAllOnce()
        val totalScore = all.sumOf { it.points }
        val totalDenials = all.sumOf { it.denialCount }
        val totalFocusTimeMs = all.filter { it.duration != null }.sumOf { it.duration ?: 0L }
        val completedCount = all.count { it.status == "completed" }
        val playerId = 400 + completedCount
        StatsResult(totalScore, totalDenials, totalFocusTimeMs, playerId)
    }

    // schedule only 4 main milestones and avoid spam
    suspend fun scheduleReminders(task: Task) = withContext(Dispatchers.Default) {
        val now = System.currentTimeMillis()
        val base = task.createdAt
        val totalDuration = max(0L, task.deadline - base)
        if (totalDuration <= 0L) return@withContext

        val minDelayMs = 60_000L
        val milestones = listOf(0.25, 0.5, 0.75, 0.9)

        if (task.deadline - now <= minDelayMs) {
            enqueue(task, 90, 2_000L)
            return@withContext
        }

        for (p in milestones) {
            val trigger = (base + totalDuration * p).toLong()
            val delay = trigger - now
            if (delay <= 5_000L) continue
            enqueue(task, (p * 100).toInt(), delay)
        }
    }

    private fun enqueue(task: Task, percent: Int, delayMs: Long) {
        val data = workDataOf("taskId" to task.id, "title" to task.title, "percent" to percent)
        val work = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInputData(data)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueue(work)
    }
}
