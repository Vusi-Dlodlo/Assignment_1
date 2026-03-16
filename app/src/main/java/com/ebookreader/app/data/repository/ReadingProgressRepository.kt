package com.ebookreader.app.data.repository

import com.ebookreader.app.data.local.dao.ReadingProgressDao
import com.ebookreader.app.data.model.ReadingProgress
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadingProgressRepository @Inject constructor(
    private val progressDao: ReadingProgressDao,
    private val firestore: FirebaseFirestore
) {
    fun getProgressByBookId(bookId: String): Flow<ReadingProgress?> =
        progressDao.getProgressByBookId(bookId)

    fun getRecentlyRead(limit: Int = 10): Flow<List<ReadingProgress>> =
        progressDao.getRecentlyRead(limit)

    fun getCurrentlyReading(): Flow<List<ReadingProgress>> =
        progressDao.getCurrentlyReading()

    suspend fun insertProgress(progress: ReadingProgress) {
        progressDao.insertProgress(progress)
        syncProgressToFirestore(progress)
    }

    suspend fun updateProgress(progress: ReadingProgress) {
        progressDao.updateProgress(progress)
        syncProgressToFirestore(progress)
    }

    suspend fun updateReadingPosition(bookId: String, page: Int, percentage: Float) {
        progressDao.updateReadingPosition(bookId, page, percentage, System.currentTimeMillis())
    }

    suspend fun deleteProgress(progress: ReadingProgress) {
        progressDao.deleteProgress(progress)
    }

    private suspend fun syncProgressToFirestore(progress: ReadingProgress) {
        try {
            firestore.collection("reading_progress")
                .document(progress.bookId)
                .set(progress)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncProgressFromFirestore(userId: String) {
        try {
            val snapshot = firestore.collection("reading_progress")
                .whereEqualTo("userId", userId)
                .get()
                .await()

            snapshot.documents.forEach { doc ->
                doc.toObject(ReadingProgress::class.java)?.let { progress ->
                    progressDao.insertProgress(progress)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
