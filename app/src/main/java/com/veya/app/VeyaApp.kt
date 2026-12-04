package com.veya.app

import android.app.Application
import com.veya.app.data.DataInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class VeyaApp : Application() {

    @Inject lateinit var dataInitializer: DataInitializer

    override fun onCreate() {
        super.onCreate()
        dataInitializer.start()
    }
}
