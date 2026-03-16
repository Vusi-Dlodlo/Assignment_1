package com.ebook.reader.data.local

import androidx.room.*
import com.ebook.reader.models.ReadingProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingProgressDao {
    @Query("SELECT * FROM reading_progress WHERE bookId = :bookId")
    fun getProgressByBookId(bookId: String): Flow<ReadingProgress?>

    @Query("SELECT * FROM reading_progress WHERE bookId = :bookId")
    suspend fun getProgressByBookIdSync(bookId: String): ReadingProgress?

    @Query("SELECT * FROM reading_progress WHERE isFinished = 0 ORDER BY lastReadDate DESC")
    fun getInProgressBooks(): Flow<List<ReadingProgress>>

    @Query("SELECT * FROM reading_progress WHERE isFinished = 1 ORDER BY finishedDate DESC")
    fun getFinishedBooks(): Flow<List<ReadingProgress>>

    @Query("SELECT * FROM reading_progress ORDER BY lastReadDate DESC LIMIT :limit")
    fun getRecentlyRead(limit: Int = 10): Flow<List<ReadingProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: ReadingProgress)

    @Update
    suspend fun updateProgress(progress: ReadingProgress)

    @Delete
    suspend fun deleteProgress(progress: ReadingProgress)

    @Query("DELETE FROM reading_progress WHERE bookId = :bookId")
    suspend fun deleteProgressByBookId(bookId: String)

    @Query("UPDATE reading_progress SET currentPage = :page, progress = :progress, lastReadDate = :timestamp WHERE bookId = :bookId")
    suspend fun updateReadingPosition(bookId: String, page: Int, progress: Float, timestamp: Long)

    @Query("SELECT SUM(totalReadingTime) FROM reading_progress")
    fun getTotalReadingTime(): Flow<Long?>

    @Query("SELECT COUNT(*) FROM reading_progress WHERE isFinished = 1")
    fun getFinishedBooksCount(): Flow<Int>
}
