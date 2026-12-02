package com.marathi.vedcalendar

import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.domain.model.CalendarDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaceholderCalendarMonthTest {

    @Test
    fun emptyMonth2028January_generatesAll31NumberOnlyDaysAndCompleteMatrix() {
        val days = CalendarLocalDataSource.fillMissingMonthDays(2028, 1, emptyList())
        assertEquals(31, days.size)
        assertEquals((1..31).toList(), days.map { it.day })

        // 2028-01-01 is Saturday (dayOfWeekIndex = 7)
        val jan1 = days.first()
        assertEquals("2028-01-01", jan1.date)
        assertEquals(7, jan1.dayOfWeekIndex)
        assertEquals("शनिवार", jan1.dayOfWeek)
        assertFalse(jan1.isHoliday)
        assertEquals("", jan1.festival1)

        // 2028-01-02 is Sunday (dayOfWeekIndex = 1)
        val jan2 = days[1]
        assertEquals("2028-01-02", jan2.date)
        assertEquals(1, jan2.dayOfWeekIndex)
        assertEquals("रविवार", jan2.dayOfWeek)

        val matrix = CalendarLocalDataSource.buildKalnirnayMatrix(days)
        val matrixDays = matrix.flatten().filterNotNull()
        assertEquals(31, matrixDays.size)
        assertEquals((1..31).toSet(), matrixDays.map { it.day }.toSet())
    }

    @Test
    fun emptyMonth2028FebruaryLeapYear_generates29Days() {
        val days = CalendarLocalDataSource.fillMissingMonthDays(2028, 2, emptyList())
        assertEquals(29, days.size)
        assertEquals("2028-02-29", days.last().date)

        val matrix = CalendarLocalDataSource.buildKalnirnayMatrix(days)
        assertEquals(29, matrix.flatten().filterNotNull().size)
    }

    @Test
    fun partialMonth2028JanuaryWithOnlyJan1_preservesJan1AndFillsJan2To31() {
        val jan1Event = CalendarDay(
            date = "2028-01-01",
            day = 1,
            month = 1,
            year = 2028,
            dayOfWeek = "शनिवार",
            dayOfWeekIndex = 7,
            isHoliday = true,
            isShubhDiwas = true,
            tithi = "पौष शु. ४",
            festival1 = "🎉 २०२८ नववर्ष टेस्ट"
        )

        val days = CalendarLocalDataSource.fillMissingMonthDays(2028, 1, listOf(jan1Event))
        assertEquals(31, days.size)

        // Day 1 preserved
        assertEquals("🎉 २०२८ नववर्ष टेस्ट", days[0].festival1)
        assertTrue(days[0].isHoliday)
        assertTrue(days[0].isShubhDiwas)
        assertEquals("पौष शु. ४", days[0].tithi)

        // Days 2..31 are clean placeholders with no events/tithi/flags
        for (idx in 1 until days.size) {
            val d = days[idx]
            assertEquals(idx + 1, d.day)
            assertEquals("", d.festival1)
            assertEquals("", d.tithi)
            assertFalse(d.isHoliday)
            assertFalse(d.isShubhDiwas)
            assertFalse(d.isSankashti)
            assertFalse(d.isEkadashi)
            assertTrue(d.safeFestivals.isEmpty())
        }

        val matrix = CalendarLocalDataSource.buildKalnirnayMatrix(days)
        val matrixDays = matrix.flatten().filterNotNull()
        assertEquals(31, matrixDays.size)
        assertEquals("🎉 २०२८ नववर्ष टेस्ट", matrixDays.first { it.day == 1 }.festival1)
    }
}
