package com.marathi.vedcalendar.ui.components

import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource
import com.marathi.vedcalendar.ui.sync.LanguageOnboardingTest
import com.marathi.vedcalendar.util.LanguageManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LocalizedDialogsAndMonthsTest {

    private lateinit var prefsStore: MutableMap<String, MutableMap<String, Any?>>

    @Before
    fun setUp() {
        LanguageManager.resetForTest()
        GoldSilverRateDataSource.clearCache()
        prefsStore = mutableMapOf()
    }

    @After
    fun tearDown() {
        GoldSilverRateDataSource.clearCache()
        LanguageManager.resetForTest()
    }

    @Test
    fun monthNamesList_followsActiveLanguageForMonthPickerAndDayDetail() {
        val ctx = LanguageOnboardingTest.createMockPrefsContext(prefsStore)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_ENGLISH, markChosen = true)
        val enMonths = CalendarLocalDataSource.getMonthNamesList()
        assertEquals(12, enMonths.size)
        assertEquals("January", enMonths[0])
        assertEquals("December", enMonths[11])
        assertEquals("March", CalendarLocalDataSource.getMonthName(3))

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_MARATHI, markChosen = true)
        val mrMonths = CalendarLocalDataSource.getMonthNamesList()
        assertEquals(12, mrMonths.size)
        assertEquals("जानेवारी", mrMonths[0])
        assertEquals("डिसेंबर", mrMonths[11])
        assertEquals("मार्च", CalendarLocalDataSource.getMonthName(3))
    }

    @Test
    fun goldSilverRates_andCityLocalization_followActiveLanguage() {
        val ctx = LanguageOnboardingTest.createMockPrefsContext(prefsStore)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_ENGLISH, markChosen = true)
        val enRates = GoldSilverRateDataSource.getRates(ctx)
        assertEquals("Mumbai / Pune", enRates.city)
        assertEquals("Pune", GoldSilverRateDataSource.localizeCityName("पुणे", isEnglish = true))
        assertTrue(enRates.gold24k.all { it !in '०'..'९' })

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_MARATHI, markChosen = true)
        val mrRates = GoldSilverRateDataSource.getRates(ctx)
        assertEquals("मुंबई / पुणे", mrRates.city)
        assertEquals("पुणे", GoldSilverRateDataSource.localizeCityName("Pune", isEnglish = false))
        assertTrue(mrRates.gold24k.any { it in '०'..'९' })
    }
}
