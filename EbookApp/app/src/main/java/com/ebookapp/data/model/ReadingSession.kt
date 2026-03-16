package com.ebookapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_sessions")
data class ReadingSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookId: String,
    val startTime: Long,
    val endTime: Long,
    val pagesRead: Int,
    val date: Long = System.currentTimeMillis()
) {
    val durationMinutes: Long
        get() = (endTime - startTime) / 60000
}
