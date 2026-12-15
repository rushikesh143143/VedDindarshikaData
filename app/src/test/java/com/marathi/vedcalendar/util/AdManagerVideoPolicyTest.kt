package com.marathi.vedcalendar.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdManagerVideoPolicyTest {

    @Test
    fun shouldAcceptNativeAd_videoOnly_acceptsOnlyVideoCreatives() {
        assertTrue(
            AdManager.shouldAcceptNativeAd(
                hasMediaContent = true,
                hasVideoContent = true,
                requireVideoOnly = true
            )
        )
        assertFalse(
            AdManager.shouldAcceptNativeAd(
                hasMediaContent = true,
                hasVideoContent = false,
                requireVideoOnly = true
            )
        )
        assertFalse(
            AdManager.shouldAcceptNativeAd(
                hasMediaContent = false,
                hasVideoContent = false,
                requireVideoOnly = true
            )
        )
        assertFalse(
            AdManager.shouldAcceptNativeAd(
                hasMediaContent = false,
                hasVideoContent = true,
                requireVideoOnly = true
            )
        )
    }

    @Test
    fun shouldAcceptNativeAd_nonVideoAllowed_acceptsAnyCreative() {
        assertTrue(
            AdManager.shouldAcceptNativeAd(
                hasMediaContent = false,
                hasVideoContent = false,
                requireVideoOnly = false
            )
        )
        assertTrue(
            AdManager.shouldAcceptNativeAd(
                hasMediaContent = true,
                hasVideoContent = false,
                requireVideoOnly = false
            )
        )
    }

    @Test
    fun shouldRetryNonVideoNativeAd_isStrictlyBounded() {
        assertTrue(AdManager.shouldRetryNonVideoNativeAd(attempt = 0, maxRetryAttempts = 1, requireVideoOnly = true))
        assertFalse(AdManager.shouldRetryNonVideoNativeAd(attempt = 1, maxRetryAttempts = 1, requireVideoOnly = true))
        assertFalse(AdManager.shouldRetryNonVideoNativeAd(attempt = 0, maxRetryAttempts = 1, requireVideoOnly = false))
    }

    @Test
    fun computeMediaHeightPx_handlesInvalidAndExtremeAspectRatiosSafely() {
        // Zero / invalid aspect ratio falls back to safe default height (195dp * 3 = 585px)
        assertEquals(585, AdManager.computeMediaHeightPx(density = 3f, aspectRatio = 0f, widthPx = 1000))
        assertEquals(585, AdManager.computeMediaHeightPx(density = 3f, aspectRatio = -1f, widthPx = 1000))
        assertEquals(585, AdManager.computeMediaHeightPx(density = 3f, aspectRatio = 1.77f, widthPx = 0))

        // Standard 16:9 landscape fits comfortably within [170dp, 240dp]
        val landscapeH = AdManager.computeMediaHeightPx(density = 3f, aspectRatio = 1.77f, widthPx = 960)
        assertEquals(542, landscapeH)

        // Tall portrait aspect clamps to max 240dp * 3 = 720px so it doesn't blow up layout
        val portraitClamped = AdManager.computeMediaHeightPx(density = 3f, aspectRatio = 0.5f, widthPx = 960)
        assertEquals(720, portraitClamped)

        // Ultra-wide aspect clamps to min 170dp * 3 = 510px so video player is never crushed
        val wideClamped = AdManager.computeMediaHeightPx(density = 3f, aspectRatio = 4.0f, widthPx = 960)
        assertEquals(510, wideClamped)
    }

    @Test
    fun isActivityAlive_nullReturnsFalse() {
        assertFalse(AdManager.isActivityAlive(null))
    }

    @Test
    fun adConfig_testModeUsesOfficialNativeVideoTestUnitId() {
        assertEquals("ca-app-pub-3940256099942544/1044960115", AdConfig.TEST_NATIVE_VIDEO_AD_UNIT_ID)
        assertEquals(AdConfig.TEST_NATIVE_VIDEO_AD_UNIT_ID, AdConfig.nativeAdUnitId(videoOnly = true))
        assertEquals(AdConfig.TEST_NATIVE_VIDEO_AD_UNIT_ID, AdConfig.NATIVE_AD_UNIT_ID)
    }

    @Test
    fun adConfig_testModeUsesOfficialRewardedTestUnitId() {
        assertEquals("ca-app-pub-3940256099942544/5224354917", AdConfig.TEST_REWARDED_AD_UNIT_ID)
        assertEquals(AdConfig.TEST_REWARDED_AD_UNIT_ID, AdConfig.REWARDED_AD_UNIT_ID)
    }

    @Test
    fun rewardedUnlock_resetsOnNextCalendarDayAtMidnight() {
        assertFalse(AdManager.isUnlockedForDate(null, "2026-12-15"))
        assertFalse(AdManager.isUnlockedForDate("", "2026-12-15"))
        assertTrue(AdManager.isUnlockedForDate("2026-12-15", "2026-12-15"))
        // After 12:00 AM midnight rollover to next day
        assertFalse(AdManager.isUnlockedForDate("2026-12-15", "2026-12-16"))
    }

    @Test
    fun interstitialCooldown_suppressesImmediatelyAfterRewardedAd() {
        val shownAt = 1_000_000L
        assertFalse(AdManager.isWithinCooldown(0L, nowMs = shownAt))
        assertTrue(AdManager.isWithinCooldown(shownAt, nowMs = shownAt + 10_000L, cooldownMs = 60_000L))
        assertFalse(AdManager.isWithinCooldown(shownAt, nowMs = shownAt + 60_000L, cooldownMs = 60_000L))
        assertFalse(AdManager.isWithinCooldown(shownAt, nowMs = shownAt + 120_000L, cooldownMs = 60_000L))
    }
}
