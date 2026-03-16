package com.ebookreader.app.data.repository

import com.ebookreader.app.data.local.dao.ChallengeDao
import com.ebookreader.app.data.model.Challenge
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRepository @Inject constructor(
    private val challengeDao: ChallengeDao,
    private val firestore: FirebaseFirestore
) {
    fun getAllChallenges(): Flow<List<Challenge>> = challengeDao.getAllChallenges()

    fun getChallengeById(challengeId: String): Flow<Challenge?> =
        challengeDao.getChallengeById(challengeId)

    fun getActiveChallenges(): Flow<List<Challenge>> = challengeDao.getActiveChallenges()

    fun getCompletedChallenges(): Flow<List<Challenge>> = challengeDao.getCompletedChallenges()

    suspend fun insertChallenge(challenge: Challenge) {
        challengeDao.insertChallenge(challenge)
        syncChallengeToFirestore(challenge)
    }

    suspend fun updateChallenge(challenge: Challenge) {
        challengeDao.updateChallenge(challenge)
        syncChallengeToFirestore(challenge)
    }

    suspend fun updateChallengeProgress(challengeId: String, value: Int) {
        challengeDao.updateChallengeProgress(challengeId, value)
    }

    suspend fun markChallengeCompleted(challengeId: String) {
        challengeDao.markChallengeCompleted(challengeId)
    }

    suspend fun deleteChallenge(challenge: Challenge) {
        challengeDao.deleteChallenge(challenge)
    }

    private suspend fun syncChallengeToFirestore(challenge: Challenge) {
        try {
            firestore.collection("challenges")
                .document(challenge.id)
                .set(challenge)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncChallengesFromFirestore() {
        try {
            val snapshot = firestore.collection("challenges")
                .get()
                .await()

            val challenges = snapshot.documents.mapNotNull { it.toObject(Challenge::class.java) }
            challengeDao.insertChallenges(challenges)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
