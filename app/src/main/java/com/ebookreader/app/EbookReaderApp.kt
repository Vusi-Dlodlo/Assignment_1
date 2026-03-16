package com.ebookreader.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class EbookReaderApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
