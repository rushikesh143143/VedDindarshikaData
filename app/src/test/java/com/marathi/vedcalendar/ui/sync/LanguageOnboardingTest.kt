package com.marathi.vedcalendar.ui.sync

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.marathi.vedcalendar.util.FeatureFlags
import com.marathi.vedcalendar.util.LanguageManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Proxy

class LanguageOnboardingTest {

    private lateinit var prefsStore: MutableMap<String, MutableMap<String, Any?>>

    @Before
    fun setUp() {
        LanguageManager.resetForTest()
        FeatureFlags.resetForTest()
        prefsStore = mutableMapOf()
    }

    @After
    fun tearDown() {
        FeatureFlags.resetForTest()
        LanguageManager.resetForTest()
    }

    @Test
    fun onboardingDialog_forceEnglishUi_alwaysUsesPureEnglishStringsEvenIfLocalizedIsMarathi() {
        val resolved = LanguageDialogConfig.resolveStrings(
            forceEnglishUi = true,
            localizedTitle = "तुमची भाषा निवडा",
            localizedSubtitle = "मराठी सबटायटल",
            localizedContinue = "पुढे जा"
        )

        assertEquals(LanguageDialogConfig.ONBOARDING_TITLE_EN, resolved.title)
        assertEquals(LanguageDialogConfig.ONBOARDING_SUBTITLE_EN, resolved.subtitle)
        assertEquals(LanguageDialogConfig.ONBOARDING_CONTINUE_EN, resolved.continueLabel)
    }

    @Test
    fun settingsDialog_forceEnglishUiFalse_usesLocalizedStrings() {
        val resolved = LanguageDialogConfig.resolveStrings(
            forceEnglishUi = false,
            localizedTitle = "तुमची भाषा निवडा",
            localizedSubtitle = "Select your preferred language",
            localizedContinue = "पुढे जा"
        )

        assertEquals("तुमची भाषा निवडा", resolved.title)
        assertEquals("Select your preferred language", resolved.subtitle)
        assertEquals("पुढे जा", resolved.continueLabel)
    }

    @Test
    fun orderedOptions_supportsMarathiEnglishAndHindi() {
        val options = LanguageDialogConfig.getOrderedOptions(isEnglishEnabled = true, isHindiEnabled = true)
        assertEquals(3, options.size)
        assertEquals(LanguageManager.LANG_MARATHI, options[0].langCode)
        assertEquals("मराठी (Marathi)", options[0].title)
        assertEquals(LanguageManager.LANG_ENGLISH, options[1].langCode)
        assertEquals("English", options[1].title)
        assertEquals(LanguageManager.LANG_HINDI, options[2].langCode)
        assertEquals("हिन्दी (Hindi)", options[2].title)

        val disabledOptions = LanguageDialogConfig.getOrderedOptions(isEnglishEnabled = false, isHindiEnabled = false)
        assertEquals(1, disabledOptions.size)
        assertEquals(LanguageManager.LANG_MARATHI, disabledOptions[0].langCode)
    }

    @Test
    fun featureFlags_englishLanguageFlagPersistsAndUpdatesReactiveState() {
        val ctx = createMockPrefsContext(prefsStore)
        assertTrue(FeatureFlags.isEnglishLanguageEnabled(ctx))

        FeatureFlags.setEnglishLanguageEnabled(ctx, false)
        assertFalse(FeatureFlags.isEnglishLanguageEnabled)
        assertFalse(FeatureFlags.isEnglishLanguageEnabled(ctx))

        FeatureFlags.setEnglishLanguageEnabled(ctx, true)
        assertTrue(FeatureFlags.isEnglishLanguageEnabled)
        assertTrue(FeatureFlags.isEnglishLanguageEnabled(ctx))
    }

    @Test
    fun freshInstall_hasNoChosenLanguageAndDefaultsUiToEnglish() {
        val ctx = createMockPrefsContext(prefsStore)

        assertFalse(LanguageManager.hasChosenLanguage(ctx))
        assertEquals(LanguageManager.LANG_ENGLISH, LanguageManager.getEffectiveUiLanguage(ctx))
        assertEquals(LanguageManager.LANG_ENGLISH, LanguageManager.getSelectedLanguage(ctx))
    }

    @Test
    fun legacyExistingUser_withLocalDataVersion_preservesMarathiAsChosen() {
        prefsStore["calendar_sync_prefs"] = mutableMapOf("pref_local_data_version" to 5)
        val ctx = createMockPrefsContext(prefsStore)

        assertTrue(LanguageManager.hasChosenLanguage(ctx))
        assertEquals(LanguageManager.LANG_MARATHI, LanguageManager.getEffectiveUiLanguage(ctx))
        assertEquals(LanguageManager.LANG_MARATHI, LanguageManager.getSelectedLanguage(ctx))
    }

    @Test
    fun userChoosingEnglishHindiOrMarathi_persistsChoiceAndUpdatesReactiveState() {
        val ctx = createMockPrefsContext(prefsStore)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_ENGLISH, markChosen = true)
        assertTrue(LanguageManager.hasChosenLanguage(ctx))
        assertEquals(LanguageManager.LANG_ENGLISH, LanguageManager.currentLangState)
        assertFalse(LanguageManager.useDevanagariDigits())

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_HINDI, markChosen = true)
        assertEquals(LanguageManager.LANG_HINDI, LanguageManager.currentLangState)
        assertTrue(LanguageManager.useDevanagariDigits())

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_MARATHI, markChosen = true)
        assertEquals(LanguageManager.LANG_MARATHI, LanguageManager.currentLangState)
        assertTrue(LanguageManager.useDevanagariDigits())
    }

    @Test
    fun disabledLanguageFallbackCheck_detectsDisabledHindiOrEnglish() {
        var isEnglishEnabled = true
        var isHindiEnabled = false
        var activeLang = LanguageManager.LANG_HINDI

        val isCurrentDisabled = (!isEnglishEnabled && activeLang == LanguageManager.LANG_ENGLISH) ||
                (!isHindiEnabled && activeLang == LanguageManager.LANG_HINDI)

        assertTrue(isCurrentDisabled)
    }

    @Test
    fun getLocale_andSwitchingDirections_updateDefaultLocaleConsistently() {
        val ctx = createMockPrefsContext(prefsStore)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_ENGLISH, markChosen = true)
        assertEquals("en", java.util.Locale.getDefault().language)
        assertEquals(LanguageManager.LANG_ENGLISH, LanguageManager.currentLangState)
        assertEquals("en", LanguageManager.getLocale(LanguageManager.LANG_ENGLISH).language)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_MARATHI, markChosen = true)
        assertEquals("mr", java.util.Locale.getDefault().language)
        assertEquals(LanguageManager.LANG_MARATHI, LanguageManager.currentLangState)
        assertEquals("mr", LanguageManager.getLocale(LanguageManager.LANG_MARATHI).language)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_ENGLISH, markChosen = true)
        assertEquals("en", java.util.Locale.getDefault().language)
        assertEquals(LanguageManager.LANG_ENGLISH, LanguageManager.currentLangState)
    }

    companion object {
        fun createMockPrefsContext(
            store: MutableMap<String, MutableMap<String, Any?>>
        ): Context {
            return object : ContextWrapper(null) {
                override fun getSharedPreferences(name: String, mode: Int): SharedPreferences {
                    val map = store.getOrPut(name) { mutableMapOf() }
                    return createMockSharedPreferences(map)
                }

                override fun getApplicationContext(): Context = this
            }
        }

        private fun createMockSharedPreferences(map: MutableMap<String, Any?>): SharedPreferences {
            return Proxy.newProxyInstance(
                SharedPreferences::class.java.classLoader,
                arrayOf(SharedPreferences::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "getString" -> map[args[0] as String] as? String ?: args[1] as? String
                    "getInt" -> (map[args[0] as String] as? Int) ?: (args[1] as Int)
                    "getBoolean" -> (map[args[0] as String] as? Boolean) ?: (args[1] as Boolean)
                    "getLong" -> (map[args[0] as String] as? Long) ?: (args[1] as Long)
                    "contains" -> map.containsKey(args[0] as String)
                    "edit" -> createMockEditor(map)
                    else -> defaultValue(method.returnType)
                }
            } as SharedPreferences
        }

        private fun createMockEditor(map: MutableMap<String, Any?>): SharedPreferences.Editor {
            lateinit var editor: SharedPreferences.Editor
            editor = Proxy.newProxyInstance(
                SharedPreferences.Editor::class.java.classLoader,
                arrayOf(SharedPreferences.Editor::class.java)
            ) { _, method, args ->
                when (method.name) {
                    "putString" -> {
                        map[args[0] as String] = args[1]
                        editor
                    }
                    "putInt" -> {
                        map[args[0] as String] = args[1]
                        editor
                    }
                    "putBoolean" -> {
                        map[args[0] as String] = args[1]
                        editor
                    }
                    "remove" -> {
                        map.remove(args[0] as String)
                        editor
                    }
                    "clear" -> {
                        map.clear()
                        editor
                    }
                    "apply" -> Unit
                    "commit" -> true
                    else -> editor
                }
            } as SharedPreferences.Editor
            return editor
        }

        private fun defaultValue(returnType: Class<*>): Any? = when (returnType) {
            Boolean::class.javaPrimitiveType -> false
            Int::class.javaPrimitiveType -> 0
            Long::class.javaPrimitiveType -> 0L
            Float::class.javaPrimitiveType -> 0f
            else -> null
        }
    }
}
