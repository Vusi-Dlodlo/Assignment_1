package com.ebookreader.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_progress")
data class ReadingProgress(
    @PrimaryKey
    val bookId: String = "",
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val currentChapter: Int = 0,
    val scrollPosition: Float = 0f,
    val progressPercentage: Float = 0f,
    val lastReadDate: Long = System.currentTimeMillis(),
    val totalReadingTime: Long = 0, // in milliseconds
    val bookmarks: List<Bookmark> = emptyList(),
    val highlights: List<Highlight> = emptyList(),
    val notes: List<Note> = emptyList()
)

data class Bookmark(
    val id: String = "",
    val page: Int = 0,
    val chapter: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class Highlight(
    val id: String = "",
    val text: String = "",
    val page: Int = 0,
    val color: String = "#FFFF00",
    val timestamp: Long = System.currentTimeMillis()
)

data class Note(
    val id: String = "",
    val text: String = "",
    val page: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
