package com.marathi.vedcalendar.util

import android.content.pm.PackageManager
import com.marathi.vedcalendar.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIconManagerTest {

    @Test
    fun targetAliasForLanguage_mapsEnglishAndMarathiCorrectly() {
        assertEquals(
            AppIconManager.AliasTarget.ENGLISH,
            AppIconManager.targetAliasForLanguage(isEnglish = true)
        )
        assertEquals(
            AppIconManager.AliasTarget.MARATHI,
            AppIconManager.targetAliasForLanguage(isEnglish = false)
        )
    }

    @Test
    fun shouldSwitchAlias_defaultFreshInstallMarathi_isNoOp() {
        val needsSwitch = AppIconManager.shouldSwitchAlias(
            targetState = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
            otherState = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
            targetIsDefaultEnabled = true
        )
        assertFalse(needsSwitch)
    }

    @Test
    fun shouldSwitchAlias_defaultFreshInstallToEnglish_requiresSwitch() {
        val needsSwitch = AppIconManager.shouldSwitchAlias(
            targetState = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
            otherState = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
            targetIsDefaultEnabled = false
        )
        assertTrue(needsSwitch)
    }

    @Test
    fun shouldSwitchAlias_alreadyEnglish_isNoOp() {
        val needsSwitch = AppIconManager.shouldSwitchAlias(
            targetState = PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            otherState = PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            targetIsDefaultEnabled = false
        )
        assertFalse(needsSwitch)
    }

    @Test
    fun shouldSwitchAlias_englishBackToMarathi_requiresSwitch() {
        val needsSwitch = AppIconManager.shouldSwitchAlias(
            targetState = PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            otherState = PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            targetIsDefaultEnabled = true
        )
        assertTrue(needsSwitch)
    }

    @Test
    fun shouldSwitchAlias_alreadyMarathiExplicit_isNoOp() {
        val needsSwitch = AppIconManager.shouldSwitchAlias(
            targetState = PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            otherState = PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            targetIsDefaultEnabled = true
        )
        assertFalse(needsSwitch)
    }

    @Test
    fun statusCardLogoRes_selectsEnglishLogoOnlyInEnglishMode() {
        assertEquals(R.drawable.ic_app_logo_en, AppIconManager.getStatusCardLogoRes(isEnglish = true))
        assertEquals(R.drawable.ic_app_logo_en, AppIconManager.getStatusCardLogoFallbackRes(isEnglish = true))
        assertEquals(R.mipmap.ic_launcher_round, AppIconManager.getStatusCardLogoRes(isEnglish = false))
        assertEquals(R.mipmap.ic_launcher, AppIconManager.getStatusCardLogoFallbackRes(isEnglish = false))
    }
}
