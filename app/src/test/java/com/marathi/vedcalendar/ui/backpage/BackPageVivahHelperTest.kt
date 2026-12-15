package com.marathi.vedcalendar.ui.backpage

import com.marathi.vedcalendar.data.datasource.VivahMuhurtaItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackPageVivahHelperTest {
    @Test
    fun vivahMuhurt_parsesMaxDateAndUpcomingDayCorrectly() {
        val nov2026 = VivahMuhurtaItem(
            month = "नोव्हेंबर २०२६",
            hinduMonth = "कार्तिक शके १९४८",
            datesDisplay = "१२, १८, १९, २०, २१, २२, २६",
            shubhTime = "१२:२०",
            nakshatras = "रोहिणी"
        )
        val dec2026 = VivahMuhurtaItem(
            month = "डिसेंबर २०२६",
            hinduMonth = "कार्तिक / मार्गशीर्ष शके १९४८",
            datesDisplay = "२, ३, ४, ६, १०, ११, १३",
            shubhTime = "११:५०",
            nakshatras = "हस्त"
        )
        val jan2027 = VivahMuhurtaItem(
            month = "जानेवारी २०२७",
            hinduMonth = "मार्गशीर्ष / पौष शके १९४८",
            datesDisplay = "२६, २७, २९",
            shubhTime = "१२:२०",
            nakshatras = "हस्त"
        )

        val todayInt = 20261203

        // November 2026 max date is 20261126 < 20261203 (past)
        assertEquals(20261126, getVivahMaxDateInt(nov2026, 2026))
        assertTrue(getVivahMaxDateInt(nov2026, 2026) < todayInt)
        assertNull(getVivahNextUpcomingDay(nov2026, 2026, todayInt))

        // December 2026 max date is 20261213 >= 20261203 (upcoming, next day is 3)
        assertEquals(20261213, getVivahMaxDateInt(dec2026, 2026))
        assertEquals(3, getVivahNextUpcomingDay(dec2026, 2026, todayInt))
        assertEquals(6, getVivahNextUpcomingDay(dec2026, 2026, 20261205))

        // January 2027 next day is 26
        assertEquals(20270129, getVivahMaxDateInt(jan2027, 2027))
        assertEquals(26, getVivahNextUpcomingDay(jan2027, 2027, todayInt))
    }

    @Test
    fun safeFormat_handlesMismatchedPlaceholdersWithoutCrashing() {
        val valid = safeFormat("Hello %1\$s (%2\$s)", "Aries", "2026")
        assertEquals("Hello Aries (2026)", valid)

        val broken = safeFormat("Broken %3\$s %s", "Aries")
        assertEquals("Aries", broken)
    }
}
