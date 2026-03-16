package com.ebookapp.data.model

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
    val filePath: String,
    val fileFormat: BookFormat,
    val totalPages: Int = 0,
    val currentPage: Int = 0,
    val currentChapter: Int = 0,
    val readingStatus: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val genre: String = "",
    val description: String = "",
    val publishedDate: String = "",
    val addedDate: Long = System.currentTimeMillis(),
    val lastReadDate: Long? = null,
    val isFavorite: Boolean = false,
    val rating: Float = 0f,
    val driveFileId: String? = null,
    val syncedWithDrive: Boolean = false,
    val fileSize: Long = 0
) : Parcelable {
    val progress: Float
        get() = if (totalPages > 0) currentPage.toFloat() / totalPages else 0f
}

enum class BookFormat {
    EPUB, PDF, MOBI, TXT
}

enum class ReadingStatus {
    READING, COMPLETED, WANT_TO_READ, ON_HOLD
}
