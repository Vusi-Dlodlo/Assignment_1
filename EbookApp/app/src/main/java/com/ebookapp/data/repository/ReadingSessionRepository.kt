package com.ebookapp.data.repository

import com.ebookapp.data.local.dao.ReadingSessionDao
import com.ebookapp.data.model.ReadingSession
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadingSessionRepository @Inject constructor(
    private val sessionDao: ReadingSessionDao
) {
    
    fun getSessionsForBook(bookId: String): Flow<List<ReadingSession>> = 
        sessionDao.getSessionsForBook(bookId)
    
    fun getSessionsInDateRange(startDate: Long, endDate: Long): Flow<List<ReadingSession>> = 
        sessionDao.getSessionsInDateRange(startDate, endDate)
    
    fun getTotalPagesRead(): Flow<Int?> = sessionDao.getTotalPagesRead()
    
    fun getPagesReadSince(startDate: Long): Flow<Int?> = 
        sessionDao.getPagesReadSince(startDate)
    
    fun getTotalReadingTimeMillis(): Flow<Long?> = 
        sessionDao.getTotalReadingTimeMillis()
    
    fun getReadingTimeSince(startDate: Long): Flow<Long?> = 
        sessionDao.getReadingTimeSince(startDate)
    
    suspend fun recordSession(session: ReadingSession) = 
        sessionDao.insertSession(session)
}
