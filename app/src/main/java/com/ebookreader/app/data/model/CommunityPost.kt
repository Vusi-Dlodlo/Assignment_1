package com.ebookreader.app.data.model

data class CommunityPost(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    val bookId: String? = null,
    val bookTitle: String? = null,
    val content: String = "",
    val imageUrls: List<String> = emptyList(),
    val likes: Int = 0,
    val comments: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val type: PostType = PostType.DISCUSSION
)

enum class PostType {
    DISCUSSION,
    REVIEW,
    RECOMMENDATION,
    QUOTE,
    ACHIEVEMENT
}

data class Comment(
    val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    val content: String = "",
    val likes: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class BookReview(
    val id: String = "",
    val bookId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    val rating: Float = 0f,
    val title: String = "",
    val content: String = "",
    val likes: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
