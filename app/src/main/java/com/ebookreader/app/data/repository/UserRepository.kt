package com.ebookreader.app.data.repository

import com.ebookreader.app.data.local.dao.UserDao
import com.ebookreader.app.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    fun getUser(): Flow<User?> = userDao.getUser()

    fun getUserById(userId: String): Flow<User?> = userDao.getUserById(userId)

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
        syncUserToFirestore(user)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
        syncUserToFirestore(user)
    }

    suspend fun incrementBooksRead(userId: String) {
        userDao.incrementBooksRead(userId)
    }

    suspend fun addPagesRead(userId: String, pages: Int) {
        userDao.addPagesRead(userId, pages)
    }

    suspend fun updateStreak(userId: String, streak: Int) {
        userDao.updateStreak(userId, streak)
    }

    private suspend fun syncUserToFirestore(user: User) {
        try {
            firestore.collection("users")
                .document(user.id)
                .set(user)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncUserFromFirestore(userId: String) {
        try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            snapshot.toObject(User::class.java)?.let { user ->
                userDao.insertUser(user)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun isUserLoggedIn(): Boolean = auth.currentUser != null
}
