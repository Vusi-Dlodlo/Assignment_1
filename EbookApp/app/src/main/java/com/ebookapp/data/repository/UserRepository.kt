package com.ebookapp.data.repository

import com.ebookapp.data.local.dao.UserProfileDao
import com.ebookapp.data.model.UserProfile
import com.ebookapp.data.remote.FirebaseService
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val firebaseService: FirebaseService
) {
    
    fun getCurrentUser(): FirebaseUser? = firebaseService.getCurrentUser()
    
    fun isUserSignedIn(): Boolean = firebaseService.isUserSignedIn()
    
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> = 
        firebaseService.signInWithEmail(email, password)
    
    suspend fun signUpWithEmail(email: String, password: String, displayName: String): Result<FirebaseUser> = 
        firebaseService.signUpWithEmail(email, password, displayName)
    
    fun signOut() = firebaseService.signOut()
    
    fun getUserProfile(userId: String): Flow<UserProfile?> = 
        userProfileDao.getUserProfile(userId)
    
    suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.insertProfile(profile)
        firebaseService.saveUserProfile(profile)
    }
    
    suspend fun updateUserStats(userId: String, totalBooks: Int, totalPages: Int, totalTime: Long) {
        userProfileDao.updateStats(userId, totalBooks, totalPages, totalTime)
    }
    
    suspend fun updateStreak(userId: String, streak: Int) {
        userProfileDao.updateStreak(userId, streak)
    }
    
    suspend fun syncUserProfile(userId: String) {
        val result = firebaseService.getUserProfile(userId)
        result.getOrNull()?.let { profile ->
            userProfileDao.insertProfile(profile)
        }
    }
}
