package com.ebookreader.data.local

import androidx.room.*
import com.ebookreader.data.model.BookReview
import com.ebookreader.data.model.Comment
import com.ebookreader.data.model.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityDao {
    // Posts
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun getAllPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE id = :postId")
    fun getPostById(postId: String): Flow<Post?>

    @Query("SELECT * FROM posts WHERE userId = :userId ORDER BY createdAt DESC")
    fun getPostsByUser(userId: String): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun getPostsByBook(bookId: String): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<Post>)

    @Update
    suspend fun updatePost(post: Post)

    @Delete
    suspend fun deletePost(post: Post)

    @Query("UPDATE posts SET likes = :likes, isLiked = :isLiked WHERE id = :postId")
    suspend fun updatePostLikes(postId: String, likes: Int, isLiked: Boolean)

    // Comments
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAt DESC")
    fun getCommentsByPost(postId: String): Flow<List<Comment>>

    @Query("SELECT * FROM comments WHERE id = :commentId")
    fun getCommentById(commentId: String): Flow<Comment?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<Comment>)

    @Update
    suspend fun updateComment(comment: Comment)

    @Delete
    suspend fun deleteComment(comment: Comment)

    // Book Reviews
    @Query("SELECT * FROM book_reviews WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun getReviewsByBook(bookId: String): Flow<List<BookReview>>

    @Query("SELECT * FROM book_reviews WHERE userId = :userId ORDER BY createdAt DESC")
    fun getReviewsByUser(userId: String): Flow<List<BookReview>>

    @Query("SELECT * FROM book_reviews WHERE id = :reviewId")
    fun getReviewById(reviewId: String): Flow<BookReview?>

    @Query("SELECT AVG(rating) FROM book_reviews WHERE bookId = :bookId")
    suspend fun getAverageRating(bookId: String): Float?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: BookReview)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<BookReview>)

    @Update
    suspend fun updateReview(review: BookReview)

    @Delete
    suspend fun deleteReview(review: BookReview)
}
