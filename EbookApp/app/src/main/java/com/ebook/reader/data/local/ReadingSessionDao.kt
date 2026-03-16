package com.ebook.reader.data.local

import androidx.room.*
import com.ebook.reader.models.ReadingSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingSessionDao {
    @Query("SELECT * FROM reading_sessions WHERE bookId = :bookId ORDER BY startTime DESC")
    fun getSessionsByBook(bookId: String): Flow<List<ReadingSession>>

    @Query("SELECT * FROM reading_sessions WHERE userId = :userId ORDER BY startTime DESC LIMIT :limit")
    fun getRecentSessions(userId: String, limit: Int = 10): Flow<List<ReadingSession>>

    @Query("SELECT * FROM reading_sessions WHERE date >= :startDate AND date <= :endDate ORDER BY startTime DESC")
    fun getSessionsInDateRange(startDate: Long, endDate: Long): Flow<List<ReadingSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ReadingSession)

    @Update
    suspend fun updateSession(session: ReadingSession)

    @Query("SELECT SUM(duration) FROM reading_sessions WHERE date >= :startDate AND date <= :endDate")
    fun getTotalReadingTimeInRange(startDate: Long, endDate: Long): Flow<Long?>

    @Query("SELECT SUM(pagesRead) FROM reading_sessions WHERE date >= :startDate AND date <= :endDate")
    fun getTotalPagesReadInRange(startDate: Long, endDate: Long): Flow<Int?>
}
