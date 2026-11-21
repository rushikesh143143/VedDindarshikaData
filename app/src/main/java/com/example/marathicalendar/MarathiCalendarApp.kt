package com.example.marathicalendar

import android.app.Application
import com.example.marathicalendar.di.AppContainer
import com.example.marathicalendar.di.DefaultAppContainer

class MarathiCalendarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
