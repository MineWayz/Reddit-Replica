package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val category: String = "Study Block", // "Study Block", "Exam", "Review Session", "Deadline"
    val linkedNoteOrTestId: String? = null,
    val isSyncedToGoogle: Boolean = false,
    val colorHex: String = "#6366F1"
)
