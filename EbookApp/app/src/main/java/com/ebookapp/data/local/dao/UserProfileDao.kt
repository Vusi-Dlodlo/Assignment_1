package com.ebookapp.data.local.dao

import androidx.room.*
import com.ebookapp.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    
    @Query("SELECT * FROM user_profile WHERE userId = :userId")
    fun getUserProfile(userId: String): Flow<UserProfile?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)
    
    @Update
    suspend fun updateProfile(profile: UserProfile)
    
    @Query("UPDATE user_profile SET totalBooksRead = :totalBooks, totalPagesRead = :totalPages, totalReadingTimeMinutes = :totalTime WHERE userId = :userId")
    suspend fun updateStats(userId: String, totalBooks: Int, totalPages: Int, totalTime: Long)
    
    @Query("UPDATE user_profile SET currentStreak = :streak WHERE userId = :userId")
    suspend fun updateStreak(userId: String, streak: Int)
    
    @Delete
    suspend fun deleteProfile(profile: UserProfile)
}
