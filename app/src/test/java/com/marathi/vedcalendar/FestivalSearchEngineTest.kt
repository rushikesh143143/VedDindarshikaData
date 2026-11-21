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
}
