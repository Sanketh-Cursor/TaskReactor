package com.example.data.repository

import com.example.data.database.HabitLogDao
import com.example.data.model.HabitCompletionLog
import kotlinx.coroutines.flow.Flow

class HabitRepository(private val habitLogDao: HabitLogDao) {
    fun getLogsForHabit(itemId: Int): Flow<List<HabitCompletionLog>> = habitLogDao.getLogsForHabit(itemId)

    fun getLogsForDate(date: String): Flow<List<HabitCompletionLog>> = habitLogDao.getLogsForDate(date)

    suspend fun logHabit(log: HabitCompletionLog) {
        habitLogDao.insert(log)
    }

    suspend fun removeLogForHabitOnDate(itemId: Int, date: String) {
        habitLogDao.deleteLogForHabitOnDate(itemId, date)
    }

    suspend fun deleteHabitLog(log: HabitCompletionLog) = habitLogDao.delete(log)
}
