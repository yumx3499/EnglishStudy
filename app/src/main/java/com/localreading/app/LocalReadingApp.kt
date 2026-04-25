package com.localreading.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LocalReadingApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Application initialization
    }
}
