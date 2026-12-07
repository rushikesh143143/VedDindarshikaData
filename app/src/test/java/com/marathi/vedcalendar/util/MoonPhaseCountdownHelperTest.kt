package com.marathi.vedcalendar.util

import com.marathi.vedcalendar.domain.model.CalendarDay
import org.junit.Assert.assertEquals
import org.junit.Test

class MoonPhaseCountdownHelperTest {

    @Test
    fun returnsTodayPurnimaWhenFlagSet() {
        val day = CalendarDay(date = "2026-12-23", day = 23, month = 12, tithi = "मार्गशीर्ष पौर्णिमा", isPurnima = true)
        val result = MoonPhaseCountdownHelper.formatCountdown(day, "2026-12-23", "2027-01-07")
        assertEquals("आज पौर्णिमा", result)
    }

    @Test
    fun returnsTodayAmavasyaWhenFlagSet() {
        val day = CalendarDay(date = "2026-12-08", day = 8, month = 12, tithi = "कार्तिक अमावास्या", isAmavasya = true)
        val result = MoonPhaseCountdownHelper.formatCountdown(day, "2026-12-23", "2026-12-08")
        assertEquals("आज अमावास्या", result)
    }

    @Test
    fun picksCloserPurnimaFromDbDates() {
        val day = CalendarDay(date = "2026-12-18", day = 18, month = 12, tithi = "मार्गशीर्ष शु. दशमी")
        val result = MoonPhaseCountdownHelper.formatCountdown(day, "2026-12-23", "2027-01-07")
        assertEquals("पौर्णिमा ५ दिवस बाकी", result)
    }

    @Test
    fun picksCloserAmavasyaFromDbDates() {
        val day = CalendarDay(date = "2026-12-05", day = 5, month = 12, tithi = "कार्तिक कृ. द्वादशी")
        val result = MoonPhaseCountdownHelper.formatCountdown(day, "2026-12-23", "2026-12-08")
        assertEquals("अमावास्या ३ दिवस बाकी", result)
    }

    @Test
    fun fallsBackToTithiWhenDbDatesMissing() {
        val day = CalendarDay(date = "2027-12-28", day = 28, month = 12, tithi = "पौष कृ. द्वादशी")
        val result = MoonPhaseCountdownHelper.formatCountdown(day, null, null)
        assertEquals("अमावास्या ३ दिवस बाकी", result)
    }
}
