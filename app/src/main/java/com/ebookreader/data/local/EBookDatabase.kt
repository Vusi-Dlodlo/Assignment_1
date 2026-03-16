package com.ebookreader.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ebookreader.data.model.*

@Database(
    entities = [
        Book::class,
        ReadingProgress::class,
        ReadingSessionEntity::class,
        Challenge::class,
        UserChallenge::class,
        UserProfile::class,
        UserSettings::class,
        Post::class,
        Comment::class,
        BookReview::class,
        Bookmark::class,
        Highlight::class,
        Note::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class EBookDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun readingProgressDao(): ReadingProgressDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun userDao(): UserDao
    abstract fun communityDao(): CommunityDao
    abstract fun bookmarkDao(): BookmarkDao
}
