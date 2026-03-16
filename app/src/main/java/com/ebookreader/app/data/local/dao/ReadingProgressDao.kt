package com.ebookreader.app.data.local.dao

import androidx.room.*
import com.ebookreader.app.data.model.ReadingProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingProgressDao {
    @Query("SELECT * FROM reading_progress WHERE bookId = :bookId")
    fun getProgressByBookId(bookId: String): Flow<ReadingProgress?>

    @Query("SELECT * FROM reading_progress ORDER BY lastReadDate DESC LIMIT :limit")
    fun getRecentlyRead(limit: Int = 10): Flow<List<ReadingProgress>>

    @Query("SELECT * FROM reading_progress WHERE progressPercentage > 0 AND progressPercentage < 100 ORDER BY lastReadDate DESC")
    fun getCurrentlyReading(): Flow<List<ReadingProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: ReadingProgress)

    @Update
    suspend fun updateProgress(progress: ReadingProgress)

    @Delete
    suspend fun deleteProgress(progress: ReadingProgress)

    @Query("DELETE FROM reading_progress WHERE bookId = :bookId")
    suspend fun deleteProgressByBookId(bookId: String)

    @Query("UPDATE reading_progress SET currentPage = :page, progressPercentage = :percentage, lastReadDate = :timestamp WHERE bookId = :bookId")
    suspend fun updateReadingPosition(bookId: String, page: Int, percentage: Float, timestamp: Long)
}
