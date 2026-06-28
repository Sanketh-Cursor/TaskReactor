package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "office_attendance")
data class OfficeAttendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "YYYY-MM-DD" style key
    val checkInTime: Long? = null,
    val checkOutTime: Long? = null
)
