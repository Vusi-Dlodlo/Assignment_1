package com.ebookreader.data.remote

import com.ebookreader.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseService @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    companion object {
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_BOOKS = "books"
        private const val COLLECTION_CHALLENGES = "challenges"
        private const val COLLECTION_POSTS = "posts"
        private const val COLLECTION_COMMENTS = "comments"
        private const val COLLECTION_REVIEWS = "reviews"
        private const val COLLECTION_BOOK_CLUBS = "book_clubs"
        private const val STORAGE_BOOKS = "books"
        private const val STORAGE_COVERS = "covers"
        private const val STORAGE_PROFILE_PICS = "profile_pics"
    }

    // Authentication
    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Sign in failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Sign up failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
    }

    // User Profile
    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_USERS)
                .document(profile.id)
                .set(profile)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(userId: String): Result<UserProfile> {
        return try {
            val doc = firestore.collection(COLLECTION_USERS)
                .document(userId)
                .get()
                .await()
            val profile = doc.toObject(UserProfile::class.java)
            profile?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Profile not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Books
    suspend fun syncBook(book: Book): Result<Unit> {
        return try {
            val userId = getCurrentUser()?.uid ?: return Result.failure(Exception("Not authenticated"))
            firestore.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BOOKS)
                .document(book.id)
                .set(book)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserBooks(userId: String): Result<List<Book>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BOOKS)
                .get()
                .await()
            val books = snapshot.documents.mapNotNull { it.toObject(Book::class.java) }
            Result.success(books)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBook(bookId: String): Result<Unit> {
        return try {
            val userId = getCurrentUser()?.uid ?: return Result.failure(Exception("Not authenticated"))
            firestore.collection(COLLECTION_USERS)
                .document(userId)
                .collection(COLLECTION_BOOKS)
                .document(bookId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Storage
    suspend fun uploadBookFile(file: File, bookId: String): Result<String> {
        return try {
            val userId = getCurrentUser()?.uid ?: return Result.failure(Exception("Not authenticated"))
            val storageRef = storage.reference
                .child(STORAGE_BOOKS)
                .child(userId)
                .child(bookId)
                .child(file.name)

            val uploadTask = storageRef.putFile(android.net.Uri.fromFile(file)).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadCoverImage(file: File, bookId: String): Result<String> {
        return try {
            val userId = getCurrentUser()?.uid ?: return Result.failure(Exception("Not authenticated"))
            val storageRef = storage.reference
                .child(STORAGE_COVERS)
                .child(userId)
                .child("$bookId.jpg")

            val uploadTask = storageRef.putFile(android.net.Uri.fromFile(file)).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadProfilePicture(file: File): Result<String> {
        return try {
            val userId = getCurrentUser()?.uid ?: return Result.failure(Exception("Not authenticated"))
            val storageRef = storage.reference
                .child(STORAGE_PROFILE_PICS)
                .child("$userId.jpg")

            val uploadTask = storageRef.putFile(android.net.Uri.fromFile(file)).await()
            val downloadUrl = uploadTask.storage.downloadUrl.await()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Challenges
    suspend fun getPublicChallenges(): Result<List<Challenge>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_CHALLENGES)
                .whereEqualTo("isPublic", true)
                .orderBy("participants", Query.Direction.DESCENDING)
                .get()
                .await()
            val challenges = snapshot.documents.mapNotNull { it.toObject(Challenge::class.java) }
            Result.success(challenges)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createChallenge(challenge: Challenge): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_CHALLENGES)
                .document(challenge.id)
                .set(challenge)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Community Posts
    fun getCommunityPosts(): Flow<List<Post>> = callbackFlow {
        val subscription = firestore.collection(COLLECTION_POSTS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val posts = snapshot?.documents?.mapNotNull {
                    it.toObject(Post::class.java)
                } ?: emptyList()

                trySend(posts)
            }

        awaitClose { subscription.remove() }
    }

    suspend fun createPost(post: Post): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_POSTS)
                .document(post.id)
                .set(post)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun likePost(postId: String): Result<Unit> {
        return try {
            val userId = getCurrentUser()?.uid ?: return Result.failure(Exception("Not authenticated"))
            firestore.collection(COLLECTION_POSTS)
                .document(postId)
                .update("likes", com.google.firebase.firestore.FieldValue.increment(1))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Comments
    suspend fun getComments(postId: String): Result<List<Comment>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_COMMENTS)
                .whereEqualTo("postId", postId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val comments = snapshot.documents.mapNotNull { it.toObject(Comment::class.java) }
            Result.success(comments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addComment(comment: Comment): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_COMMENTS)
                .document(comment.id)
                .set(comment)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Reviews
    suspend fun getBookReviews(bookId: String): Result<List<BookReview>> {
        return try {
            val snapshot = firestore.collection(COLLECTION_REVIEWS)
                .whereEqualTo("bookId", bookId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            val reviews = snapshot.documents.mapNotNull { it.toObject(BookReview::class.java) }
            Result.success(reviews)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addReview(review: BookReview): Result<Unit> {
        return try {
            firestore.collection(COLLECTION_REVIEWS)
                .document(review.id)
                .set(review)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
