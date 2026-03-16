package com.ebookapp.data.local.dao

import androidx.room.*
import com.ebookapp.data.model.ReadingSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingSessionDao {
    
    @Query("SELECT * FROM reading_sessions WHERE bookId = :bookId ORDER BY date DESC")
    fun getSessionsForBook(bookId: String): Flow<List<ReadingSession>>
    
    @Query("SELECT * FROM reading_sessions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getSessionsInDateRange(startDate: Long, endDate: Long): Flow<List<ReadingSession>>
    
    @Query("SELECT SUM(pagesRead) FROM reading_sessions")
    fun getTotalPagesRead(): Flow<Int?>
    
    @Query("SELECT SUM(pagesRead) FROM reading_sessions WHERE date >= :startDate")
    fun getPagesReadSince(startDate: Long): Flow<Int?>
    
    @Query("SELECT SUM(endTime - startTime) FROM reading_sessions")
    fun getTotalReadingTimeMillis(): Flow<Long?>
    
    @Query("SELECT SUM(endTime - startTime) FROM reading_sessions WHERE date >= :startDate")
    fun getReadingTimeSince(startDate: Long): Flow<Long?>
    
    @Insert
    suspend fun insertSession(session: ReadingSession)
    
    @Delete
    suspend fun deleteSession(session: ReadingSession)
    
    @Query("DELETE FROM reading_sessions WHERE bookId = :bookId")
    suspend fun deleteSessionsForBook(bookId: String)
}
