package com.marathi.vedcalendar.util

import com.marathi.vedcalendar.domain.model.CalendarDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyNotificationContentBuilderTest {

    @Test
    fun slot8AmReturnsNullWhenNoFestivalsPresent() {
        val day = CalendarDay(
            date = "2026-12-07",
            day = 7,
            month = 12,
            festival1 = "",
            festival2 = "   ",
            festival8 = null
        )
        val built = DailyNotificationContentBuilder.build(
            slot = DailyNotificationManager.SLOT_8AM,
            todayDay = day,
            tomorrowDay = null
        )
        assertNull(built)
    }

    @Test
    fun slot8AmIncludesAllNonBlankFestivalsFromEightFields() {
        val day = CalendarDay(
            date = "2026-12-07",
            day = 7,
            month = 12,
            festival1 = "संकष्ट चतुर्थी",
            festival3 = "गीता जयंती",
            festival8 = "विवाह मुहूर्त"
        )
        val built = DailyNotificationContentBuilder.build(
            slot = DailyNotificationManager.SLOT_8AM,
            todayDay = day,
            tomorrowDay = null
        )
        assertNotNull(built)
        assertTrue(built!!.title.contains("आजचे सण व उत्सव"))
        assertTrue(built.expandedText.contains("संकष्ट चतुर्थी"))
        assertTrue(built.expandedText.contains("गीता जयंती"))
        assertTrue(built.expandedText.contains("विवाह मुहूर्त"))
    }

    @Test
    fun slot9AmFormatsDateHeaderClickPromptAndSkipsBlankFields() {
        val day = CalendarDay(
            date = "2026-12-07",
            day = 7,
            month = 12,
            tithi = "मार्गशीर्ष कृ. १३",
            nakshatra = "विशाखा",
            yoga = "",
            karana = "   ",
            rashi = "तूळ",
            sunrise = "०६:५४",
            sunset = "",
            moonrise = null
        )
        val built = DailyNotificationContentBuilder.build(
            slot = DailyNotificationManager.SLOT_9AM,
            todayDay = day,
            tomorrowDay = null
        )
        assertNotNull(built)
        assertEquals("📅 आजचे पंचांग • ७ डिसेंबर २०२६", built!!.title)
        assertTrue(built.summaryText.contains("क्लिक करा"))
        assertTrue(built.expandedText.contains("तिथी: मार्गशीर्ष कृ. १३"))
        assertTrue(built.expandedText.contains("नक्षत्र: विशाखा"))
        assertTrue(built.expandedText.contains("चंद्ररास: तूळ"))
        assertTrue(built.expandedText.contains("सूर्योदय: ०६:५४"))
        assertFalse(built.expandedText.contains("योग:"))
        assertFalse(built.expandedText.contains("करण:"))
        assertFalse(built.expandedText.contains("सूर्यास्त:"))
        assertFalse(built.expandedText.contains("चंद्रोदय:"))
    }

    @Test
    fun slot7AmHasMorningHeaderAndSuvichar() {
        val day = CalendarDay(
            date = "2026-12-07",
            day = 7,
            month = 12
        )
        val built = DailyNotificationContentBuilder.build(
            slot = DailyNotificationManager.SLOT_7AM,
            todayDay = day,
            tomorrowDay = null
        )
        assertNotNull(built)
        assertTrue(built!!.title.contains("शुभ प्रभात"))
        assertTrue(built.expandedText.contains("आजचा वार"))
    }

    @Test
    fun slot4PmReturnsNullWhenNoChaturthiOrEkadashiTomorrow() {
        val today = CalendarDay(date = "2026-12-07", day = 7, month = 12)
        val tomorrow = CalendarDay(date = "2026-12-08", day = 8, month = 12)
        val built = DailyNotificationContentBuilder.build(
            slot = DailyNotificationManager.SLOT_4PM,
            todayDay = today,
            tomorrowDay = tomorrow
        )
        assertNull(built)
    }

    @Test
    fun slot4PmReturnsNotificationWhenSankashtiTomorrow() {
        val today = CalendarDay(date = "2026-12-07", day = 7, month = 12)
        val tomorrow = CalendarDay(
            date = "2026-12-08",
            day = 8,
            month = 12,
            isSankashti = true,
            festival1 = "संकष्टी चतुर्थी"
        )
        val built = DailyNotificationContentBuilder.build(
            slot = DailyNotificationManager.SLOT_4PM,
            todayDay = today,
            tomorrowDay = tomorrow
        )
        assertNotNull(built)
        assertTrue(built!!.title.contains("संकष्टी चतुर्थी"))
    }

    @Test
    fun slot9PmReturnsNotificationWhenEkadashiTomorrow() {
        val today = CalendarDay(date = "2026-12-07", day = 7, month = 12)
        val tomorrow = CalendarDay(
            date = "2026-12-08",
            day = 8,
            month = 12,
            isEkadashi = true,
            festival1 = "मोक्षदा एकादशी"
        )
        val built = DailyNotificationContentBuilder.build(
            slot = DailyNotificationManager.SLOT_9PM,
            todayDay = today,
            tomorrowDay = tomorrow
        )
        assertNotNull(built)
        assertTrue(built!!.title.contains("मोक्षदा एकादशी"))
    }

    @Test
    fun slot10PmHasGoodNightHeaderAndDifferentDailyMessages() {
        val day1 = CalendarDay(date = "2026-12-07", day = 7, month = 12)
        val day2 = CalendarDay(date = "2026-12-08", day = 8, month = 12)

        val built1 = DailyNotificationContentBuilder.build(DailyNotificationManager.SLOT_10PM, day1, null)
        val built2 = DailyNotificationContentBuilder.build(DailyNotificationManager.SLOT_10PM, day2, null)

        assertNotNull(built1)
        assertNotNull(built2)
        assertTrue(built1!!.title.contains("शुभ रात्री"))
        assertNotEquals(built1.expandedText, built2!!.expandedText)
    }
}
