package com.marathi.vedcalendar.util

import android.content.Context

/**
 * ॲप मधील विविध फिचर्स रिमोटली (version.json द्वारे) किंवा लोकली कंट्रोल करण्यासाठी
 */
object FeatureFlags {
    const val PREFS_NAME = "calendar_sync_prefs"
    const val PREF_ENABLE_STATUS_SHARE = "pref_enable_status_share"

    /**
     * स्टेटस शेअर (व्हॉट्सॲप स्टेटस मेकर पट्टी व डायलॉग) सुरू आहे का हे तपासणे
     * Default: false (सध्या हे फीचर बंद ठेवले आहे)
     */
    fun isStatusShareEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(PREF_ENABLE_STATUS_SHARE, false)
    }

    /**
     * रिमोटली (version.json वरून) किंवा लोकली फ्लॅग अपडेट करणे
     */
    fun setStatusShareEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_ENABLE_STATUS_SHARE, enabled).apply()
    }
}
