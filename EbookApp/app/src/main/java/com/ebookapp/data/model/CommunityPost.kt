package com.ebookapp.data.model

data class CommunityPost(
    val id: String,
    val userId: String,
    val userName: String,
    val userPhotoUrl: String? = null,
    val bookId: String? = null,
    val bookTitle: String? = null,
    val content: String,
    val timestamp: Long,
    val likes: Int = 0,
    val comments: Int = 0,
    val type: PostType = PostType.DISCUSSION
)

enum class PostType {
    DISCUSSION,
    REVIEW,
    RECOMMENDATION,
    BOOK_CLUB
}
