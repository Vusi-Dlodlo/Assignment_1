package com.ebookreader.data.local

import androidx.room.*
import com.ebookreader.data.model.UserProfile
import com.ebookreader.data.model.UserSettings
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = :userId")
    fun getUserProfile(userId: String): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = :userId")
    suspend fun getUserProfileSync(userId: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Update
    suspend fun updateUserProfile(profile: UserProfile)

    @Delete
    suspend fun deleteUserProfile(profile: UserProfile)

    @Query("UPDATE user_profile SET totalBooksRead = :count WHERE id = :userId")
    suspend fun updateTotalBooksRead(userId: String, count: Int)

    @Query("UPDATE user_profile SET totalPagesRead = :count WHERE id = :userId")
    suspend fun updateTotalPagesRead(userId: String, count: Int)

    @Query("UPDATE user_profile SET currentStreak = :streak WHERE id = :userId")
    suspend fun updateCurrentStreak(userId: String, streak: Int)

    @Query("UPDATE user_profile SET points = :points WHERE id = :userId")
    suspend fun updatePoints(userId: String, points: Int)

    @Query("UPDATE user_profile SET level = :level WHERE id = :userId")
    suspend fun updateLevel(userId: String, level: Int)

    // User Settings
    @Query("SELECT * FROM user_settings WHERE userId = :userId")
    fun getUserSettings(userId: String): Flow<UserSettings?>

    @Query("SELECT * FROM user_settings WHERE userId = :userId")
    suspend fun getUserSettingsSync(userId: String): UserSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserSettings(settings: UserSettings)

    @Update
    suspend fun updateUserSettings(settings: UserSettings)

    @Delete
    suspend fun deleteUserSettings(settings: UserSettings)
}
