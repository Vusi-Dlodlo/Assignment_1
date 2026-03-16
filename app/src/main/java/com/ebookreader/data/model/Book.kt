package com.ebookreader.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "books")
data class Book(
    @PrimaryKey
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String? = null,
    val localPath: String? = null,
    val driveFileId: String? = null,
    val format: BookFormat,
    val totalPages: Int = 0,
    val currentPage: Int = 0,
    val description: String? = null,
    val genre: String? = null,
    val publicationDate: String? = null,
    val language: String = "en",
    val fileSize: Long = 0,
    val addedDate: Long = System.currentTimeMillis(),
    val lastReadDate: Long? = null,
    val isFavorite: Boolean = false,
    val readingStatus: ReadingStatus = ReadingStatus.TO_READ,
    val progress: Float = 0f,
    val isbn: String? = null,
    val publisher: String? = null,
    val rating: Float = 0f,
    val userRating: Float = 0f
) : Parcelable

enum class BookFormat {
    EPUB,
    PDF,
    MOBI,
    TXT,
    AZW,
    AZW3,
    FB2,
    DJVU
}

enum class ReadingStatus {
    TO_READ,
    READING,
    COMPLETED,
    DNF // Did Not Finish
}
