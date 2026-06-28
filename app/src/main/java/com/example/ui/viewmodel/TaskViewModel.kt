package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CarryForwardHistory
import com.example.data.model.GoalItem
import com.example.data.model.HabitCompletionLog
import com.example.data.repository.HabitRepository
import com.example.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TaskViewModel(
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository
) : ViewModel() {

    // Load and run carry forwards on initial creation
    init {
        viewModelScope.launch {
            taskRepository.processCarryForwards()
        }
    }

    val allItems: StateFlow<List<GoalItem>> = taskRepository.allItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val carryHistory: StateFlow<List<CarryForwardHistory>> = taskRepository.carryForwardHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Map of habit ID to its completion logs
    private val _habitLogs = MutableStateFlow<Map<Int, List<HabitCompletionLog>>>(emptyMap())
    val habitLogs = _habitLogs.asStateFlow()

    fun loadLogsForHabit(itemId: Int) {
        viewModelScope.launch {
            habitRepository.getLogsForHabit(itemId).collect { logs ->
                _habitLogs.value = _habitLogs.value.toMutableMap().apply {
                    put(itemId, logs)
                }
            }
        }
    }

    fun logHabitStatus(itemId: Int, dateStr: String, status: String) {
        viewModelScope.launch {
            if (status == "Cleared") {
                habitRepository.removeLogForHabitOnDate(itemId, dateStr)
            } else {
                habitRepository.logHabit(
                    HabitCompletionLog(itemId = itemId, date = dateStr, status = status)
                )
            }
            loadLogsForHabit(itemId)
        }
    }

    fun addItem(
        title: String,
        description: String,
        category: String,
        priority: String,
        type: String, // Task, Habit, Learning, Gym, Office
        recurrence: String,
        dueDate: Long,
        progressCurrent: Int = 0,
        progressTarget: Int = 1,
        reminderTime: Long? = null,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val progressPercent = if (progressTarget > 0) {
                (progressCurrent.toFloat() / progressTarget.toFloat()) * 100f
            } else {
                0f
            }
            val newItem = GoalItem(
                title = title,
                description = description,
                category = category,
                priority = priority,
                type = type,
                recurrence = recurrence,
                dueDate = dueDate,
                originalDueDate = dueDate,
                progressCurrent = progressCurrent,
                progressTarget = progressTarget,
                progressPercent = progressPercent,
                reminderTime = reminderTime,
                notes = notes,
                status = "Not Started"
            )
            taskRepository.insert(newItem)
        }
    }

    fun updateItemStatus(item: GoalItem, newStatus: String) {
        viewModelScope.launch {
            val isCompleted = newStatus == "Completed"
            val currentProgress = if (isCompleted) item.progressTarget else item.progressCurrent
            val percent = if (item.progressTarget > 0) {
                (currentProgress.toFloat() / item.progressTarget.toFloat()) * 100f
            } else {
                0f
            }
            taskRepository.update(item.copy(
                status = newStatus,
                progressCurrent = currentProgress,
                progressPercent = percent
            ))
        }
    }

    fun updateItemProgress(item: GoalItem, progress: Int) {
        viewModelScope.launch {
            val finalProgress = progress.coerceIn(0, item.progressTarget)
            val percent = if (item.progressTarget > 0) {
                (finalProgress.toFloat() / item.progressTarget.toFloat()) * 100f
            } else {
                0f
            }
            val status = when {
                finalProgress == item.progressTarget -> "Completed"
                finalProgress > 0 -> "In Progress"
                else -> "Not Started"
            }
            taskRepository.update(item.copy(
                progressCurrent = finalProgress,
                progressPercent = percent,
                status = status
            ))
        }
    }

    fun updateItemNotes(item: GoalItem, newNotes: String) {
        viewModelScope.launch {
            taskRepository.update(item.copy(notes = newNotes))
        }
    }

    fun deleteItem(item: GoalItem) {
        viewModelScope.launch {
            taskRepository.delete(item)
        }
    }

    fun deleteItemById(id: Int) {
        viewModelScope.launch {
            taskRepository.deleteById(id)
        }
    }

    // Dynamic stats computation for different ranges
    fun calculateStats(items: List<GoalItem>, range: String): AnalyticsStats {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val todayMidnight = cal.timeInMillis

        val filtered = when (range) {
            "Today" -> {
                items.filter {
                    val itemDay = Calendar.getInstance().apply { timeInMillis = it.dueDate }
                    val today = Calendar.getInstance()
                    itemDay.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                            itemDay.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
                }
            }
            "Weekly" -> {
                val start = todayMidnight - (7 * 24 * 60 * 60 * 1000L)
                items.filter { it.dueDate >= start }
            }
            "Monthly" -> {
                val start = todayMidnight - (30L * 24 * 60 * 60 * 1000L)
                items.filter { it.dueDate >= start }
            }
            "Half Yearly" -> {
                val start = todayMidnight - (182L * 24 * 60 * 60 * 1000L)
                items.filter { it.dueDate >= start }
            }
            "Yearly" -> {
                val start = todayMidnight - (365L * 24 * 60 * 60 * 1000L)
                items.filter { it.dueDate >= start }
            }
            else -> items // Lifetime
        }

        val total = filtered.size
        val completed = filtered.count { it.status == "Completed" }
        val pending = filtered.count { it.status == "Not Started" || it.status == "In Progress" }
        val missed = filtered.count { it.status == "Missed" }
        val skipped = filtered.count { it.status == "Skipped" }

        val rate = if (total > 0) (completed.toFloat() / total.toFloat() * 100f).toInt() else 0

        return AnalyticsStats(
            total = total,
            completed = completed,
            pending = pending,
            missed = missed,
            skipped = skipped,
            completionRate = rate
        )
    }
}

data class AnalyticsStats(
    val total: Int,
    val completed: Int,
    val pending: Int,
    val missed: Int,
    val skipped: Int,
    val completionRate: Int
)
