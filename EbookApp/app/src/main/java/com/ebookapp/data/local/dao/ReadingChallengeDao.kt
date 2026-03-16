package com.ebookapp.data.local.dao

import androidx.room.*
import com.ebookapp.data.model.ReadingChallenge
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingChallengeDao {
    
    @Query("SELECT * FROM reading_challenges ORDER BY endDate ASC")
    fun getAllChallenges(): Flow<List<ReadingChallenge>>
    
    @Query("SELECT * FROM reading_challenges WHERE isCompleted = 0 AND endDate >= :currentDate ORDER BY endDate ASC")
    fun getActiveChallenges(currentDate: Long): Flow<List<ReadingChallenge>>
    
    @Query("SELECT * FROM reading_challenges WHERE isCompleted = 1 ORDER BY completedDate DESC")
    fun getCompletedChallenges(): Flow<List<ReadingChallenge>>
    
    @Query("SELECT * FROM reading_challenges WHERE id = :challengeId")
    suspend fun getChallengeById(challengeId: String): ReadingChallenge?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ReadingChallenge)
    
    @Update
    suspend fun updateChallenge(challenge: ReadingChallenge)
    
    @Query("UPDATE reading_challenges SET currentValue = :currentValue WHERE id = :challengeId")
    suspend fun updateProgress(challengeId: String, currentValue: Int)
    
    @Query("UPDATE reading_challenges SET isCompleted = 1, completedDate = :completedDate WHERE id = :challengeId")
    suspend fun markAsCompleted(challengeId: String, completedDate: Long)
    
    @Delete
    suspend fun deleteChallenge(challenge: ReadingChallenge)
}
