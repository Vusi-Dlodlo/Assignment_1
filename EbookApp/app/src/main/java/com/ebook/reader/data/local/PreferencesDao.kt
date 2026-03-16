package com.ebook.reader.data.local

import androidx.room.*
import com.ebook.reader.models.ReadingPreferences
import kotlinx.coroutines.flow.Flow

@Dao
interface PreferencesDao {
    @Query("SELECT * FROM reading_preferences WHERE userId = :userId")
    fun getPreferences(userId: String): Flow<ReadingPreferences?>

    @Query("SELECT * FROM reading_preferences WHERE userId = :userId")
    suspend fun getPreferencesSync(userId: String): ReadingPreferences?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreferences(preferences: ReadingPreferences)

    @Update
    suspend fun updatePreferences(preferences: ReadingPreferences)

    @Query("UPDATE reading_preferences SET fontSize = :fontSize WHERE userId = :userId")
    suspend fun updateFontSize(userId: String, fontSize: Float)

    @Query("UPDATE reading_preferences SET brightness = :brightness WHERE userId = :userId")
    suspend fun updateBrightness(userId: String, brightness: Float)
}
