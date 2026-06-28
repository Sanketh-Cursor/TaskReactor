package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.database.OfficeDao
import com.example.data.model.OfficeAttendance
import kotlinx.coroutines.flow.Flow

class OfficeRepository(context: Context, private val officeDao: OfficeDao) {
    private val prefs: SharedPreferences = context.getSharedPreferences("task_reactor_office_prefs", Context.MODE_PRIVATE)

    val allAttendance: Flow<List<OfficeAttendance>> = officeDao.getAllAttendance()

    fun getRequiredDaysPerWeek(): Int {
        return prefs.getInt("required_days_per_week", 2)
    }

    fun setRequiredDaysPerWeek(days: Int) {
        prefs.edit().putInt("required_days_per_week", days).apply()
    }

    suspend fun getAttendanceForDate(date: String): OfficeAttendance? = officeDao.getAttendanceForDate(date)

    suspend fun checkIn(date: String) {
        val existing = officeDao.getAttendanceForDate(date)
        if (existing == null) {
            officeDao.insertAttendance(OfficeAttendance(date = date, checkInTime = System.currentTimeMillis()))
        } else {
            officeDao.insertAttendance(existing.copy(checkInTime = System.currentTimeMillis()))
        }
    }

    suspend fun checkOut(date: String) {
        val existing = officeDao.getAttendanceForDate(date)
        if (existing != null) {
            officeDao.insertAttendance(existing.copy(checkOutTime = System.currentTimeMillis()))
        } else {
            officeDao.insertAttendance(OfficeAttendance(date = date, checkOutTime = System.currentTimeMillis()))
        }
    }

    suspend fun logAttendanceManually(date: String, checkIn: Long?, checkOut: Long?) {
        officeDao.insertAttendance(OfficeAttendance(date = date, checkInTime = checkIn, checkOutTime = checkOut))
    }

    suspend fun deleteAttendance(date: String) {
        officeDao.deleteAttendanceByDate(date)
    }
}
