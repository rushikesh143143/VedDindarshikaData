package com.marathi.vedcalendar

import android.app.Application
import android.content.Context
import com.marathi.vedcalendar.di.AppContainer
import com.marathi.vedcalendar.di.DefaultAppContainer
import com.marathi.vedcalendar.util.LanguageManager
import kotlinx.coroutines.launch

class MarathiCalendarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LanguageManager.wrapContext(base))
    }

    override fun onCreate() {
        super.onCreate()
        LanguageManager.init(this)
        if (LanguageManager.hasChosenLanguage(this)) {
            com.marathi.vedcalendar.util.AppIconManager.syncLauncherIcon(
                this,
                LanguageManager.getSelectedLanguage(this)
            )
        }
        com.marathi.vedcalendar.util.FeatureFlags.init(this)
        com.marathi.vedcalendar.util.CrashReporter.init(this)
        container = DefaultAppContainer(this)
        com.marathi.vedcalendar.util.AdManager.initialize(this)

        // बॅकग्राउंड थ्रेडवर (IO Dispatcher) सर्व अवजड डेटा व सुरक्षा तपासणी प्री-वॉर्म करणे (No Main Thread Blocking)
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            // १. सुरक्षा व अखंडता तपासणी (Anti-debug/maps/socket check) बॅकग्राउंडवर
            com.marathi.vedcalendar.data.security.SecurityGuard.enforceIntegrityOrTerminate(this@MarathiCalendarApp)

            // २. भाषा निवडलेली असल्यासच सक्रिय भाषेचा डेटा मेमरीमध्ये प्री-वॉर्म करणे
            if (LanguageManager.hasChosenLanguage(this@MarathiCalendarApp)) {
                container.localDataSource.prewarm()
                com.marathi.vedcalendar.data.datasource.PanchangExtrasDataSource.prewarm(this@MarathiCalendarApp)
                com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource.prewarm(this@MarathiCalendarApp)
            }
        }
    }
}
