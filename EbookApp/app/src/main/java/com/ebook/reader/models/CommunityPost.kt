package com.ebook.reader.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "community_posts")
data class CommunityPost(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val userPhotoUrl: String? = null,
    val type: PostType,
    val content: String,
    val bookId: String? = null,
    val bookTitle: String? = null,
    val rating: Float? = null,
    val imageUrls: List<String> = emptyList(),
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
    val isLiked: Boolean = false,
    val createdDate: Long = System.currentTimeMillis(),
    val tags: List<String> = emptyList()
)

enum class PostType {
    REVIEW,
    RECOMMENDATION,
    QUOTE,
    DISCUSSION,
    CHALLENGE_COMPLETION,
    MILESTONE,
    GENERAL
}

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey val id: String,
    val postId: String,
    val userId: String,
    val userName: String,
    val userPhotoUrl: String? = null,
    val content: String,
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val createdDate: Long = System.currentTimeMillis(),
    val replies: List<Comment> = emptyList()
)
