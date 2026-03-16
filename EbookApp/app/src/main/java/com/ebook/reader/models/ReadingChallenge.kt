package com.ebook.reader.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_challenges")
data class ReadingChallenge(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val type: ChallengeType,
    val target: Int, // Target value (e.g., number of books, pages, minutes)
    val current: Int = 0,
    val unit: String, // "books", "pages", "minutes"
    val startDate: Long,
    val endDate: Long,
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null,
    val reward: String? = null,
    val createdBy: String? = null, // "system" or user ID
    val isPublic: Boolean = false,
    val participants: Int = 0
)

enum class ChallengeType {
    BOOKS_COUNT,        // Read X books
    PAGES_COUNT,        // Read X pages
    READING_TIME,       // Read for X minutes
    GENRE_DIVERSITY,    // Read books from X different genres
    READING_STREAK,     // Read for X consecutive days
    WEEKLY_GOAL,        // Read X books per week
    MONTHLY_GOAL,       // Read X books per month
    YEARLY_GOAL,        // Read X books per year
    CUSTOM              // Custom challenge
}

@Entity(tableName = "challenge_progress")
data class ChallengeProgress(
    @PrimaryKey val id: String,
    val challengeId: String,
    val userId: String,
    val progress: Int = 0,
    val booksRead: List<String> = emptyList(),
    val lastUpdated: Long = System.currentTimeMillis(),
    val milestones: List<Milestone> = emptyList()
)

data class Milestone(
    val percentage: Int,
    val achieved: Boolean = false,
    val achievedDate: Long? = null
)
