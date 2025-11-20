package com.copsiitbhu.quidgametasks_android.vm


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.copsiitbhu.quidgametasks_android.data.model.Task
import com.copsiitbhu.quidgametasks_android.repository.StatsResult
import com.copsiitbhu.quidgametasks_android.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repo: TaskRepository
) : ViewModel() {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks = _tasks.asStateFlow()

    private val _stats = MutableStateFlow(
        StatsResult(
            totalScore = 0,
            totalDenials = 0,
            totalFocusTimeMs = 0L,
            playerId = 452   // placeholder, will update automatically
        )
    )

    val stats = _stats.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAllTasksFlow().collect { list ->
                _tasks.value = list
                updateStats()
            }
        }
    }

    fun addTask(title: String, description: String?, deadlineMillis: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = UUID.randomUUID().toString()
            val task = Task(
                id = id,
                title = title,
                description = description,
                deadline = deadlineMillis,
                createdAt = now,
                points = 100,
                status = "active"
            )
            repo.addTask(task)
        }
    }

    suspend fun getTaskById(id: String): Task? = repo.getTaskById(id)

    fun startDo(task: Task) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            // start only if not eliminated or completed
            if (task.status == "eliminated" || task.status == "completed") return@launch
            val updated = task.copy(status = "in_progress", startedAt = task.startedAt ?: now)
            repo.updateTask(updated)
            updateStats()
        }
    }

    fun deny(task: Task) {
        viewModelScope.launch {
            val newDenials = task.denialCount + 1
            val newPoints = (task.points - 20).coerceAtLeast(0)
            var updated = task.copy(denialCount = newDenials, points = newPoints)
            if (newDenials >= 10) {
                updated = updated.copy(status = "eliminated", completedAt = System.currentTimeMillis())
            }
            repo.updateTask(updated)
            updateStats()
        }
    }

    fun complete(task: Task) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val startedAt = task.startedAt ?: now
            val duration = now - startedAt
            val updated = task.copy(status = "completed", completedAt = now, duration = duration, startedAt = null)
            repo.updateTask(updated)
            updateStats()
        }
    }

    private fun updateStats() {
        viewModelScope.launch {
            val s = repo.getAggregatedStats()
            _stats.value = s
        }
    }
}
