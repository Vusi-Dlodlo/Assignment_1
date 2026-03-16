package com.ebookreader.data.repository

import com.ebookreader.data.local.CommunityDao
import com.ebookreader.data.model.BookReview
import com.ebookreader.data.model.Comment
import com.ebookreader.data.model.Post
import com.ebookreader.data.remote.FirebaseService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunityRepository @Inject constructor(
    private val communityDao: CommunityDao,
    private val firebaseService: FirebaseService
) {
    // Posts
    fun getAllPosts(): Flow<List<Post>> = communityDao.getAllPosts()

    fun getCommunityPosts(): Flow<List<Post>> = firebaseService.getCommunityPosts()

    fun getPostById(postId: String): Flow<Post?> = communityDao.getPostById(postId)

    fun getPostsByUser(userId: String): Flow<List<Post>> = communityDao.getPostsByUser(userId)

    fun getPostsByBook(bookId: String): Flow<List<Post>> = communityDao.getPostsByBook(bookId)

    suspend fun insertPost(post: Post) {
        communityDao.insertPost(post)
    }

    suspend fun insertPosts(posts: List<Post>) {
        communityDao.insertPosts(posts)
    }

    suspend fun updatePost(post: Post) {
        communityDao.updatePost(post)
    }

    suspend fun deletePost(post: Post) {
        communityDao.deletePost(post)
    }

    suspend fun updatePostLikes(postId: String, likes: Int, isLiked: Boolean) {
        communityDao.updatePostLikes(postId, likes, isLiked)
    }

    suspend fun createPost(post: Post): Result<Unit> {
        val result = firebaseService.createPost(post)
        if (result.isSuccess) {
            insertPost(post)
        }
        return result
    }

    suspend fun likePost(postId: String): Result<Unit> {
        return firebaseService.likePost(postId)
    }

    // Comments
    fun getCommentsByPost(postId: String): Flow<List<Comment>> =
        communityDao.getCommentsByPost(postId)

    fun getCommentById(commentId: String): Flow<Comment?> =
        communityDao.getCommentById(commentId)

    suspend fun insertComment(comment: Comment) {
        communityDao.insertComment(comment)
    }

    suspend fun insertComments(comments: List<Comment>) {
        communityDao.insertComments(comments)
    }

    suspend fun updateComment(comment: Comment) {
        communityDao.updateComment(comment)
    }

    suspend fun deleteComment(comment: Comment) {
        communityDao.deleteComment(comment)
    }

    suspend fun addComment(comment: Comment): Result<Unit> {
        val result = firebaseService.addComment(comment)
        if (result.isSuccess) {
            insertComment(comment)
        }
        return result
    }

    suspend fun fetchComments(postId: String): Result<Unit> {
        return try {
            val result = firebaseService.getComments(postId)
            result.getOrNull()?.let { comments ->
                insertComments(comments)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Reviews
    fun getReviewsByBook(bookId: String): Flow<List<BookReview>> =
        communityDao.getReviewsByBook(bookId)

    fun getReviewsByUser(userId: String): Flow<List<BookReview>> =
        communityDao.getReviewsByUser(userId)

    fun getReviewById(reviewId: String): Flow<BookReview?> =
        communityDao.getReviewById(reviewId)

    suspend fun getAverageRating(bookId: String): Float =
        communityDao.getAverageRating(bookId) ?: 0f

    suspend fun insertReview(review: BookReview) {
        communityDao.insertReview(review)
    }

    suspend fun insertReviews(reviews: List<BookReview>) {
        communityDao.insertReviews(reviews)
    }

    suspend fun updateReview(review: BookReview) {
        communityDao.updateReview(review)
    }

    suspend fun deleteReview(review: BookReview) {
        communityDao.deleteReview(review)
    }

    suspend fun addReview(review: BookReview): Result<Unit> {
        val result = firebaseService.addReview(review)
        if (result.isSuccess) {
            insertReview(review)
        }
        return result
    }

    suspend fun fetchBookReviews(bookId: String): Result<Unit> {
        return try {
            val result = firebaseService.getBookReviews(bookId)
            result.getOrNull()?.let { reviews ->
                insertReviews(reviews)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
