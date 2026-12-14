package com.marathi.vedcalendar

import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.util.FestivalSearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FestivalSearchEngineTest {

    private val sampleDays = listOf(
        CalendarDay(
            date = "2026-03-20",
            day = 20,
            month = 3,
            year = 2026,
            dayOfWeek = "शुक्रवार",
            festival1 = "गुढीपाडवा (मराठी नूतन वर्ष)"
        ),
        CalendarDay(
            date = "2026-09-14",
            day = 14,
            month = 9,
            year = 2026,
            dayOfWeek = "सोमवार",
            festival1 = "श्री गणेश चतुर्थी (गणेशोत्सव प्रारंभ)"
        ),
        CalendarDay(
            date = "2026-11-08",
            day = 8,
            month = 11,
            year = 2026,
            dayOfWeek = "रविवार",
            festival1 = "लक्ष्मीपूजन (दिवाळी)",
            festival2 = "नरक चतुर्दशी"
        ),
        CalendarDay(
            date = "2026-11-10",
            day = 10,
            month = 11,
            year = 2026,
            dayOfWeek = "मंगळवार",
            festival1 = "दिवाळी पाडवा / बलिप्रतिपदा"
        ),
        CalendarDay(
            date = "2026-11-20",
            day = 20,
            month = 11,
            year = 2026,
            dayOfWeek = "शुक्रवार",
            festival1 = "प्रबोधिनी कार्तिकी एकादशी"
        ),
        CalendarDay(
            date = "2026-11-28",
            day = 28,
            month = 11,
            year = 2026,
            dayOfWeek = "शनिवार",
            festival1 = "संकष्टी चतुर्थी"
        )
    )

    @Test
    fun testEnglishQueryDiwali() {
        val results = FestivalSearchEngine.searchDays(
            rawQuery = "diwali",
            allDays = sampleDays,
            todayDateStr = "2026-01-01"
        )
        assertTrue(results.isNotEmpty())
        assertTrue(results.any { it.safeFestivals.any { f -> f.contains("दिवाळी") } })
    }

    @Test
    fun testConversationalVoiceQueryDiwaliKadhiAahePudhchi() {
        val results = FestivalSearchEngine.searchDays(
            rawQuery = "diwali kadhi aahe pudhchi",
            allDays = sampleDays,
            todayDateStr = "2026-06-01"
        )
        assertTrue(results.isNotEmpty())
        assertEquals("2026-11-08", results.first().date)
    }

    @Test
    fun testEnglishQueryGanpati() {
        val results = FestivalSearchEngine.searchDays(
            rawQuery = "ganpati",
            allDays = sampleDays,
            todayDateStr = "2026-01-01"
        )
        assertTrue(results.isNotEmpty())
        assertTrue(results.any { it.safeFestivals.any { f -> f.contains("गणेश") || f.contains("गणपती") } })
    }

    @Test
    fun testMarathiVoiceQueryPudhchiEkadashiKadhiAahe() {
        val results = FestivalSearchEngine.searchDays(
            rawQuery = "पुढची एकादशी कधी आहे",
            allDays = sampleDays,
            todayDateStr = "2026-10-01"
        )
        assertTrue(results.isNotEmpty())
        assertEquals("2026-11-20", results.first().date)
    }

    @Test
    fun testGudiPadwa() {
        val results = FestivalSearchEngine.searchDays(
            rawQuery = "gudi padwa",
            allDays = sampleDays,
            todayDateStr = "2026-01-01"
        )
        assertTrue(results.isNotEmpty())
        assertEquals("2026-03-20", results.first().date)
    }

    @Test
    fun testLivePrefixMatchDiwAndGanp() {
        val diwResults = FestivalSearchEngine.searchDays(
            rawQuery = "diw",
            allDays = sampleDays,
            todayDateStr = "2026-01-01"
        )
        assertTrue(diwResults.any { it.date == "2026-11-08" })

        val ganpResults = FestivalSearchEngine.searchDays(
            rawQuery = "ganp",
            allDays = sampleDays,
            todayDateStr = "2026-01-01"
        )
        assertTrue(ganpResults.any { it.date == "2026-09-14" })
    }

    @Test
    fun testMultiWordRankingPrioritizesExactAllWordsMatch() {
        val daysWithMultipleEkadashi = sampleDays + listOf(
            CalendarDay(
                date = "2026-07-25",
                day = 25,
                month = 7,
                year = 2026,
                dayOfWeek = "शनिवार",
                festival1 = "आषाढी एकादशी",
                isEkadashi = true
            )
        )
        val results = FestivalSearchEngine.searchDays(
            rawQuery = "आषाढी एकादशी",
            allDays = daysWithMultipleEkadashi,
            todayDateStr = "2026-01-01"
        )
        assertTrue(results.isNotEmpty())
        assertEquals("2026-07-25", results.first().date)
    }

    @Test
    fun testFilterAndSearchUpcomingAndFlags() {
        val flagDays = listOf(
            CalendarDay(date = "2026-03-20", day = 20, month = 3, year = 2026, festival1 = "गुढीपाडवा"),
            CalendarDay(date = "2026-11-20", day = 20, month = 11, year = 2026, festival1 = "कार्तिकी एकादशी", isEkadashi = true),
            CalendarDay(date = "2027-01-10", day = 10, month = 1, year = 2027, festival1 = "संकष्टी चतुर्थी", isSankashti = true)
        )
        val upcoming = FestivalSearchEngine.filterAndSearch(
            rawQuery = "",
            allDays = flagDays,
            todayDateStr = "2026-11-01",
            filterType = FestivalSearchEngine.SearchFilterType.UPCOMING
        )
        assertEquals(listOf("2026-11-20", "2027-01-10"), upcoming.map { it.date })

        val ekadashiOnly = FestivalSearchEngine.filterAndSearch(
            rawQuery = "",
            allDays = flagDays,
            todayDateStr = "2026-01-01",
            filterType = FestivalSearchEngine.SearchFilterType.EKADASHI
        )
        assertEquals(listOf("2026-11-20"), ekadashiOnly.map { it.date })

        val year2027Only = FestivalSearchEngine.filterAndSearch(
            rawQuery = "",
            allDays = flagDays,
            todayDateStr = "2026-01-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL,
            selectedYear = 2027
        )
        assertEquals(listOf("2027-01-10"), year2027Only.map { it.date })
    }

    @Test
    fun testComputeRelativeDayInfoAndHighlights() {
        val today = FestivalSearchEngine.computeRelativeDayInfo("2026-12-04", "2026-12-04")
        assertEquals(FestivalSearchEngine.RelativeDayKind.TODAY, today?.kind)

        val tomorrow = FestivalSearchEngine.computeRelativeDayInfo("2026-12-05", "2026-12-04")
        assertEquals(FestivalSearchEngine.RelativeDayKind.TOMORROW, tomorrow?.kind)

        val inFiveDays = FestivalSearchEngine.computeRelativeDayInfo("2026-12-09", "2026-12-04")
        assertEquals(FestivalSearchEngine.RelativeDayKind.UPCOMING_DAYS, inFiveDays?.kind)
        assertEquals(5, inFiveDays?.daysDiff)

        val past = FestivalSearchEngine.computeRelativeDayInfo("2026-12-01", "2026-12-04")
        assertEquals(FestivalSearchEngine.RelativeDayKind.PAST, past?.kind)

        val targets = FestivalSearchEngine.resolveHighlightTargets("diw")
        assertTrue(targets.contains("दिवाळी"))
    }

    @Test
    fun testNaturalLanguageTemporalParsingMonthYearWeekdayRelative() {
        val nlpDays = sampleDays + listOf(
            CalendarDay(
                date = "2026-12-04",
                day = 4,
                month = 12,
                year = 2026,
                dayOfWeek = "शुक्रवार",
                dayOfWeekIndex = 6,
                tithi = "मार्गशीर्ष कृ. ११",
                festival1 = "उत्पत्ती एकादशी",
                isEkadashi = true
            ),
            CalendarDay(
                date = "2026-12-05",
                day = 5,
                month = 12,
                year = 2026,
                dayOfWeek = "शनिवार",
                dayOfWeekIndex = 7,
                tithi = "मार्गशीर्ष कृ. १२"
            ),
            CalendarDay(
                date = "2026-12-06",
                day = 6,
                month = 12,
                year = 2026,
                dayOfWeek = "रविवार",
                dayOfWeekIndex = 1,
                tithi = "मार्गशीर्ष कृ. १३",
                festival1 = "प्रदोष"
            ),
            CalendarDay(
                date = "2027-01-12",
                day = 12,
                month = 1,
                year = 2027,
                dayOfWeek = "मंगळवार",
                dayOfWeekIndex = 3,
                tithi = "पौष कृ. ५",
                festival1 = "संकष्टी चतुर्थी",
                isSankashti = true
            ),
            CalendarDay(
                date = "2027-10-29",
                day = 29,
                month = 10,
                year = 2027,
                dayOfWeek = "शुक्रवार",
                dayOfWeekIndex = 6,
                tithi = "आश्विन अमावास्या",
                festival1 = "लक्ष्मीपूजन (दिवाळी)",
                isHoliday = true
            )
        )

        // १. "पुढच्या महिन्यात संकष्टी कधी आहे?" (today = 2026-12-04 -> Jan 2027)
        val nextMonthSankashti = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "पुढच्या महिन्यात संकष्टी कधी आहे?",
            allDays = nlpDays,
            todayDateStr = "2026-12-04",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals(listOf("2027-01-12"), nextMonthSankashti.days.map { it.date })

        // २. "डिसेंबर मधल्या एकादशी"
        val decEkadashi = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "डिसेंबर मधल्या एकादशी",
            allDays = nlpDays,
            todayDateStr = "2026-12-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals(listOf("2026-12-04"), decEkadashi.days.map { it.date })

        // ३. "या महिन्यातले सण"
        val thisMonthFestivals = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "या महिन्यातले सण",
            allDays = nlpDays,
            todayDateStr = "2026-12-04",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals(listOf("2026-12-04", "2026-12-06"), thisMonthFestivals.days.map { it.date })

        // ४. "२०२७ मधली दिवाळी"
        val diwali2027 = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "२०२७ मधली दिवाळी",
            allDays = nlpDays,
            todayDateStr = "2026-12-04",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals(listOf("2027-10-29"), diwali2027.days.map { it.date })

        // ५. "या रविवारी काय आहे?"
        val sundayResult = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "या रविवारी काय आहे?",
            allDays = nlpDays,
            todayDateStr = "2026-12-04",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals("2026-12-06", sundayResult.days.first().date)

        // ६. "उद्या"
        val tomorrowResult = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "उद्या",
            allDays = nlpDays,
            todayDateStr = "2026-12-04",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals(listOf("2026-12-05"), tomorrowResult.days.map { it.date })
        assertTrue(tomorrowResult.smartAnswer?.headline?.contains("६ डिसेंबर") == false)
        assertTrue(tomorrowResult.smartAnswer?.headline?.contains("५ डिसेंबर") == true)
    }

    @Test
    fun testFuzzySpellingCorrectionAndDidYouMean() {
        val fuzzyDays = sampleDays + listOf(
            CalendarDay(
                date = "2026-02-15",
                day = 15,
                month = 2,
                year = 2026,
                dayOfWeek = "रविवार",
                festival1 = "महाशिवरात्री"
            )
        )

        val deevali = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "deevali",
            allDays = fuzzyDays,
            todayDateStr = "2026-01-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals("दिवाळी", deevali.didYouMeanMarathi)
        assertTrue(deevali.days.any { it.date == "2026-11-08" })

        val ganpti = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "ganpti",
            allDays = fuzzyDays,
            todayDateStr = "2026-01-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals("गणपती", ganpti.didYouMeanMarathi)
        assertTrue(ganpti.days.any { it.date == "2026-09-14" })

        val ekadshi = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "ekadshi",
            allDays = fuzzyDays,
            todayDateStr = "2026-01-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals("एकादशी", ekadshi.didYouMeanMarathi)
        assertTrue(ekadshi.days.any { it.date == "2026-11-20" })

        val sankasti = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "sankasti",
            allDays = fuzzyDays,
            todayDateStr = "2026-01-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals("संकष्टी", sankasti.didYouMeanMarathi)
        assertTrue(sankasti.days.any { it.date == "2026-11-28" })

        val shivratri = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "mahashivrtri",
            allDays = fuzzyDays,
            todayDateStr = "2026-01-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals("महाशिवरात्री", shivratri.didYouMeanMarathi)
        assertTrue(shivratri.days.any { it.date == "2026-02-15" })

        val gudipadava = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "gudipadava",
            allDays = fuzzyDays,
            todayDateStr = "2026-01-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals("गुढीपाडवा", gudipadava.didYouMeanMarathi)
        assertTrue(gudipadava.days.any { it.date == "2026-03-20" })
    }

    @Test
    fun testSemanticIntentDeityAndSmartAnswer() {
        val semanticDays = sampleDays + listOf(
            CalendarDay(
                date = "2026-07-25",
                day = 25,
                month = 7,
                year = 2026,
                dayOfWeek = "शनिवार",
                tithi = "आषाढ शु. ११",
                festival1 = "आषाढी एकादशी",
                isEkadashi = true
            ),
            CalendarDay(
                date = "2026-11-06",
                day = 6,
                month = 11,
                year = 2026,
                dayOfWeek = "शुक्रवार",
                tithi = "आश्विन कृ. १३",
                festival1 = "धनत्रयोदशी"
            ),
            CalendarDay(
                date = "2026-08-28",
                day = 28,
                month = 8,
                year = 2026,
                dayOfWeek = "शुक्रवार",
                tithi = "श्रावण पौर्णिमा",
                festival1 = "रक्षाबंधन"
            )
        )

        // उपवास -> एकादशी / संकष्टी
        val upvas = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "उपवास",
            allDays = semanticDays,
            todayDateStr = "2026-07-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertTrue(upvas.days.any { it.date == "2026-07-25" })
        assertTrue(upvas.days.any { it.date == "2026-11-28" })
        assertTrue(upvas.smartAnswer?.headline?.contains("आषाढी एकादशी") == true)
        assertTrue(upvas.smartAnswer?.spokenText?.contains("२५ जुलै २०२६") == true)

        // सोने खरेदी -> धनत्रयोदशी / गुढीपाडवा
        val gold = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "सोने खरेदी",
            allDays = semanticDays,
            todayDateStr = "2026-07-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertEquals("2026-11-06", gold.days.first().date)

        // बहीण भाऊ -> रक्षाबंधन / भाऊबीज
        val siblings = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "बहीण भाऊ",
            allDays = semanticDays,
            todayDateStr = "2026-07-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertTrue(siblings.days.any { it.date == "2026-08-28" })

        // विठ्ठल -> आषाढी / कार्तिकी एकादशी
        val vitthal = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "विठ्ठल",
            allDays = semanticDays,
            todayDateStr = "2026-07-01",
            filterType = FestivalSearchEngine.SearchFilterType.ALL
        )
        assertTrue(vitthal.days.any { it.date == "2026-07-25" })
        assertTrue(vitthal.days.any { it.date == "2026-11-20" })
    }

    @Test
    fun testDiwaliSynonymsAndMarathiLaLaNormalization() {
        val real2027LikeDays = listOf(
            CalendarDay(date = "2027-03-22", day = 22, month = 3, year = 2027, festival1 = "होलिका दहन", festival2 = "होळी"),
            CalendarDay(date = "2027-04-07", day = 7, month = 4, year = 2027, festival1 = "गुढीपाडवा चैत्र मासारंभ"),
            CalendarDay(date = "2027-08-17", day = 17, month = 8, year = 2027, festival1 = "नारळी पौर्णिमा", isPurnima = true),
            CalendarDay(date = "2027-08-25", day = 25, month = 8, year = 2027, festival1 = "श्रीकृष्ण जयंती (गोकुळाष्टमी)"),
            CalendarDay(date = "2027-10-10", day = 10, month = 10, year = 2027, festival1 = "दसरा"),
            CalendarDay(date = "2027-10-29", day = 29, month = 10, year = 2027, festival2 = "लक्ष्मीपूजन सायं. ०६.०५ ते रात्रौ ०८.३६"),
            CalendarDay(date = "2027-10-30", day = 30, month = 10, year = 2027, festival2 = "दीपावली पाडवा"),
            CalendarDay(date = "2027-11-11", day = 11, month = 11, year = 2027, festival1 = "तुळशी विवाह"),
            CalendarDay(date = "2027-11-13", day = 13, month = 11, year = 2027, festival1 = "देव दीपावली")
        )

        // १. "दिवाळी कधी आहे" -> २०२७ मध्ये फक्त दीपावली/लक्ष्मीपूजन असले तरी सर्व दिवाळी दिवस मिळाले पाहिजेत (गुढीपाडवा नाही!)
        val diwaliResult = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "दिवाळी कधी आहे",
            allDays = real2027LikeDays,
            todayDateStr = "2026-12-05",
            filterType = FestivalSearchEngine.SearchFilterType.UPCOMING
        )
        assertTrue(diwaliResult.days.any { it.date == "2027-10-29" })
        assertTrue(diwaliResult.days.any { it.date == "2027-10-30" })
        assertTrue(diwaliResult.days.any { it.date == "2027-11-13" })
        assertTrue(diwaliResult.days.none { it.date == "2027-04-07" })

        // २. "दिवाली" (ल vs ळ)
        val diwaliLa = FestivalSearchEngine.searchDays("दिवाली", real2027LikeDays, "2026-12-05")
        assertTrue(diwaliLa.any { it.date == "2027-10-30" })

        // ३. "नारली", "गोकुलाष्टमी", "तुलसीविवाह" (ल/ळ, श/स, स्पेस)
        assertTrue(FestivalSearchEngine.searchDays("नारली", real2027LikeDays, "2026-12-05").any { it.date == "2027-08-17" })
        assertTrue(FestivalSearchEngine.searchDays("गोकुलाष्टमी", real2027LikeDays, "2026-12-05").any { it.date == "2027-08-25" })
        assertTrue(FestivalSearchEngine.searchDays("तुलसीविवाह", real2027LikeDays, "2026-12-05").any { it.date == "2027-11-11" })

        // ४. "शिमगा" -> होळी, "विजयादशमी" -> दसरा
        assertTrue(FestivalSearchEngine.searchDays("शिमगा", real2027LikeDays, "2026-12-05").any { it.date == "2027-03-22" })
        assertTrue(FestivalSearchEngine.searchDays("विजयादशमी", real2027LikeDays, "2026-12-05").any { it.date == "2027-10-10" })
    }

    @Test
    fun testEnglishFilterChipsWorkWithTranslatedEnglishDays() {
        val englishDays = listOf(
            CalendarDay(
                date = "2026-12-20",
                day = 20,
                month = 12,
                year = 2026,
                dayOfWeek = "Sunday",
                festival1 = "Mokshada Ekadashi",
                isEkadashi = true
            ),
            CalendarDay(
                date = "2026-12-27",
                day = 27,
                month = 12,
                year = 2026,
                dayOfWeek = "Sunday",
                festival1 = "Sankashti Chaturthi"
            ),
            CalendarDay(
                date = "2026-12-23",
                day = 23,
                month = 12,
                year = 2026,
                dayOfWeek = "Wednesday",
                festival1 = "Margashirsha Purnima"
            ),
            CalendarDay(
                date = "2026-12-09",
                day = 9,
                month = 12,
                year = 2026,
                dayOfWeek = "Wednesday",
                festival1 = "Amavasya"
            ),
            CalendarDay(
                date = "2026-12-16",
                day = 16,
                month = 12,
                year = 2026,
                dayOfWeek = "Wednesday",
                festival1 = "Shubh Diwas",
                isShubhDiwas = true
            )
        )

        val ekadashi = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "",
            allDays = englishDays,
            todayDateStr = "2026-12-01",
            filterType = FestivalSearchEngine.SearchFilterType.EKADASHI
        )
        assertEquals(listOf("2026-12-20"), ekadashi.days.map { it.date })

        val sankashti = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "",
            allDays = englishDays,
            todayDateStr = "2026-12-01",
            filterType = FestivalSearchEngine.SearchFilterType.SANKASHTI
        )
        assertEquals(listOf("2026-12-27"), sankashti.days.map { it.date })

        val pournima = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "",
            allDays = englishDays,
            todayDateStr = "2026-12-01",
            filterType = FestivalSearchEngine.SearchFilterType.POURNIMA
        )
        assertEquals(listOf("2026-12-23"), pournima.days.map { it.date })

        val amavasya = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "",
            allDays = englishDays,
            todayDateStr = "2026-12-01",
            filterType = FestivalSearchEngine.SearchFilterType.AMAVASYA
        )
        assertEquals(listOf("2026-12-09"), amavasya.days.map { it.date })

        val shubh = FestivalSearchEngine.analyzeAndSearch(
            rawQuery = "",
            allDays = englishDays,
            todayDateStr = "2026-12-01",
            filterType = FestivalSearchEngine.SearchFilterType.SHUBH_DIVAS
        )
        assertEquals(listOf("2026-12-16"), shubh.days.map { it.date })
    }
}
