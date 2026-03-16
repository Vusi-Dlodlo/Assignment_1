package com.ebookapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookId: String,
    val page: Int,
    val chapter: Int,
    val note: String = "",
    val createdDate: Long = System.currentTimeMillis()
)
