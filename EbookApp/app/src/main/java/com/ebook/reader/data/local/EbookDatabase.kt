package com.ebook.reader.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ebook.reader.models.*

@Database(
    entities = [
        Book::class,
        ReadingProgress::class,
        ReadingChallenge::class,
        ChallengeProgress::class,
        User::class,
        UserStats::class,
        CommunityPost::class,
        Comment::class,
        ReadingSession::class,
        ReadingPreferences::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class EbookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun readingProgressDao(): ReadingProgressDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun userDao(): UserDao
    abstract fun communityDao(): CommunityDao
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun preferencesDao(): PreferencesDao
}
