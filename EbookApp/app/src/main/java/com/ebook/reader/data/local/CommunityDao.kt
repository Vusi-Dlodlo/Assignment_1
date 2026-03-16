package com.ebook.reader.data.local

import androidx.room.*
import com.ebook.reader.models.Comment
import com.ebook.reader.models.CommunityPost
import com.ebook.reader.models.PostType
import kotlinx.coroutines.flow.Flow

@Dao
interface CommunityDao {
    @Query("SELECT * FROM community_posts ORDER BY createdDate DESC")
    fun getAllPosts(): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts WHERE id = :postId")
    fun getPostById(postId: String): Flow<CommunityPost?>

    @Query("SELECT * FROM community_posts WHERE userId = :userId ORDER BY createdDate DESC")
    fun getPostsByUser(userId: String): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts WHERE type = :type ORDER BY createdDate DESC")
    fun getPostsByType(type: PostType): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts WHERE bookId = :bookId ORDER BY createdDate DESC")
    fun getPostsByBook(bookId: String): Flow<List<CommunityPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPost)

    @Update
    suspend fun updatePost(post: CommunityPost)

    @Delete
    suspend fun deletePost(post: CommunityPost)

    @Query("UPDATE community_posts SET likes = likes + 1, isLiked = 1 WHERE id = :postId")
    suspend fun likePost(postId: String)

    @Query("UPDATE community_posts SET likes = likes - 1, isLiked = 0 WHERE id = :postId")
    suspend fun unlikePost(postId: String)

    // Comments
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdDate ASC")
    fun getCommentsByPost(postId: String): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Update
    suspend fun updateComment(comment: Comment)

    @Delete
    suspend fun deleteComment(comment: Comment)
}
