package com.marathi.vedcalendar.util

import com.marathi.vedcalendar.BuildConfig

/**
 * AdMob आणि Meta Audience Network साठी जाहिरात कॉन्फिगरेशन
 * Build Variants (debug vs release) नुसार आपोआप Test किंवा Real IDs निवडले जातात:
 * - Debug Mode (Android Studio / Emulator): आपोआप Test IDs वापरले जातात (IS_TEST_MODE = true).
 * - Release Mode (Play Store AAB): आपोआप Original Production IDs वापरले जातात (IS_TEST_MODE = false).
 */
object AdConfig {
    val IS_TEST_MODE: Boolean
        get() = BuildConfig.IS_TEST_ADS

    val BANNER_AD_UNIT_ID: String
        get() = BuildConfig.ADMOB_BANNER_ID

    val INTERSTITIAL_AD_UNIT_ID: String
        get() = BuildConfig.ADMOB_INTERSTITIAL_ID
}
