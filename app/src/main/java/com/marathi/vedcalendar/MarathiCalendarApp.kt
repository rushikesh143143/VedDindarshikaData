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
        container = DefaultAppContainer(this)
        com.marathi.vedcalendar.util.AdManager.initialize(this)

        // बॅकग्राउंड थ्रेडवर (IO Dispatcher) सर्व अवजड डेटा व सुरक्षा तपासणी प्री-वॉर्म करणे (No Main Thread Blocking)
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            // १. सुरक्षा व अखंडता तपासणी (Anti-debug/maps/socket check) बॅकग्राउंडवर
            com.marathi.vedcalendar.data.security.SecurityGuard.enforceIntegrityOrTerminate(this@MarathiCalendarApp)

            // २. सर्व वर्षांचा कॅलेंडर डे डेटा मेमरीमध्ये प्री-वॉर्म करणे
            container.localDataSource.prewarm()

            // ३. पंचांग एक्स्ट्रा डेटा प्री-वॉर्म करणे
            com.marathi.vedcalendar.data.datasource.PanchangExtrasDataSource.prewarm(this@MarathiCalendarApp)

            // ४. राशी भविष्य डेटा प्री-वॉर्म करणे
            com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource.prewarm(this@MarathiCalendarApp)
        }
    }
}
