package com.marathi.vedcalendar.ui.components

import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource
import com.marathi.vedcalendar.domain.model.MonthCalendarData
import com.marathi.vedcalendar.ui.backpage.BackPageSection
import com.marathi.vedcalendar.ui.backpage.visibleBackPageSections
import com.marathi.vedcalendar.ui.sync.LanguageOnboardingTest
import com.marathi.vedcalendar.util.LanguageManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test
    fun weekdayRibbonLabels_useShortLettersAndThreeLetterUppercaseInEnglishOnly() {
        val ctx = LanguageOnboardingTest.createMockPrefsContext(prefsStore)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_ENGLISH, markChosen = true)
        assertEquals(listOf("S", "M", "T", "W", "T", "F", "S"), MonthCalendarData.DAY_SHORT_LABELS)
        assertEquals(
            listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"),
            MonthCalendarData.DAY_RIBBON_LABELS
        )

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_MARATHI, markChosen = true)
        assertEquals(listOf("र", "सो", "मं", "बु", "गु", "शु", "श"), MonthCalendarData.DAY_SHORT_LABELS)
        assertEquals(
            listOf("रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"),
            MonthCalendarData.DAY_RIBBON_LABELS
        )
    }

    @Test
    fun shakaBannerFormatting_splitsOnSecondLineInEnglishAndStaysSingleLineInMarathi() {
        assertEquals(
            "Kartik / Margashirsha\nShaka 1948",
            formatShakaSamvatForBanner("Kartik / Margashirsha Shaka 1948", isEnglish = true)
        )
        assertEquals(
            "Margashirsha\nShaka 1948",
            formatShakaSamvatForBanner("Margashirsha Shaka 1948", isEnglish = true)
        )
        assertEquals(
            "कार्तिक / मार्गशीर्ष शके १९४८",
            formatShakaSamvatForBanner("कार्तिक / मार्गशीर्ष शके १९४८", isEnglish = false)
        )
    }

    @Test
    fun backPageSections_hidesAartiInEnglishAndKeepsItInMarathi() {
        val englishSections = visibleBackPageSections(isGoldSilverEnabled = true, isEnglish = true)
        assertFalse(englishSections.contains(BackPageSection.AARTI_SANGRAH))
        assertTrue(englishSections.contains(BackPageSection.RASHI_BHAVISHYA))
        assertTrue(englishSections.contains(BackPageSection.GOLD_SILVER))

        val marathiSections = visibleBackPageSections(isGoldSilverEnabled = true, isEnglish = false)
        assertTrue(marathiSections.contains(BackPageSection.AARTI_SANGRAH))
    }

    @Test
    fun goldSilverRates_differAcrossAllDistrictCitiesInBothLanguages() {
        val ctx = LanguageOnboardingTest.createMockPrefsContext(prefsStore)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_ENGLISH, markChosen = true)
        val enCities = listOf("Mumbai / Pune", "Nagpur", "Nashik", "Kolhapur")
        val enGoldRates = enCities.map { GoldSilverRateDataSource.getRates(ctx, it).gold24k }.toSet()
        val enSilverRates = enCities.map { GoldSilverRateDataSource.getRates(ctx, it).silver1kg }.toSet()
        assertEquals(4, enGoldRates.size)
        assertEquals(4, enSilverRates.size)

        LanguageManager.setSelectedLanguage(ctx, LanguageManager.LANG_MARATHI, markChosen = true)
        val mrCities = listOf("मुंबई / पुणे", "नागपूर", "नाशिक", "कोल्हापूर")
        val mrGoldRates = mrCities.map { GoldSilverRateDataSource.getRates(ctx, it).gold24k }.toSet()
        val mrSilverRates = mrCities.map { GoldSilverRateDataSource.getRates(ctx, it).silver1kg }.toSet()
        assertEquals(4, mrGoldRates.size)
        assertEquals(4, mrSilverRates.size)
    }

    @Test
    fun allDefaultStringsArePresentInHindiStringsXmlAndValidated() {
        val defFile = java.io.File("src/main/res/values/strings.xml")
        val hiFile = java.io.File("src/main/res/values-hi/strings.xml")
        assertTrue(defFile.exists())
        assertTrue(hiFile.exists())

        val builder = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val defDoc = builder.parse(defFile)
        val hiDoc = builder.parse(hiFile)

        fun getMap(doc: org.w3c.dom.Document): Map<String, String> {
            val nodes = doc.getElementsByTagName("string")
            val map = mutableMapOf<String, String>()
            for (i in 0 until nodes.length) {
                val node = nodes.item(i)
                val name = node.attributes.getNamedItem("name")?.nodeValue
                if (name != null) {
                    map[name] = node.textContent
                }
            }
            return map
        }

        val defMap = getMap(defDoc)
        val hiMap = getMap(hiDoc)

        val missingKeys = defMap.keys.filter { !hiMap.containsKey(it) }
        assertTrue("Missing in values-hi/strings.xml: $missingKeys", missingKeys.isEmpty())

        val marathiWords = listOf(" आहे", " नाही", "दिनदर्शिका", "झाले", "करावे", "असेल", "झाला", " साठी", "वरून", " येथे", "काढा")
        val invalidEntries = hiMap.entries.filter { entry ->
            marathiWords.any { word -> entry.value.contains(word) }
        }
        assertTrue("Found untranslated Marathi words in values-hi/strings.xml: $invalidEntries", invalidEntries.isEmpty())
    }
}
