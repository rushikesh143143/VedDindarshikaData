package com.marathi.vedcalendar.util

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.marathi.vedcalendar.BuildConfig

/**
 * Firebase Crashlytics सुरक्षितपणे इनिशियलाइझ व वापरण्यासाठी हेल्पर.
 * JVM युनिट टेस्ट्समध्ये FirebaseApp नसल्यास क्रॅश होऊ नये म्हणून सर्व कॉल्स runCatching मध्ये आहेत.
 */
object CrashReporter {

    fun init(context: Context) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.isCrashlyticsCollectionEnabled = true
            crashlytics.setCustomKey("build_type", BuildConfig.BUILD_TYPE)
            crashlytics.setCustomKey("is_test_ads", BuildConfig.IS_TEST_ADS)
            crashlytics.setCustomKey("version_name", BuildConfig.VERSION_NAME)
            syncAppContextKeys(context)
        }
    }

    fun syncAppContextKeys(context: Context) {
        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            crashlytics.setCustomKey("app_language", LanguageManager.getSelectedLanguage(context))
            crashlytics.setCustomKey("is_gold_silver_enabled", FeatureFlags.isGoldSilverEnabled)
        }
    }

    fun log(message: String) {
        runCatching {
            FirebaseCrashlytics.getInstance().log(message)
        }
    }

    fun recordNonFatal(throwable: Throwable, contextMessage: String? = null) {
        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()
            if (!contextMessage.isNullOrBlank()) {
                crashlytics.log(contextMessage)
            }
            crashlytics.recordException(throwable)
        }
    }
}
