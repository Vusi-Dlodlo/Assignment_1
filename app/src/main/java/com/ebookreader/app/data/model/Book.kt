package com.ebookreader.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.PropertyName
import java.util.Date

@Entity(tableName = "books")
data class Book(
    @PrimaryKey
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val filePath: String = "",
    val fileFormat: BookFormat = BookFormat.EPUB,
    val fileSize: Long = 0,
    val totalPages: Int = 0,
    val genre: String = "",
    val language: String = "en",
    val publisher: String = "",
    val publishedDate: String = "",
    val isbn: String = "",
    val rating: Float = 0f,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val addedDate: Long = System.currentTimeMillis(),
    val lastOpenedDate: Long? = null,
    val driveFileId: String? = null,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

enum class BookFormat {
    EPUB,
    PDF,
    TXT,
    MOBI,
    AZW,
    UNKNOWN
}

enum class SyncStatus {
    SYNCED,
    PENDING,
    SYNCING,
    ERROR
}
