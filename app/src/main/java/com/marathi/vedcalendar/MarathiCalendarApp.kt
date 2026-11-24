package com.marathi.vedcalendar

import android.app.Application
import com.marathi.vedcalendar.di.AppContainer
import com.marathi.vedcalendar.di.DefaultAppContainer

class MarathiCalendarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        com.marathi.vedcalendar.util.FeatureFlags.init(this)
        com.marathi.vedcalendar.data.security.SecurityGuard.enforceIntegrityOrTerminate(this)
        container = DefaultAppContainer(this)
        com.marathi.vedcalendar.util.AdManager.initialize(this)
    }
}
