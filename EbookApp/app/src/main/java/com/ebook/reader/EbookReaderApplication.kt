package com.ebook.reader

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class EbookReaderApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize any required libraries
    }
}
