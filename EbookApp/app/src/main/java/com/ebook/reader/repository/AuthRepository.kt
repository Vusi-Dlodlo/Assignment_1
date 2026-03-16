package com.ebook.reader.repository

import com.ebook.reader.data.local.UserDao
import com.ebook.reader.models.User
import com.ebook.reader.models.UserStats
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userDao: UserDao
) {
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { firebaseUser ->
                syncUserData(firebaseUser)
                Result.success(firebaseUser)
            } ?: Result.failure(Exception("Sign in failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, password: String, displayName: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { firebaseUser ->
                val user = User(
                    id = firebaseUser.uid,
                    email = email,
                    displayName = displayName
                )
                userDao.insertUser(user)
                
                val stats = UserStats(userId = firebaseUser.uid)
                userDao.insertUserStats(stats)
                
                // Sync to Firebase
                firestore.collection("users").document(firebaseUser.uid).set(user).await()
                firestore.collection("user_stats").document(firebaseUser.uid).set(stats).await()
                
                Result.success(firebaseUser)
            } ?: Result.failure(Exception("Sign up failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        auth.signOut()
    }

    private suspend fun syncUserData(firebaseUser: FirebaseUser) {
        try {
            val userDoc = firestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()

            val user = userDoc.toObject(User::class.java)
            user?.let { userDao.insertUser(it) }

            val statsDoc = firestore.collection("user_stats")
                .document(firebaseUser.uid)
                .get()
                .await()

            val stats = statsDoc.toObject(UserStats::class.java)
            stats?.let { userDao.insertUserStats(it) }
        } catch (e: Exception) {
            // Handle error
        }
    }

    fun getUserById(userId: String): Flow<User?> = userDao.getUserById(userId)

    fun getUserStats(userId: String): Flow<UserStats?> = userDao.getUserStats(userId)

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
        firestore.collection("users").document(user.id).set(user).await()
    }

    suspend fun updateUserStats(stats: UserStats) {
        userDao.updateUserStats(stats)
        firestore.collection("user_stats").document(stats.userId).set(stats).await()
    }
}
