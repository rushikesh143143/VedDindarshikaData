package com.marathi.vedcalendar.util

import com.marathi.vedcalendar.BuildConfig

/**
 * AdMob आणि Meta Audience Network साठी जाहिरात कॉन्फिगरेशन
 * Build Variants (debug vs release) किंवा remote force_test_ads नुसार आपोआप Test किंवा Real IDs निवडले जातात:
 * - Debug Mode किंवा force_test_ads = true: आपोआप Test IDs वापरले जातात.
 * - Release Mode (Play Store Live) आणि force_test_ads = false: ओरिजिनल प्रॉडक्शन IDs वापरले जातात.
 */
object AdConfig {
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
    const val TEST_NATIVE_VIDEO_AD_UNIT_ID = "ca-app-pub-3940256099942544/1044960115"
    const val TEST_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

    val IS_TEST_MODE: Boolean
        get() = BuildConfig.IS_TEST_ADS || FeatureFlags.isForceTestAds

    val BANNER_AD_UNIT_ID: String
        get() = if (IS_TEST_MODE) TEST_BANNER_AD_UNIT_ID else BuildConfig.ADMOB_BANNER_ID

    val INTERSTITIAL_AD_UNIT_ID: String
        get() = if (IS_TEST_MODE) TEST_INTERSTITIAL_AD_UNIT_ID else BuildConfig.ADMOB_INTERSTITIAL_ID

    val REWARDED_AD_UNIT_ID: String
        get() = if (IS_TEST_MODE) TEST_REWARDED_AD_UNIT_ID else BuildConfig.ADMOB_REWARDED_ID

    val NATIVE_AD_UNIT_ID: String
        get() = nativeAdUnitId(videoOnly = true)

    fun nativeAdUnitId(videoOnly: Boolean = true): String =
        if (IS_TEST_MODE) {
            if (videoOnly) TEST_NATIVE_VIDEO_AD_UNIT_ID else TEST_NATIVE_AD_UNIT_ID
        } else {
            BuildConfig.ADMOB_NATIVE_ID
        }
}
