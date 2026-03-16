package com.ebookreader.data.local

import androidx.room.*
import com.ebookreader.data.model.Challenge
import com.ebookreader.data.model.ChallengeType
import com.ebookreader.data.model.UserChallenge
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenges ORDER BY endDate ASC")
    fun getAllChallenges(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE id = :challengeId")
    fun getChallengeById(challengeId: String): Flow<Challenge?>

    @Query("SELECT * FROM challenges WHERE type = :type ORDER BY endDate ASC")
    fun getChallengesByType(type: ChallengeType): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE isCompleted = 0 ORDER BY endDate ASC")
    fun getActiveChallenges(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE isCompleted = 1 ORDER BY endDate DESC")
    fun getCompletedChallenges(): Flow<List<Challenge>>

    @Query("SELECT * FROM challenges WHERE isPublic = 1 ORDER BY participants DESC")
    fun getPublicChallenges(): Flow<List<Challenge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: Challenge)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<Challenge>)

    @Update
    suspend fun updateChallenge(challenge: Challenge)

    @Delete
    suspend fun deleteChallenge(challenge: Challenge)

    @Query("UPDATE challenges SET currentValue = :currentValue, isCompleted = :isCompleted WHERE id = :challengeId")
    suspend fun updateChallengeProgress(challengeId: String, currentValue: Int, isCompleted: Boolean)

    // User Challenges
    @Query("SELECT * FROM user_challenges WHERE userId = :userId")
    fun getUserChallenges(userId: String): Flow<List<UserChallenge>>

    @Query("SELECT * FROM user_challenges WHERE userId = :userId AND challengeId = :challengeId")
    fun getUserChallenge(userId: String, challengeId: String): Flow<UserChallenge?>

    @Query("SELECT * FROM user_challenges WHERE userId = :userId AND isCompleted = 0")
    fun getActiveUserChallenges(userId: String): Flow<List<UserChallenge>>

    @Query("SELECT * FROM user_challenges WHERE userId = :userId AND isCompleted = 1")
    fun getCompletedUserChallenges(userId: String): Flow<List<UserChallenge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserChallenge(userChallenge: UserChallenge)

    @Update
    suspend fun updateUserChallenge(userChallenge: UserChallenge)

    @Delete
    suspend fun deleteUserChallenge(userChallenge: UserChallenge)

    @Query("UPDATE user_challenges SET currentProgress = :progress, isCompleted = :isCompleted WHERE userId = :userId AND challengeId = :challengeId")
    suspend fun updateUserChallengeProgress(userId: String, challengeId: String, progress: Int, isCompleted: Boolean)
}
