package com.ebookreader.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val type: ChallengeType,
    val targetValue: Int,
    val currentValue: Int = 0,
    val startDate: Long,
    val endDate: Long,
    val isCompleted: Boolean = false,
    val points: Int = 0,
    val badgeUrl: String? = null,
    val createdBy: String? = null, // User ID
    val isPublic: Boolean = false,
    val participants: Int = 0
) : Parcelable

enum class ChallengeType {
    BOOKS_READ, // Read X books
    PAGES_READ, // Read X pages
    READING_STREAK, // Read for X consecutive days
    GENRE_EXPLORER, // Read books from X different genres
    TIME_BASED, // Read for X minutes/hours
    AUTHOR_CHALLENGE, // Read books by X different authors
    SERIES_COMPLETE, // Complete X book series
    MONTHLY_GOAL, // Monthly reading goal
    YEARLY_GOAL, // Yearly reading goal
    CUSTOM // User-defined challenge
}

@Entity(tableName = "user_challenges")
data class UserChallenge(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val challengeId: String,
    val userId: String,
    val joinedDate: Long = System.currentTimeMillis(),
    val currentProgress: Int = 0,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null
)

data class ChallengeProgress(
    val challenge: Challenge,
    val progress: Float,
    val isCompleted: Boolean,
    val daysRemaining: Int
)
