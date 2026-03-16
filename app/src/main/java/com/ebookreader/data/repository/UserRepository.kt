package com.ebookreader.data.repository

import com.ebookreader.data.local.UserDao
import com.ebookreader.data.model.UserProfile
import com.ebookreader.data.model.UserSettings
import com.ebookreader.data.remote.FirebaseService
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val firebaseService: FirebaseService
) {
    fun getCurrentUser(): FirebaseUser? = firebaseService.getCurrentUser()

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return firebaseService.signInWithEmail(email, password)
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser> {
        val result = firebaseService.signUpWithEmail(email, password)
        result.getOrNull()?.let { user ->
            // Create default profile
            val profile = UserProfile(
                id = user.uid,
                email = user.email ?: "",
                displayName = user.displayName ?: "User"
            )
            insertUserProfile(profile)
            firebaseService.saveUserProfile(profile)

            // Create default settings
            val settings = UserSettings(userId = user.uid)
            insertUserSettings(settings)
        }
        return result
    }

    fun signOut() {
        firebaseService.signOut()
    }

    fun getUserProfile(userId: String): Flow<UserProfile?> = userDao.getUserProfile(userId)

    suspend fun getUserProfileSync(userId: String): UserProfile? =
        userDao.getUserProfileSync(userId)

    suspend fun insertUserProfile(profile: UserProfile) {
        userDao.insertUserProfile(profile)
    }

    suspend fun updateUserProfile(profile: UserProfile) {
        userDao.updateUserProfile(profile)
        firebaseService.saveUserProfile(profile)
    }

    suspend fun deleteUserProfile(profile: UserProfile) {
        userDao.deleteUserProfile(profile)
    }

    suspend fun updateTotalBooksRead(userId: String, count: Int) {
        userDao.updateTotalBooksRead(userId, count)
    }

    suspend fun updateTotalPagesRead(userId: String, count: Int) {
        userDao.updateTotalPagesRead(userId, count)
    }

    suspend fun updateCurrentStreak(userId: String, streak: Int) {
        userDao.updateCurrentStreak(userId, streak)
    }

    suspend fun updatePoints(userId: String, points: Int) {
        userDao.updatePoints(userId, points)
    }

    suspend fun updateLevel(userId: String, level: Int) {
        userDao.updateLevel(userId, level)
    }

    fun getUserSettings(userId: String): Flow<UserSettings?> = userDao.getUserSettings(userId)

    suspend fun getUserSettingsSync(userId: String): UserSettings? =
        userDao.getUserSettingsSync(userId)

    suspend fun insertUserSettings(settings: UserSettings) {
        userDao.insertUserSettings(settings)
    }

    suspend fun updateUserSettings(settings: UserSettings) {
        userDao.updateUserSettings(settings)
    }

    suspend fun deleteUserSettings(settings: UserSettings) {
        userDao.deleteUserSettings(settings)
    }

    suspend fun uploadProfilePicture(file: File): Result<String> {
        return firebaseService.uploadProfilePicture(file)
    }

    suspend fun syncUserProfile(userId: String): Result<Unit> {
        return try {
            val result = firebaseService.getUserProfile(userId)
            result.getOrNull()?.let { profile ->
                insertUserProfile(profile)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
