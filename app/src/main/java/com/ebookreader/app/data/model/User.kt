package com.ebookreader.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(
    @PrimaryKey
    val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val joinDate: Long = System.currentTimeMillis(),
    val totalBooksRead: Int = 0,
    val totalPagesRead: Int = 0,
    val totalReadingTime: Long = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val achievements: List<Achievement> = emptyList(),
    val favoriteGenres: List<String> = emptyList(),
    val readingGoal: ReadingGoal? = null
)

data class Achievement(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val iconUrl: String = "",
    val unlockedDate: Long? = null,
    val isUnlocked: Boolean = false
)

data class ReadingGoal(
    val booksPerYear: Int = 12,
    val pagesPerDay: Int = 20,
    val minutesPerDay: Int = 30
)

data class ReadingStats(
    val booksReadThisWeek: Int = 0,
    val booksReadThisMonth: Int = 0,
    val booksReadThisYear: Int = 0,
    val pagesReadToday: Int = 0,
    val pagesReadThisWeek: Int = 0,
    val pagesReadThisMonth: Int = 0,
    val averageReadingSpeed: Int = 0, // pages per hour
    val favoriteGenre: String = "",
    val favoriteAuthor: String = ""
)
