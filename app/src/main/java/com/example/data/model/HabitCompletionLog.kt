package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_completion_logs")
data class HabitCompletionLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: Int, // GoalItem ID
    val date: String, // "YYYY-MM-DD" style key
    val status: String // "Completed", "Skipped"
)
