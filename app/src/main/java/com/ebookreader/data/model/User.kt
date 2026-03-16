package com.ebookreader.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val bio: String? = null,
    val favoriteGenres: List<String> = emptyList(),
    val totalBooksRead: Int = 0,
    val totalPagesRead: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val joinDate: Long = System.currentTimeMillis(),
    val totalReadingTime: Long = 0, // in minutes
    val points: Int = 0,
    val level: Int = 1,
    val badges: List<String> = emptyList(),
    val readingGoal: Int = 0, // books per year
    val isPublic: Boolean = false,
    val followers: Int = 0,
    val following: Int = 0
)

data class ReadingStats(
    val totalBooksRead: Int,
    val totalPagesRead: Int,
    val totalReadingTime: Long,
    val averageRating: Float,
    val favoriteGenre: String?,
    val booksThisMonth: Int,
    val booksThisYear: Int,
    val currentStreak: Int,
    val completedChallenges: Int
)

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey
    val userId: String,
    val theme: Theme = Theme.SYSTEM,
    val fontSize: Int = 16,
    val fontFamily: String = "Default",
    val lineSpacing: Float = 1.5f,
    val brightness: Float = 1.0f,
    val pageAnimation: PageAnimation = PageAnimation.SLIDE,
    val autoBackup: Boolean = true,
    val syncWithDrive: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val dailyReminder: Boolean = false,
    val reminderTime: String = "20:00",
    val immersiveMode: Boolean = true,
    val keepScreenOn: Boolean = true,
    val volumeKeysForNavigation: Boolean = true,
    val autoNightMode: Boolean = false,
    val nightModeStart: String = "22:00",
    val nightModeEnd: String = "06:00"
)

enum class Theme {
    LIGHT,
    DARK,
    SEPIA,
    SYSTEM
}

enum class PageAnimation {
    SLIDE,
    CURL,
    FADE,
    NONE
}
