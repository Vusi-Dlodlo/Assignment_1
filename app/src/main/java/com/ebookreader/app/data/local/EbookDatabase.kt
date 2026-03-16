package com.ebookreader.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ebookreader.app.data.local.dao.*
import com.ebookreader.app.data.model.*

@Database(
    entities = [
        Book::class,
        ReadingProgress::class,
        Challenge::class,
        User::class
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
}
