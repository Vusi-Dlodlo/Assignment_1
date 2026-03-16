package com.ebook.reader.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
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
    ],
    indices = [Index("bookId")]
)
data class ReadingProgress(
    @PrimaryKey val bookId: String,
    val currentPage: Int = 0,
    val currentPosition: Int = 0, // Character position for text-based formats
    val progress: Float = 0f, // Percentage 0-100
    val totalReadingTime: Long = 0, // In milliseconds
    val lastReadDate: Long = System.currentTimeMillis(),
    val startedDate: Long = System.currentTimeMillis(),
    val isFinished: Boolean = false,
    val finishedDate: Long? = null,
    val bookmarks: List<Bookmark> = emptyList(),
    val highlights: List<Highlight> = emptyList(),
    val notes: List<Note> = emptyList()
)

data class Bookmark(
    val id: String,
    val page: Int,
    val position: Int,
    val title: String? = null,
    val createdDate: Long = System.currentTimeMillis()
)

data class Highlight(
    val id: String,
    val page: Int,
    val startPosition: Int,
    val endPosition: Int,
    val text: String,
    val color: String = "#FFFF00",
    val createdDate: Long = System.currentTimeMillis()
)

data class Note(
    val id: String,
    val page: Int,
    val position: Int,
    val text: String,
    val content: String,
    val createdDate: Long = System.currentTimeMillis(),
    val modifiedDate: Long = System.currentTimeMillis()
)
