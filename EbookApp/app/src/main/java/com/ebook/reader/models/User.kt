package com.ebook.reader.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val bio: String? = null,
    val favoriteGenres: List<String> = emptyList(),
    val booksRead: Int = 0,
    val pagesRead: Int = 0,
    val readingStreak: Int = 0,
    val totalReadingTime: Long = 0,
    val joinedDate: Long = System.currentTimeMillis(),
    val isPublicProfile: Boolean = true,
    val followers: Int = 0,
    val following: Int = 0
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val userId: String,
    val totalBooksRead: Int = 0,
    val totalPagesRead: Int = 0,
    val totalReadingTime: Long = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val averageRating: Float = 0f,
    val favoriteGenre: String? = null,
    val booksThisMonth: Int = 0,
    val booksThisYear: Int = 0,
    val lastReadDate: Long? = null,
    val achievements: List<Achievement> = emptyList()
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val unlockedDate: Long? = null,
    val isUnlocked: Boolean = false
)
