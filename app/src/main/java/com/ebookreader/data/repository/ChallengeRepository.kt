package com.ebookreader.data.repository

import com.ebookreader.data.local.ChallengeDao
import com.ebookreader.data.model.Challenge
import com.ebookreader.data.model.ChallengeType
import com.ebookreader.data.model.UserChallenge
import com.ebookreader.data.remote.FirebaseService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRepository @Inject constructor(
    private val challengeDao: ChallengeDao,
    private val firebaseService: FirebaseService
) {
    fun getAllChallenges(): Flow<List<Challenge>> = challengeDao.getAllChallenges()

    fun getChallengeById(challengeId: String): Flow<Challenge?> =
        challengeDao.getChallengeById(challengeId)

    fun getChallengesByType(type: ChallengeType): Flow<List<Challenge>> =
        challengeDao.getChallengesByType(type)

    fun getActiveChallenges(): Flow<List<Challenge>> = challengeDao.getActiveChallenges()

    fun getCompletedChallenges(): Flow<List<Challenge>> = challengeDao.getCompletedChallenges()

    fun getPublicChallenges(): Flow<List<Challenge>> = challengeDao.getPublicChallenges()

    suspend fun insertChallenge(challenge: Challenge) {
        challengeDao.insertChallenge(challenge)
    }

    suspend fun insertChallenges(challenges: List<Challenge>) {
        challengeDao.insertChallenges(challenges)
    }

    suspend fun updateChallenge(challenge: Challenge) {
        challengeDao.updateChallenge(challenge)
    }

    suspend fun deleteChallenge(challenge: Challenge) {
        challengeDao.deleteChallenge(challenge)
    }

    suspend fun updateChallengeProgress(challengeId: String, currentValue: Int, isCompleted: Boolean) {
        challengeDao.updateChallengeProgress(challengeId, currentValue, isCompleted)
    }

    fun getUserChallenges(userId: String): Flow<List<UserChallenge>> =
        challengeDao.getUserChallenges(userId)

    fun getUserChallenge(userId: String, challengeId: String): Flow<UserChallenge?> =
        challengeDao.getUserChallenge(userId, challengeId)

    fun getActiveUserChallenges(userId: String): Flow<List<UserChallenge>> =
        challengeDao.getActiveUserChallenges(userId)

    fun getCompletedUserChallenges(userId: String): Flow<List<UserChallenge>> =
        challengeDao.getCompletedUserChallenges(userId)

    suspend fun insertUserChallenge(userChallenge: UserChallenge) {
        challengeDao.insertUserChallenge(userChallenge)
    }

    suspend fun updateUserChallenge(userChallenge: UserChallenge) {
        challengeDao.updateUserChallenge(userChallenge)
    }

    suspend fun deleteUserChallenge(userChallenge: UserChallenge) {
        challengeDao.deleteUserChallenge(userChallenge)
    }

    suspend fun updateUserChallengeProgress(
        userId: String,
        challengeId: String,
        progress: Int,
        isCompleted: Boolean
    ) {
        challengeDao.updateUserChallengeProgress(userId, challengeId, progress, isCompleted)
    }

    suspend fun syncPublicChallenges(): Result<Unit> {
        return try {
            val result = firebaseService.getPublicChallenges()
            result.getOrNull()?.let { challenges ->
                insertChallenges(challenges)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPublicChallenge(challenge: Challenge): Result<Unit> {
        return firebaseService.createChallenge(challenge)
    }
}
