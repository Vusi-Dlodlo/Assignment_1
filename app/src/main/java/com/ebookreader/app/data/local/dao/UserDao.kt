package com.ebookreader.app.data.local.dao

import androidx.room.*
import com.ebookreader.app.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user LIMIT 1")
    fun getUser(): Flow<User?>

    @Query("SELECT * FROM user WHERE id = :userId")
    fun getUserById(userId: String): Flow<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("UPDATE user SET totalBooksRead = totalBooksRead + 1 WHERE id = :userId")
    suspend fun incrementBooksRead(userId: String)

    @Query("UPDATE user SET totalPagesRead = totalPagesRead + :pages WHERE id = :userId")
    suspend fun addPagesRead(userId: String, pages: Int)

    @Query("UPDATE user SET currentStreak = :streak WHERE id = :userId")
    suspend fun updateStreak(userId: String, streak: Int)
}
