package com.ebook.reader.data.local

import androidx.room.*
import com.ebook.reader.models.User
import com.ebook.reader.models.UserStats
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<User?>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserByIdSync(userId: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    // User Stats
    @Query("SELECT * FROM user_stats WHERE userId = :userId")
    fun getUserStats(userId: String): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE userId = :userId")
    suspend fun getUserStatsSync(userId: String): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)

    @Update
    suspend fun updateUserStats(stats: UserStats)

    @Query("UPDATE user_stats SET totalBooksRead = totalBooksRead + 1, totalPagesRead = totalPagesRead + :pages WHERE userId = :userId")
    suspend fun incrementBooksRead(userId: String, pages: Int)

    @Query("UPDATE user_stats SET totalReadingTime = totalReadingTime + :time WHERE userId = :userId")
    suspend fun incrementReadingTime(userId: String, time: Long)
}
