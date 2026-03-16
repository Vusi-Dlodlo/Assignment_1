package com.ebook.reader.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_sessions")
data class ReadingSession(
    @PrimaryKey val id: String,
    val bookId: String,
    val userId: String,
    val startTime: Long,
    val endTime: Long? = null,
    val duration: Long = 0, // In milliseconds
    val pagesRead: Int = 0,
    val startPage: Int = 0,
    val endPage: Int = 0,
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_preferences")
data class ReadingPreferences(
    @PrimaryKey val userId: String,
    val fontSize: Float = 16f,
    val fontFamily: String = "default",
    val lineSpacing: Float = 1.5f,
    val brightness: Float = 0.5f,
    val backgroundColor: String = "#FFFFFF",
    val textColor: String = "#000000",
    val theme: ReadingTheme = ReadingTheme.LIGHT,
    val pageAnimation: PageAnimation = PageAnimation.CURL,
    val autoScrollSpeed: Float = 1f,
    val enableAutoScroll: Boolean = false,
    val enableImmersiveMode: Boolean = true,
    val enablePageNumbers: Boolean = true,
    val enableChapterIndicator: Boolean = true,
    val tapToTurn: Boolean = true,
    val volumeKeysToTurn: Boolean = false,
    val keepScreenOn: Boolean = true
)

enum class ReadingTheme {
    LIGHT,
    DARK,
    SEPIA,
    NIGHT,
    CUSTOM
}

enum class PageAnimation {
    NONE,
    SLIDE,
    FADE,
    CURL,
    FLIP
}
