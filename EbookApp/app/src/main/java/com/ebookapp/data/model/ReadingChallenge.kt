package com.ebookapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_challenges")
data class ReadingChallenge(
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
    val completedDate: Long? = null
) {
    val progress: Float
        get() = if (targetValue > 0) currentValue.toFloat() / targetValue else 0f
}

enum class ChallengeType {
    DAILY_PAGES,
    MONTHLY_BOOKS,
    YEARLY_BOOKS,
    READING_STREAK,
    TOTAL_PAGES,
    READING_TIME
}
