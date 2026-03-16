package com.ebookapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ebookapp.data.local.dao.*
import com.ebookapp.data.model.*

@Database(
    entities = [
        Book::class,
        ReadingSession::class,
        ReadingChallenge::class,
        Bookmark::class,
        UserProfile::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class EbookDatabase : RoomDatabase() {
    
    abstract fun bookDao(): BookDao
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun readingChallengeDao(): ReadingChallengeDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun userProfileDao(): UserProfileDao
    
    companion object {
        const val DATABASE_NAME = "ebook_database"
    }
}
