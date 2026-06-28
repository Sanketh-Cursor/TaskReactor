package com.example.data.repository

import com.example.data.database.GymDao
import com.example.data.model.GymExercise
import com.example.data.model.GymSession
import kotlinx.coroutines.flow.Flow

class GymRepository(private val gymDao: GymDao) {
    val allSessions: Flow<List<GymSession>> = gymDao.getAllSessions()
    val allExercises: Flow<List<GymExercise>> = gymDao.getAllExercises()

    suspend fun getSessionById(id: Int): GymSession? = gymDao.getSessionById(id)

    suspend fun getExercisesForSession(sessionId: Int): List<GymExercise> =
        gymDao.getExercisesForSession(sessionId)

    fun getExercisesForSessionFlow(sessionId: Int): Flow<List<GymExercise>> =
        gymDao.getExercisesForSessionFlow(sessionId)

    suspend fun insertSession(session: GymSession, exercises: List<GymExercise>): Long {
        val sessionId = gymDao.insertSession(session).toInt()
        gymDao.deleteExercisesForSession(sessionId)
        for (exercise in exercises) {
            gymDao.insertExercise(exercise.copy(sessionId = sessionId))
        }
        return sessionId.toLong()
    }

    suspend fun deleteSession(sessionId: Int) {
        gymDao.deleteSessionById(sessionId)
        gymDao.deleteExercisesForSession(sessionId)
    }
}
