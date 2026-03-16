package com.ebook.reader.repository

import com.ebook.reader.data.local.ReadingProgressDao
import com.ebook.reader.models.ReadingProgress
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

    suspend fun getProgressByBookIdSync(bookId: String): ReadingProgress? = 
        progressDao.getProgressByBookIdSync(bookId)

    fun getInProgressBooks(): Flow<List<ReadingProgress>> = progressDao.getInProgressBooks()

    fun getFinishedBooks(): Flow<List<ReadingProgress>> = progressDao.getFinishedBooks()

    fun getRecentlyRead(limit: Int = 10): Flow<List<ReadingProgress>> = 
        progressDao.getRecentlyRead(limit)

    suspend fun insertProgress(progress: ReadingProgress) {
        progressDao.insertProgress(progress)
        syncProgressToFirebase(progress)
    }

    suspend fun updateProgress(progress: ReadingProgress) {
        progressDao.updateProgress(progress)
        syncProgressToFirebase(progress)
    }

    suspend fun updateReadingPosition(bookId: String, page: Int, progress: Float, timestamp: Long) {
        progressDao.updateReadingPosition(bookId, page, progress, timestamp)
        
        // Sync to Firebase
        val progressData = mapOf(
            "currentPage" to page,
            "progress" to progress,
            "lastReadDate" to timestamp
        )
        firestore.collection("reading_progress")
            .document(bookId)
            .update(progressData)
            .await()
    }

    private suspend fun syncProgressToFirebase(progress: ReadingProgress) {
        try {
            firestore.collection("reading_progress")
                .document(progress.bookId)
                .set(progress)
                .await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun syncProgressFromFirebase(userId: String) {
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
            // Handle error
        }
    }
}
