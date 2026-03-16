package com.ebookreader.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "reading_progress",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ReadingProgress(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookId: String,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val currentChapter: Int = 0,
    val totalChapters: Int = 0,
    val scrollPosition: Int = 0,
    val lastReadDate: Long = System.currentTimeMillis(),
    val readingTimeMinutes: Long = 0,
    val progressPercentage: Float = 0f,
    val epubCfi: String? = null, // For EPUB position tracking
    val pdfPage: Int = 0, // For PDF page tracking
    val textPosition: Int = 0 // For TXT position tracking
)

data class ReadingSession(
    val id: String,
    val bookId: String,
    val startTime: Long,
    val endTime: Long,
    val pagesRead: Int,
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_sessions")
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookId: String,
    val startTime: Long,
    val endTime: Long,
    val pagesRead: Int,
    val date: Long = System.currentTimeMillis()
)
