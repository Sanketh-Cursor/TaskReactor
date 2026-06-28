package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goal_items")
data class GoalItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // Work, Health, Personal, Study, Finance
    val priority: String, // Low, Medium, High
    val status: String, // Not Started, In Progress, Completed, Skipped, Missed
    val type: String, // Task, Habit, Learning, Gym, Office
    val progressPercent: Float = 0f,
    val progressCurrent: Int = 0,
    val progressTarget: Int = 1,
    val recurrence: String = "One Time", // One Time, Daily, Weekly, Monthly, Half Yearly, Yearly
    val dueDate: Long, // Epoch ms of the due date
    val originalDueDate: Long = dueDate,
    val carryForwardCount: Int = 0,
    val reminderTime: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
