package com.ebookapp.di

import android.content.Context
import androidx.room.Room
import com.ebookapp.data.local.EbookDatabase
import com.ebookapp.data.local.dao.*
import com.ebookapp.data.remote.FirebaseService
import com.ebookapp.data.remote.GoogleDriveService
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
    fun provideEbookDatabase(
        @ApplicationContext context: Context
    ): EbookDatabase {
        return Room.databaseBuilder(
            context,
            EbookDatabase::class.java,
            EbookDatabase.DATABASE_NAME
        ).build()
    }
    
    @Provides
    @Singleton
    fun provideBookDao(database: EbookDatabase): BookDao = database.bookDao()
    
    @Provides
    @Singleton
    fun provideReadingSessionDao(database: EbookDatabase): ReadingSessionDao = 
        database.readingSessionDao()
    
    @Provides
    @Singleton
    fun provideReadingChallengeDao(database: EbookDatabase): ReadingChallengeDao = 
        database.readingChallengeDao()
    
    @Provides
    @Singleton
    fun provideBookmarkDao(database: EbookDatabase): BookmarkDao = 
        database.bookmarkDao()
    
    @Provides
    @Singleton
    fun provideUserProfileDao(database: EbookDatabase): UserProfileDao = 
        database.userProfileDao()
    
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
    
    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()
    
    @Provides
    @Singleton
    fun provideFirebaseService(
        auth: FirebaseAuth,
        firestore: FirebaseFirestore,
        storage: FirebaseStorage
    ): FirebaseService = FirebaseService(auth, firestore, storage)
    
    @Provides
    @Singleton
    fun provideGoogleDriveService(
        @ApplicationContext context: Context
    ): GoogleDriveService = GoogleDriveService(context)
}
