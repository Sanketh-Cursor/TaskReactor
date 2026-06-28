package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gym_sessions")
data class GymSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutName: String,
    val date: Long,
    val durationMinutes: Int,
    val notes: String = ""
)

@Entity(tableName = "gym_exercises")
data class GymExercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int,
    val exerciseName: String,
    val sets: Int,
    val reps: Int,
    val weight: Float
)
