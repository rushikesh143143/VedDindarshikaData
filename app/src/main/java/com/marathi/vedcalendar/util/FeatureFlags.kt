package com.marathi.vedcalendar.util

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * ॲप मधील विविध फिचर्स रिमोटली (version.json द्वारे) किंवा लोकली कंट्रोल करण्यासाठी
 * Compose स्टेट्स वापरून UI त्वरित रिॲक्टिव्ह केले आहे.
 */
object FeatureFlags {
    const val PREFS_NAME = "calendar_sync_prefs"
    const val PREF_ENABLE_STATUS_SHARE = "pref_enable_status_share"
    const val PREF_ENABLE_ADS = "pref_enable_ads"
    const val PREF_ENABLE_BANNER_ADS = "pref_enable_banner_ads"
    const val PREF_ENABLE_INTERSTITIAL_ADS = "pref_enable_interstitial_ads"
    const val PREF_ENABLE_NATIVE_ADS = "pref_enable_native_ads"
    const val PREF_ENABLE_REWARDED_ADS = "pref_enable_rewarded_ads"
    const val PREF_FORCE_TEST_ADS = "pref_force_test_ads"
    const val PREF_INTERSTITIAL_INTERVAL = "pref_interstitial_interval"
    const val PREF_ENABLE_TODAY_MARQUEE = "pref_enable_today_marquee"
    const val PREF_ENABLE_GOLD_SILVER = "pref_enable_gold_silver"
    const val PREF_ENABLE_ENGLISH_LANGUAGE = "pref_enable_english_language"
    const val PREF_ENABLE_HINDI_LANGUAGE = "pref_enable_hindi_language"

    private var initialized = false

    // Reactive Compose states - हे बदलताच सर्व ॲक्टिव्ह स्क्रीनवर ॲड्स तात्काळ दिसतील किंवा लपतील
    var isAdsEnabled by mutableStateOf(true)
        private set
    var isBannerAdsEnabled by mutableStateOf(true)
        private set
    var isInterstitialAdsEnabled by mutableStateOf(true)
        private set
    var isNativeAdsEnabled by mutableStateOf(true)
        private set
    var isRewardedAdsEnabled by mutableStateOf(true)
        private set
    var isForceTestAds by mutableStateOf(false)
        private set
    var interstitialInterval by mutableIntStateOf(3)
        private set
    var isStatusShareEnabled by mutableStateOf(true)
        private set
    var isTodayMarqueeEnabled by mutableStateOf(false)
        private set
    var isGoldSilverEnabled by mutableStateOf(false)
        private set
    var isEnglishLanguageEnabled by mutableStateOf(true)
        private set
    var isHindiLanguageEnabled by mutableStateOf(true)
        private set

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ads = prefs.getBoolean(PREF_ENABLE_ADS, true)
        val banner = prefs.getBoolean(PREF_ENABLE_BANNER_ADS, true)
        val interstitial = prefs.getBoolean(PREF_ENABLE_INTERSTITIAL_ADS, true)
        val native = prefs.getBoolean(PREF_ENABLE_NATIVE_ADS, true)
        val rewarded = prefs.getBoolean(PREF_ENABLE_REWARDED_ADS, true)
        val forceTest = prefs.getBoolean(PREF_FORCE_TEST_ADS, false)
        val interval = prefs.getInt(PREF_INTERSTITIAL_INTERVAL, 3)
        val statusShare = prefs.getBoolean(PREF_ENABLE_STATUS_SHARE, true)
        val todayMarquee = prefs.getBoolean(PREF_ENABLE_TODAY_MARQUEE, false)
        val goldSilver = prefs.getBoolean(PREF_ENABLE_GOLD_SILVER, false)
        val englishLang = prefs.getBoolean(PREF_ENABLE_ENGLISH_LANGUAGE, true)
        val hindiLang = prefs.getBoolean(PREF_ENABLE_HINDI_LANGUAGE, true)

        isAdsEnabled = ads
        isBannerAdsEnabled = ads && banner
        isInterstitialAdsEnabled = ads && interstitial
        isNativeAdsEnabled = ads && native
        isRewardedAdsEnabled = ads && rewarded
        isForceTestAds = forceTest
        interstitialInterval = interval
        isStatusShareEnabled = statusShare
        isTodayMarqueeEnabled = todayMarquee
        isGoldSilverEnabled = goldSilver
        isEnglishLanguageEnabled = englishLang
        isHindiLanguageEnabled = hindiLang
    }

    internal fun resetForTest() {
        initialized = false
        isAdsEnabled = true
        isBannerAdsEnabled = true
        isInterstitialAdsEnabled = true
        isNativeAdsEnabled = true
        isRewardedAdsEnabled = true
        isForceTestAds = false
        interstitialInterval = 3
        isStatusShareEnabled = true
        isTodayMarqueeEnabled = false
        isGoldSilverEnabled = false
        isEnglishLanguageEnabled = true
        isHindiLanguageEnabled = true
    }

    /**
     * English भाषा रिमोटली (version.json वरून) सुरू आहे का हे तपासणे
     */
    fun isEnglishLanguageEnabled(context: Context): Boolean {
        init(context)
        return isEnglishLanguageEnabled
    }

    /**
     * रिमोटली (version.json वरून) किंवा लोकली English भाषा ऑन/ऑफ फ्लॅग अपडेट करणे
     */
    fun setEnglishLanguageEnabled(context: Context, enabled: Boolean) {
        init(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_ENABLE_ENGLISH_LANGUAGE, enabled).apply()
        isEnglishLanguageEnabled = enabled
    }

    /**
     * Hindi भाषा रिमोटली (version.json वरून) सुरू आहे का हे तपासणे
     */
    fun isHindiLanguageEnabled(context: Context): Boolean {
        init(context)
        return isHindiLanguageEnabled
    }

    /**
     * रिमोटली (version.json वरून) किंवा लोकली Hindi भाषा ऑन/ऑफ फ्लॅग अपडेट करणे
     */
    fun setHindiLanguageEnabled(context: Context, enabled: Boolean) {
        init(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_ENABLE_HINDI_LANGUAGE, enabled).apply()
        isHindiLanguageEnabled = enabled
    }

    /**
     * आजच्या दिवसाची स्क्रोलिंग पट्टी सुरू आहे का हे तपासणे
     */
    fun isTodayMarqueeEnabled(context: Context): Boolean {
        init(context)
        return isTodayMarqueeEnabled
    }

    /**
     * रिमोटली (version.json वरून) किंवा लोकली आजच्या दिवसाच्या पट्टीचा फ्लॅग अपडेट करणे
     */
    fun setTodayMarqueeEnabled(context: Context, enabled: Boolean) {
        init(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_ENABLE_TODAY_MARQUEE, enabled).apply()
        isTodayMarqueeEnabled = enabled
    }

    /**
     * सोने-चांदी भाव पट्टी व सराफा बाजार टॅब सुरू आहे का हे तपासणे
     */
    fun isGoldSilverEnabled(context: Context): Boolean {
        init(context)
        return isGoldSilverEnabled
    }

    /**
     * रिमोटली (version.json वरून) किंवा लोकली सोने-चांदी फ्लॅग अपडेट करणे
     */
    fun setGoldSilverEnabled(context: Context, enabled: Boolean) {
        init(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_ENABLE_GOLD_SILVER, enabled).apply()
        isGoldSilverEnabled = enabled
    }

    /**
     * स्टेटस शेअर (व्हॉट्सॲप स्टेटस मेकर पट्टी व डायलॉग) सुरू आहे का हे तपासणे
     */
    fun isStatusShareEnabled(context: Context): Boolean {
        init(context)
        return isStatusShareEnabled
    }

    /**
     * रिमोटली (version.json वरून) किंवा लोकली फ्लॅग अपडेट करणे
     */
    fun setStatusShareEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(PREF_ENABLE_STATUS_SHARE, enabled).apply()
        isStatusShareEnabled = enabled
    }

    /**
     * जाहिराती (Ads Master Switch) सुरू आहेत का हे तपासणे
     */
    fun isAdsEnabled(context: Context): Boolean {
        init(context)
        return isAdsEnabled
    }

    /**
     * बॅनर जाहिराती सुरू आहेत का हे तपासणे
     */
    fun isBannerAdsEnabled(context: Context): Boolean {
        init(context)
        return isBannerAdsEnabled
    }

    /**
     * इंटरस्टिशियल (फुल स्क्रीन) जाहिराती सुरू आहेत का हे तपासणे
     */
    fun isInterstitialAdsEnabled(context: Context): Boolean {
        init(context)
        return isInterstitialAdsEnabled
    }

    /**
     * रिवॉर्डेड (Rewarded) जाहिराती सुरू आहेत का हे तपासणे
     */
    fun isRewardedAdsEnabled(context: Context): Boolean {
        init(context)
        return isRewardedAdsEnabled
    }

    /**
     * थेट Google Test Ads दाखवायच्या आहेत का (रिलीज मोडमध्येही टेस्ट करण्यासाठी)
     */
    fun isForceTestAds(context: Context): Boolean {
        init(context)
        return isForceTestAds
    }

    /**
     * दर किती क्लिक्सनंतर इंटरस्टिशियल जाहिरात दाखवायची (Default: 3)
     */
    fun getInterstitialInterval(context: Context): Int {
        init(context)
        return interstitialInterval
    }

    /**
     * version.json वरून जाहिरातींचे सर्व फ्लॅग्स अपडेट करणे
     */
    fun updateAdFlags(
        context: Context,
        enableAds: Boolean,
        enableBannerAds: Boolean,
        enableInterstitialAds: Boolean,
        forceTestAds: Boolean,
        interstitialInterval: Int,
        enableNativeAds: Boolean = true,
        enableRewardedAds: Boolean = true
    ) {
        init(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(PREF_ENABLE_ADS, enableAds)
            .putBoolean(PREF_ENABLE_BANNER_ADS, enableBannerAds)
            .putBoolean(PREF_ENABLE_INTERSTITIAL_ADS, enableInterstitialAds)
            .putBoolean(PREF_ENABLE_NATIVE_ADS, enableNativeAds)
            .putBoolean(PREF_ENABLE_REWARDED_ADS, enableRewardedAds)
            .putBoolean(PREF_FORCE_TEST_ADS, forceTestAds)
            .putInt(PREF_INTERSTITIAL_INTERVAL, interstitialInterval)
            .apply()

        isAdsEnabled = enableAds
        isBannerAdsEnabled = enableAds && enableBannerAds
        isInterstitialAdsEnabled = enableAds && enableInterstitialAds
        isNativeAdsEnabled = enableAds && enableNativeAds
        isRewardedAdsEnabled = enableAds && enableRewardedAds
        isForceTestAds = forceTestAds
        this.interstitialInterval = interstitialInterval
    }
}
