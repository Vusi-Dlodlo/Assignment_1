package com.ebookreader.data.repository

import com.ebookreader.data.local.ReadingProgressDao
import com.ebookreader.data.model.ReadingProgress
import com.ebookreader.data.model.ReadingSessionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadingProgressRepository @Inject constructor(
    private val progressDao: ReadingProgressDao
) {
    fun getReadingProgress(bookId: String): Flow<ReadingProgress?> =
        progressDao.getReadingProgress(bookId)

    suspend fun getReadingProgressSync(bookId: String): ReadingProgress? =
        progressDao.getReadingProgressSync(bookId)

    suspend fun insertReadingProgress(progress: ReadingProgress) {
        progressDao.insertReadingProgress(progress)
    }

    suspend fun updateReadingProgress(progress: ReadingProgress) {
        progressDao.updateReadingProgress(progress)
    }

    suspend fun deleteReadingProgress(progress: ReadingProgress) {
        progressDao.deleteReadingProgress(progress)
    }

    suspend fun deleteReadingProgressByBookId(bookId: String) {
        progressDao.deleteReadingProgressByBookId(bookId)
    }

    fun getReadingSessions(bookId: String): Flow<List<ReadingSessionEntity>> =
        progressDao.getReadingSessions(bookId)

    fun getReadingSessionsInRange(startDate: Long, endDate: Long): Flow<List<ReadingSessionEntity>> =
        progressDao.getReadingSessionsInRange(startDate, endDate)

    suspend fun getTotalReadingTime(bookId: String): Long =
        progressDao.getTotalReadingTime(bookId) ?: 0L

    suspend fun getTotalPagesRead(bookId: String): Int =
        progressDao.getTotalPagesRead(bookId) ?: 0

    suspend fun getTotalReadingTimeFromDate(startDate: Long): Long =
        progressDao.getTotalReadingTimeFromDate(startDate) ?: 0L

    suspend fun insertReadingSession(session: ReadingSessionEntity) {
        progressDao.insertReadingSession(session)
    }

    suspend fun deleteReadingSessionsByBookId(bookId: String) {
        progressDao.deleteReadingSessionsByBookId(bookId)
    }

    suspend fun saveReadingProgress(
        bookId: String,
        currentPage: Int,
        totalPages: Int,
        scrollPosition: Int = 0,
        epubCfi: String? = null
    ) {
        val progress = ReadingProgress(
            bookId = bookId,
            currentPage = currentPage,
            totalPages = totalPages,
            scrollPosition = scrollPosition,
            lastReadDate = System.currentTimeMillis(),
            progressPercentage = if (totalPages > 0) (currentPage.toFloat() / totalPages) * 100 else 0f,
            epubCfi = epubCfi
        )
        insertReadingProgress(progress)
    }
}
