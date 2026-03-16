package com.ebookreader.data.local

import androidx.room.*
import com.ebookreader.data.model.ReadingProgress
import com.ebookreader.data.model.ReadingSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingProgressDao {
    @Query("SELECT * FROM reading_progress WHERE bookId = :bookId ORDER BY lastReadDate DESC LIMIT 1")
    fun getReadingProgress(bookId: String): Flow<ReadingProgress?>

    @Query("SELECT * FROM reading_progress WHERE bookId = :bookId ORDER BY lastReadDate DESC LIMIT 1")
    suspend fun getReadingProgressSync(bookId: String): ReadingProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingProgress(progress: ReadingProgress)

    @Update
    suspend fun updateReadingProgress(progress: ReadingProgress)

    @Delete
    suspend fun deleteReadingProgress(progress: ReadingProgress)

    @Query("DELETE FROM reading_progress WHERE bookId = :bookId")
    suspend fun deleteReadingProgressByBookId(bookId: String)

    // Reading Sessions
    @Query("SELECT * FROM reading_sessions WHERE bookId = :bookId ORDER BY date DESC")
    fun getReadingSessions(bookId: String): Flow<List<ReadingSessionEntity>>

    @Query("SELECT * FROM reading_sessions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getReadingSessionsInRange(startDate: Long, endDate: Long): Flow<List<ReadingSessionEntity>>

    @Query("SELECT SUM(endTime - startTime) FROM reading_sessions WHERE bookId = :bookId")
    suspend fun getTotalReadingTime(bookId: String): Long?

    @Query("SELECT SUM(pagesRead) FROM reading_sessions WHERE bookId = :bookId")
    suspend fun getTotalPagesRead(bookId: String): Int?

    @Query("SELECT SUM(endTime - startTime) FROM reading_sessions WHERE date >= :startDate")
    suspend fun getTotalReadingTimeFromDate(startDate: Long): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingSession(session: ReadingSessionEntity)

    @Query("DELETE FROM reading_sessions WHERE bookId = :bookId")
    suspend fun deleteReadingSessionsByBookId(bookId: String)
}
