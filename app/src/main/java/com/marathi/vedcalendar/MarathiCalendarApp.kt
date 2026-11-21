package com.marathi.vedcalendar

import android.app.Application
import com.marathi.vedcalendar.di.AppContainer
import com.marathi.vedcalendar.di.DefaultAppContainer

class MarathiCalendarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
