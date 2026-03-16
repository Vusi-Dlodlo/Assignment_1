package com.ebook.reader.models

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "books")
data class Book(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val description: String? = null,
    val coverUrl: String? = null,
    val localPath: String? = null,
    val driveFileId: String? = null,
    val format: BookFormat,
    val fileSize: Long = 0,
    val totalPages: Int = 0,
    val language: String? = null,
    val publisher: String? = null,
    val publishedDate: String? = null,
    val isbn: String? = null,
    val categories: List<String> = emptyList(),
    val rating: Float = 0f,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val addedDate: Long = System.currentTimeMillis(),
    val lastOpenedDate: Long? = null
) : Parcelable

enum class BookFormat {
    EPUB,
    PDF,
    MOBI,
    TXT,
    FB2,
    AZW3,
    UNKNOWN
}
