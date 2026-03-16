package com.ebookapp.data.repository

import com.ebookapp.data.local.dao.ReadingChallengeDao
import com.ebookapp.data.model.ChallengeType
import com.ebookapp.data.model.ReadingChallenge
import kotlinx.coroutines.flow.Flow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRepository @Inject constructor(
    private val challengeDao: ReadingChallengeDao
) {
    
    fun getAllChallenges(): Flow<List<ReadingChallenge>> = 
        challengeDao.getAllChallenges()
    
    fun getActiveChallenges(): Flow<List<ReadingChallenge>> = 
        challengeDao.getActiveChallenges(System.currentTimeMillis())
    
    fun getCompletedChallenges(): Flow<List<ReadingChallenge>> = 
        challengeDao.getCompletedChallenges()
    
    suspend fun createChallenge(challenge: ReadingChallenge) = 
        challengeDao.insertChallenge(challenge)
    
    suspend fun updateChallengeProgress(challengeId: String, currentValue: Int) {
        challengeDao.updateProgress(challengeId, currentValue)
        
        val challenge = challengeDao.getChallengeById(challengeId)
        if (challenge != null && currentValue >= challenge.targetValue && !challenge.isCompleted) {
            challengeDao.markAsCompleted(challengeId, System.currentTimeMillis())
        }
    }
    
    suspend fun deleteChallenge(challenge: ReadingChallenge) = 
        challengeDao.deleteChallenge(challenge)
    
    suspend fun initializeDefaultChallenges() {
        val calendar = Calendar.getInstance()
        val currentTime = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_MONTH, 1 - calendar.get(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfMonth = calendar.timeInMillis
        
        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfMonth = calendar.timeInMillis
        
        val dailyChallenge = ReadingChallenge(
            id = "daily_pages_${System.currentTimeMillis()}",
            title = "Read 50 Pages Today",
            description = "Complete 50 pages of reading today",
            type = ChallengeType.DAILY_PAGES,
            targetValue = 50,
            startDate = currentTime,
            endDate = endOfDay
        )
        
        val monthlyChallenge = ReadingChallenge(
            id = "monthly_books_${System.currentTimeMillis()}",
            title = "Read 5 Books This Month",
            description = "Complete 5 books this month",
            type = ChallengeType.MONTHLY_BOOKS,
            targetValue = 5,
            startDate = startOfMonth,
            endDate = endOfMonth
        )
        
        val streakChallenge = ReadingChallenge(
            id = "reading_streak_${System.currentTimeMillis()}",
            title = "7-Day Reading Streak",
            description = "Read every day for 7 consecutive days",
            type = ChallengeType.READING_STREAK,
            targetValue = 7,
            startDate = currentTime,
            endDate = currentTime + (7 * 24 * 60 * 60 * 1000L)
        )
        
        challengeDao.insertChallenge(dailyChallenge)
        challengeDao.insertChallenge(monthlyChallenge)
        challengeDao.insertChallenge(streakChallenge)
    }
}
