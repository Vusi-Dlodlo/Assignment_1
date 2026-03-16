package com.ebookreader.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val type: ChallengeType = ChallengeType.DAILY_READING,
    val targetValue: Int = 0,
    val currentValue: Int = 0,
    val unit: String = "pages",
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val participants: Int = 0,
    val reward: String = "",
    val iconUrl: String = ""
)

enum class ChallengeType {
    DAILY_READING,          // Read X pages/minutes daily
    WEEKLY_GOAL,            // Read X books per week
    MONTHLY_GOAL,           // Read X books per month
    GENRE_EXPLORER,         // Read books from X different genres
    READING_STREAK,         // Read for X consecutive days
    PAGE_MARATHON,          // Read X total pages
    SPEED_READER,           // Complete a book in X days
    DIVERSE_READING,        // Read books by X different authors
    CLASSIC_CHALLENGE,      // Read X classic books
    NEW_RELEASES,           // Read X books published this year
    CUSTOM                  // User-defined challenge
}

data class ChallengeProgress(
    val challengeId: String = "",
    val userId: String = "",
    val progress: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis(),
    val milestones: List<Milestone> = emptyList()
)

data class Milestone(
    val value: Int = 0,
    val achieved: Boolean = false,
    val achievedDate: Long? = null
)
