package com.ebookreader.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey
    val id: String,
    val userId: String,
    val userName: String,
    val userPhotoUrl: String? = null,
    val content: String,
    val bookId: String? = null,
    val bookTitle: String? = null,
    val imageUrls: List<String> = emptyList(),
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isLiked: Boolean = false,
    val type: PostType = PostType.TEXT
)

enum class PostType {
    TEXT,
    REVIEW,
    QUOTE,
    READING_UPDATE,
    CHALLENGE_COMPLETE,
    RECOMMENDATION
}

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey
    val id: String,
    val postId: String,
    val userId: String,
    val userName: String,
    val userPhotoUrl: String? = null,
    val content: String,
    val likes: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isLiked: Boolean = false
)

@Entity(tableName = "book_reviews")
data class BookReview(
    @PrimaryKey
    val id: String,
    val bookId: String,
    val userId: String,
    val userName: String,
    val userPhotoUrl: String? = null,
    val rating: Float,
    val title: String,
    val content: String,
    val likes: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isLiked: Boolean = false,
    val isSpoiler: Boolean = false
)

data class BookClub(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String? = null,
    val members: Int = 0,
    val currentBook: String? = null,
    val createdBy: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isPrivate: Boolean = false,
    val isMember: Boolean = false
)
