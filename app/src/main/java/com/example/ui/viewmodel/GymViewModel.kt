package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.GymExercise
import com.example.data.model.GymSession
import com.example.data.repository.GymRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class GymViewModel(private val gymRepository: GymRepository) : ViewModel() {

    val sessions: StateFlow<List<GymSession>> = gymRepository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exercises: StateFlow<List<GymExercise>> = gymRepository.allExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Personal Records: Maps exercise name to highest weight achieved
    val personalRecords: StateFlow<Map<String, Float>> = gymRepository.allExercises
        .map { list ->
            list.groupBy { it.exerciseName.trim().lowercase() }
                .mapValues { entry ->
                    entry.value.maxOfOrNull { it.weight } ?: 0f
                }
                .mapKeys { entry ->
                    // Re-capitalize the name for nice display
                    list.firstOrNull { it.exerciseName.trim().lowercase() == entry.key }?.exerciseName ?: entry.key
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun insertSession(workoutName: String, durationMinutes: Int, exercisesList: List<GymExercise>, date: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            val session = GymSession(
                workoutName = workoutName,
                durationMinutes = durationMinutes,
                date = date
            )
            gymRepository.insertSession(session, exercisesList)
        }
    }

    fun deleteSession(sessionId: Int) {
        viewModelScope.launch {
            gymRepository.deleteSession(sessionId)
        }
    }

    suspend fun getExercisesForSession(sessionId: Int): List<GymExercise> {
        return gymRepository.getExercisesForSession(sessionId)
    }

    fun getWeeklyWorkoutCount(): Int {
        val now = System.currentTimeMillis()
        val range = 7 * 24 * 60 * 60 * 1000L
        return sessions.value.count { it.date >= (now - range) }
    }

    fun getMonthlyWorkoutCount(): Int {
        val now = System.currentTimeMillis()
        val range = 30L * 24 * 60 * 60 * 1000L
        return sessions.value.count { it.date >= (now - range) }
    }
}
