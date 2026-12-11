package com.example.model

data class ActivityRecord(
    val id: Long = 0L,
    val title: String,
    val category: ActivityCategory,
    val date: CalendarDate,
    val minutes: Int,
    val energyRating: Int,
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
