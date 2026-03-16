package com.ebook.reader.di

import android.content.Context
import androidx.room.Room
import com.ebook.reader.data.local.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideEbookDatabase(@ApplicationContext context: Context): EbookDatabase {
        return Room.databaseBuilder(
            context,
            EbookDatabase::class.java,
            "ebook_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideBookDao(database: EbookDatabase): BookDao = database.bookDao()

    @Provides
    fun provideReadingProgressDao(database: EbookDatabase): ReadingProgressDao = 
        database.readingProgressDao()

    @Provides
    fun provideChallengeDao(database: EbookDatabase): ChallengeDao = database.challengeDao()

    @Provides
    fun provideUserDao(database: EbookDatabase): UserDao = database.userDao()

    @Provides
    fun provideCommunityDao(database: EbookDatabase): CommunityDao = database.communityDao()

    @Provides
    fun provideReadingSessionDao(database: EbookDatabase): ReadingSessionDao = 
        database.readingSessionDao()

    @Provides
    fun providePreferencesDao(database: EbookDatabase): PreferencesDao = 
        database.preferencesDao()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()
}
