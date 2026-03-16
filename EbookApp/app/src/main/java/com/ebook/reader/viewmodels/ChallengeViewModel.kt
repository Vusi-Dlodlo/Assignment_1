package com.ebook.reader.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebook.reader.data.local.ChallengeDao
import com.ebook.reader.models.ChallengeProgress
import com.ebook.reader.models.ChallengeType
import com.ebook.reader.models.ReadingChallenge
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val challengeDao: ChallengeDao
) : ViewModel() {

    val activeChallenges: StateFlow<List<ReadingChallenge>> = 
        challengeDao.getActiveChallenges()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val completedChallenges: StateFlow<List<ReadingChallenge>> = 
        challengeDao.getCompletedChallenges()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    init {
        createDefaultChallenges()
    }

    private fun createDefaultChallenges() {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val now = calendar.timeInMillis
            
            // Week challenge
            calendar.add(Calendar.DAY_OF_YEAR, 7)
            val weekEnd = calendar.timeInMillis
            
            // Month challenge
            calendar.timeInMillis = now
            calendar.add(Calendar.MONTH, 1)
            val monthEnd = calendar.timeInMillis
            
            // Year challenge
            calendar.timeInMillis = now
            calendar.add(Calendar.YEAR, 1)
            val yearEnd = calendar.timeInMillis

            val defaultChallenges = listOf(
                ReadingChallenge(
                    id = "weekly_reading",
                    title = "Weekly Reader",
                    description = "Read 3 books this week",
                    type = ChallengeType.BOOKS_COUNT,
                    target = 3,
                    unit = "books",
                    startDate = now,
                    endDate = weekEnd,
                    createdBy = "system"
                ),
                ReadingChallenge(
                    id = "monthly_pages",
                    title = "Page Turner",
                    description = "Read 500 pages this month",
                    type = ChallengeType.PAGES_COUNT,
                    target = 500,
                    unit = "pages",
                    startDate = now,
                    endDate = monthEnd,
                    createdBy = "system"
                ),
                ReadingChallenge(
                    id = "reading_streak_7",
                    title = "7-Day Streak",
                    description = "Read for 7 consecutive days",
                    type = ChallengeType.READING_STREAK,
                    target = 7,
                    unit = "days",
                    startDate = now,
                    endDate = monthEnd,
                    createdBy = "system"
                ),
                ReadingChallenge(
                    id = "yearly_goal_52",
                    title = "52 Books Challenge",
                    description = "Read 52 books this year",
                    type = ChallengeType.YEARLY_GOAL,
                    target = 52,
                    unit = "books",
                    startDate = now,
                    endDate = yearEnd,
                    createdBy = "system"
                ),
                ReadingChallenge(
                    id = "genre_diversity",
                    title = "Genre Explorer",
                    description = "Read books from 5 different genres",
                    type = ChallengeType.GENRE_DIVERSITY,
                    target = 5,
                    unit = "genres",
                    startDate = now,
                    endDate = monthEnd,
                    createdBy = "system"
                ),
                ReadingChallenge(
                    id = "reading_time_600",
                    title = "Time Master",
                    description = "Read for 600 minutes this month",
                    type = ChallengeType.READING_TIME,
                    target = 600,
                    unit = "minutes",
                    startDate = now,
                    endDate = monthEnd,
                    createdBy = "system"
                )
            )

            challengeDao.insertChallenges(defaultChallenges)
        }
    }

    fun createCustomChallenge(challenge: ReadingChallenge) {
        viewModelScope.launch {
            challengeDao.insertChallenge(challenge)
        }
    }

    fun updateChallengeProgress(challengeId: String, current: Int) {
        viewModelScope.launch {
            val challenge = challengeDao.getChallengeByIdSync(challengeId)
            challenge?.let {
                val isCompleted = current >= it.target
                challengeDao.updateChallengeProgress(challengeId, current, isCompleted)
            }
        }
    }

    fun deleteChallenge(challenge: ReadingChallenge) {
        viewModelScope.launch {
            challengeDao.deleteChallenge(challenge)
        }
    }

    fun getChallengeProgress(challengeId: String, userId: String): Flow<ChallengeProgress?> {
        return challengeDao.getChallengeProgress(challengeId, userId)
    }
}
