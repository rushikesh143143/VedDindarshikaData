package com.marathi.vedcalendar.util

import android.content.Context

/**
 * ॲप मधील विविध फिचर्स रिमोटली (version.json द्वारे) किंवा लोकली कंट्रोल करण्यासाठी
 */
object FeatureFlags {
    const val PREFS_NAME = "calendar_sync_prefs"
    const val PREF_ENABLE_STATUS_SHARE = "pref_enable_status_share"
    const val PREF_ENABLE_ADS = "pref_enable_ads"
    const val PREF_ENABLE_BANNER_ADS = "pref_enable_banner_ads"
    const val PREF_ENABLE_INTERSTITIAL_ADS = "pref_enable_interstitial_ads"
    const val PREF_INTERSTITIAL_INTERVAL = "pref_interstitial_interval"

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

    /**
     * जाहिराती (Ads Master Switch) सुरू आहेत का हे तपासणे
     * Default: true
     */
    fun isAdsEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(PREF_ENABLE_ADS, true)
    }

    /**
     * बॅनर जाहिराती सुरू आहेत का हे तपासणे
     * Default: true
     */
    fun isBannerAdsEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return isAdsEnabled(context) && prefs.getBoolean(PREF_ENABLE_BANNER_ADS, true)
    }

    /**
     * इंटरस्टिशियल (फुल स्क्रीन) जाहिराती सुरू आहेत का हे तपासणे
     * Default: true
     */
    fun isInterstitialAdsEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return isAdsEnabled(context) && prefs.getBoolean(PREF_ENABLE_INTERSTITIAL_ADS, true)
    }

    /**
     * दर किती क्लिक्सनंतर इंटरस्टिशियल जाहिरात दाखवायची (Default: 3)
     */
    fun getInterstitialInterval(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(PREF_INTERSTITIAL_INTERVAL, 3)
    }

    /**
     * version.json वरून जाहिरातींचे सर्व फ्लॅग्स अपडेट करणे
     */
    fun updateAdFlags(
        context: Context,
        enableAds: Boolean,
        enableBannerAds: Boolean,
        enableInterstitialAds: Boolean,
        interstitialInterval: Int
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(PREF_ENABLE_ADS, enableAds)
            .putBoolean(PREF_ENABLE_BANNER_ADS, enableBannerAds)
            .putBoolean(PREF_ENABLE_INTERSTITIAL_ADS, enableInterstitialAds)
            .putInt(PREF_INTERSTITIAL_INTERVAL, interstitialInterval)
            .apply()
    }
}
