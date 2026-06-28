package com.example.data.repository

import com.example.data.database.CarryForwardDao
import com.example.data.database.GoalItemDao
import com.example.data.model.CarryForwardHistory
import com.example.data.model.GoalItem
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class TaskRepository(
    private val goalItemDao: GoalItemDao,
    private val carryForwardDao: CarryForwardDao
) {
    val allItems: Flow<List<GoalItem>> = goalItemDao.getAllItems()
    val carryForwardHistory: Flow<List<CarryForwardHistory>> = carryForwardDao.getAllHistory()

    fun getItemsByType(type: String): Flow<List<GoalItem>> = goalItemDao.getItemsByType(type)

    suspend fun getItemById(id: Int): GoalItem? = goalItemDao.getItemById(id)

    suspend fun insert(item: GoalItem): Long = goalItemDao.insert(item)

    suspend fun update(item: GoalItem) = goalItemDao.update(item)

    suspend fun delete(item: GoalItem) = goalItemDao.delete(item)

    suspend fun deleteById(id: Int) = goalItemDao.deleteById(id)

    fun getItemsForDateRange(start: Long, end: Long): Flow<List<GoalItem>> =
        goalItemDao.getItemsForDateRange(start, end)

    suspend fun processCarryForwards() {
        val todayMidnight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val unfinishedItems = goalItemDao.getAllUnfinishedItems()

        for (item in unfinishedItems) {
            // Check if overdue
            if (item.dueDate < todayMidnight) {
                val origDueDate = item.dueDate
                var newDueDate = origDueDate
                val cal = Calendar.getInstance().apply { timeInMillis = origDueDate }

                val incremented = when (item.recurrence) {
                    "Daily" -> {
                        while (newDueDate < todayMidnight) {
                            cal.add(Calendar.DAY_OF_YEAR, 1)
                            newDueDate = cal.timeInMillis
                        }
                        true
                    }
                    "Weekly" -> {
                        while (newDueDate < todayMidnight) {
                            cal.add(Calendar.WEEK_OF_YEAR, 1)
                            newDueDate = cal.timeInMillis
                        }
                        true
                    }
                    "Monthly" -> {
                        while (newDueDate < todayMidnight) {
                            cal.add(Calendar.MONTH, 1)
                            newDueDate = cal.timeInMillis
                        }
                        true
                    }
                    "Half Yearly" -> {
                        while (newDueDate < todayMidnight) {
                            cal.add(Calendar.MONTH, 6)
                            newDueDate = cal.timeInMillis
                        }
                        true
                    }
                    "Yearly" -> {
                        while (newDueDate < todayMidnight) {
                            cal.add(Calendar.YEAR, 1)
                            newDueDate = cal.timeInMillis
                        }
                        true
                    }
                    else -> false // One Time tasks don't auto-schedule forward but are retained
                }

                if (incremented) {
                    val updatedCount = item.carryForwardCount + 1
                    val updatedItem = item.copy(
                        dueDate = newDueDate,
                        originalDueDate = if (item.carryForwardCount == 0) origDueDate else item.originalDueDate,
                        carryForwardCount = updatedCount
                    )
                    goalItemDao.update(updatedItem)

                    // Log history
                    val historyRecord = CarryForwardHistory(
                        itemId = item.id,
                        originalDueDate = origDueDate,
                        carriedToDate = newDueDate,
                        carryForwardCount = updatedCount,
                        title = item.title,
                        type = item.type
                    )
                    carryForwardDao.insert(historyRecord)
                }
            }
        }
    }
}
