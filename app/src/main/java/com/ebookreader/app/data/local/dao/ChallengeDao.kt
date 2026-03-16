package com.ebookreader.app.data.local.dao

import androidx.room.*
import com.ebookreader.app.data.model.Challenge
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges ORDER BY startDate DESC")
    fun getAllChallenges(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE id = :challengeId")
    fun getChallengeById(challengeId: String): Flow<Challenge?>

    @Query("SELECT * FROM challenges WHERE isActive = 1 AND isCompleted = 0 ORDER BY endDate ASC")
    fun getActiveChallenges(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE isCompleted = 1 ORDER BY endDate DESC")
    fun getCompletedChallenges(): Flow<List<Challenge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: Challenge)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<Challenge>)

    @Update
    suspend fun updateChallenge(challenge: Challenge)

    @Delete
    suspend fun deleteChallenge(challenge: Challenge)

    @Query("UPDATE challenges SET currentValue = :value WHERE id = :challengeId")
    suspend fun updateChallengeProgress(challengeId: String, value: Int)

    @Query("UPDATE challenges SET isCompleted = 1 WHERE id = :challengeId")
    suspend fun markChallengeCompleted(challengeId: String)
}
