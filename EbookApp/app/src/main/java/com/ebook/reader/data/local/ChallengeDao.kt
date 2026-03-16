package com.ebook.reader.data.local

import androidx.room.*
import com.ebook.reader.models.ChallengeProgress
import com.ebook.reader.models.ReadingChallenge
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM reading_challenges WHERE isActive = 1 ORDER BY endDate ASC")
    fun getActiveChallenges(): Flow<List<ReadingChallenge>>

    @Query("SELECT * FROM reading_challenges WHERE isCompleted = 1 ORDER BY completedDate DESC")
    fun getCompletedChallenges(): Flow<List<ReadingChallenge>>

    @Query("SELECT * FROM reading_challenges WHERE id = :challengeId")
    fun getChallengeById(challengeId: String): Flow<ReadingChallenge?>

    @Query("SELECT * FROM reading_challenges WHERE id = :challengeId")
    suspend fun getChallengeByIdSync(challengeId: String): ReadingChallenge?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ReadingChallenge)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<ReadingChallenge>)

    @Update
    suspend fun updateChallenge(challenge: ReadingChallenge)

    @Delete
    suspend fun deleteChallenge(challenge: ReadingChallenge)

    @Query("UPDATE reading_challenges SET current = :current, isCompleted = :isCompleted WHERE id = :challengeId")
    suspend fun updateChallengeProgress(challengeId: String, current: Int, isCompleted: Boolean)

    // Challenge Progress
    @Query("SELECT * FROM challenge_progress WHERE challengeId = :challengeId AND userId = :userId")
    fun getChallengeProgress(challengeId: String, userId: String): Flow<ChallengeProgress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallengeProgress(progress: ChallengeProgress)

    @Update
    suspend fun updateChallengeProgress(progress: ChallengeProgress)

    @Query("SELECT COUNT(*) FROM reading_challenges WHERE isCompleted = 1")
    fun getCompletedChallengesCount(): Flow<Int>
}
