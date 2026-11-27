package com.marathi.vedcalendar

import android.app.Application
import com.marathi.vedcalendar.di.AppContainer
import com.marathi.vedcalendar.di.DefaultAppContainer
import kotlinx.coroutines.launch

class MarathiCalendarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        com.marathi.vedcalendar.util.FeatureFlags.init(this)
        com.marathi.vedcalendar.data.security.SecurityGuard.enforceIntegrityOrTerminate(this)
        container = DefaultAppContainer(this)
        com.marathi.vedcalendar.util.AdManager.initialize(this)

        // बॅकग्राउंड थ्रेडवर (IO Dispatcher) पंचांग डेटा मेमरीमध्ये प्री-वॉर्म करणे
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            com.marathi.vedcalendar.data.datasource.PanchangExtrasDataSource.prewarm(this@MarathiCalendarApp)
        }
    }
}
