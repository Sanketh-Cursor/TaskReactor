package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "carry_forward_history")
data class CarryForwardHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: Int,
    val originalDueDate: Long,
    val carriedToDate: Long,
    val carryForwardCount: Int,
    val title: String,
    val type: String
)
