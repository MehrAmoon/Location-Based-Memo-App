package com.sap.codelab

import android.app.Application
import androidx.work.Configuration
import com.sap.codelab.repository.Repository
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class with Hilt setup.
 */
@HiltAndroidApp
class MemoApplication : Application(), Configuration.Provider {

    override fun getWorkManagerConfiguration(): Configuration {
        return Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        Repository.initialize(this)
    }
}