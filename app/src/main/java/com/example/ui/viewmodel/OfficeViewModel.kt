package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.OfficeAttendance
import com.example.data.repository.OfficeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class OfficeViewModel(private val officeRepository: OfficeRepository) : ViewModel() {

    val attendanceLogs: StateFlow<List<OfficeAttendance>> = officeRepository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getRequiredDays(): Int = officeRepository.getRequiredDaysPerWeek()

    fun setRequiredDays(days: Int) {
        officeRepository.setRequiredDaysPerWeek(days)
    }

    fun checkInToday() {
        viewModelScope.launch {
            val todayStr = getTodayDateString()
            officeRepository.checkIn(todayStr)
        }
    }

    fun checkOutToday() {
        viewModelScope.launch {
            val todayStr = getTodayDateString()
            officeRepository.checkOut(todayStr)
        }
    }

    fun deleteAttendance(date: String) {
        viewModelScope.launch {
            officeRepository.deleteAttendance(date)
        }
    }

    fun logManual(date: String, checkIn: Long?, checkOut: Long?) {
        viewModelScope.launch {
            officeRepository.logAttendanceManually(date, checkIn, checkOut)
        }
    }

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // Calculations for the current week
    fun getCurrentWeekStats(): OfficeWeekStats {
        val weekDates = getCurrentWeekDates()
        val logs = attendanceLogs.value
        val completedThisWeek = logs.count { it.date in weekDates && it.checkInTime != null }
        val target = getRequiredDays()
        val remaining = (target - completedThisWeek).coerceAtLeast(0)
        val completionPercent = if (target > 0) {
            ((completedThisWeek.toFloat() / target.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else {
            100
        }

        // Target at risk warning: If remaining days are more than days left in the week
        val cal = Calendar.getInstance()
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // 1=Sunday, 2=Monday, ... 7=Saturday
        val daysLeftInWeek = when (dayOfWeek) {
            Calendar.SUNDAY -> 0
            Calendar.MONDAY -> 6
            Calendar.TUESDAY -> 5
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 2
            Calendar.SATURDAY -> 1
            else -> 0
        }
        val isAtRisk = remaining > daysLeftInWeek

        return OfficeWeekStats(
            requiredDays = target,
            completedDays = completedThisWeek,
            remainingDays = remaining,
            completionPercent = completionPercent,
            isAtRisk = isAtRisk
        )
    }

    private fun getCurrentWeekDates(): List<String> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        // Align to Monday of current week
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val dates = mutableListOf<String>()
        for (i in 0 until 7) {
            dates.add(sdf.format(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return dates
    }
}

data class OfficeWeekStats(
    val requiredDays: Int,
    val completedDays: Int,
    val remainingDays: Int,
    val completionPercent: Int,
    val isAtRisk: Boolean
)
