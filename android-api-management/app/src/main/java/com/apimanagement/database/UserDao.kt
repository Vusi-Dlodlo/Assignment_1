package com.apimanagement.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.apimanagement.models.UserModel

@Dao
interface UserDao {

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsers(): LiveData<List<UserModel>>

    @Query("SELECT * FROM users WHERE status = :status ORDER BY createdAt DESC")
    fun getUsersByStatus(status: String): LiveData<List<UserModel>>

    @Query("SELECT * FROM users WHERE role = :role ORDER BY createdAt DESC")
    fun getUsersByRole(role: String): LiveData<List<UserModel>>

    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserById(id: Long): LiveData<UserModel>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getTotalUserCount(): Int

    @Query("SELECT COUNT(*) FROM users WHERE status = 'Active'")
    suspend fun getActiveUserCount(): Int

    @Query("SELECT COUNT(*) FROM users WHERE status = 'Pending'")
    suspend fun getPendingUserCount(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'Admin'")
    suspend fun getAdminUserCount(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'Developer'")
    suspend fun getDeveloperUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserModel): Long

    @Update
    suspend fun updateUser(user: UserModel)

    @Delete
    suspend fun deleteUser(user: UserModel)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUserById(id: Long)

    @Query("UPDATE users SET lastLoginAt = :timestamp WHERE id = :id")
    suspend fun updateLastLogin(id: Long, timestamp: Long)
}
