package com.ebookapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val userId: String,
    val displayName: String,
    val email: String,
    val photoUrl: String? = null,
    val totalBooksRead: Int = 0,
    val totalPagesRead: Int = 0,
    val totalReadingTimeMinutes: Long = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val joinDate: Long = System.currentTimeMillis(),
    val favoriteGenres: List<String> = emptyList()
)
