package com.apimanagement.repositories

import androidx.lifecycle.LiveData
import com.apimanagement.database.UserDao
import com.apimanagement.models.UserModel
import com.apimanagement.models.UserStatistics

class UserRepository(private val userDao: UserDao) {

    val allUsers: LiveData<List<UserModel>> = userDao.getAllUsers()

    fun getUsersByStatus(status: String): LiveData<List<UserModel>> {
        return userDao.getUsersByStatus(status)
    }

    fun getUsersByRole(role: String): LiveData<List<UserModel>> {
        return userDao.getUsersByRole(role)
    }

    fun getUserById(id: Long): LiveData<UserModel> {
        return userDao.getUserById(id)
    }

    suspend fun getUserStatistics(): UserStatistics {
        val total = userDao.getTotalUserCount()
        val active = userDao.getActiveUserCount()
        val pending = userDao.getPendingUserCount()
        val admins = userDao.getAdminUserCount()
        val developers = userDao.getDeveloperUserCount()

        return UserStatistics(
            totalUsers = total,
            activeUsers = active,
            pendingUsers = pending,
            adminCount = admins,
            developerCount = developers
        )
    }

    suspend fun insertUser(user: UserModel): Long {
        return userDao.insertUser(user)
    }

    suspend fun updateUser(user: UserModel) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(user: UserModel) {
        userDao.deleteUser(user)
    }

    suspend fun deleteUserById(id: Long) {
        userDao.deleteUserById(id)
    }

    suspend fun updateLastLogin(id: Long, timestamp: Long) {
        userDao.updateLastLogin(id, timestamp)
    }
}
