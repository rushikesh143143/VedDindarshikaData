package com.marathi.vedcalendar

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.marathi.vedcalendar.domain.model.CalendarDay
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class ExampleUnitTest {
    private val gson = Gson()

    @Test
    fun testCalendarData2027_JanuaryAuthentic() {
        val file = File("src/main/assets/calendar_data_2027.json")
        assertTrue("calendar_data_2027.json should exist", file.exists())

        val type = object : TypeToken<List<CalendarDay>>() {}.type
        val days: List<CalendarDay> = gson.fromJson(file.readText(), type)
        assertEquals(365, days.size)

        val janDays = days.filter { it.month == 1 }
        assertEquals(31, janDays.size)

        // Day 1
        val day1 = janDays[0]
        assertEquals("2027-01-01", day1.date)
        assertEquals("शुक्रवार", day1.dayOfWeek)
        assertEquals("मार्गशीर्ष कृ. ९", day1.tithi)
        assertEquals("नूतन वर्षाभिनंदन", day1.festival1)
        assertTrue(day1.isShubhDiwas)

        // Day 7 Amavasya
        val day7 = janDays[6]
        assertEquals("2027-01-07", day7.date)
        assertEquals("दर्श वेळा अमावास्या", day7.festival1)
        assertTrue(day7.isAmavasya)

        // Day 11 Vinayak Chaturthi (isSankashti must be FALSE, hasChaturthi must be FALSE)
        val day11 = janDays[10]
        assertEquals("2027-01-11", day11.date)
        assertEquals("विनायक चतुर्थी", day11.festival1)
        assertFalse(day11.isSankashti)
        assertFalse(day11.hasChaturthi)

        // Day 15 Makar Sankranti
        val day15 = janDays[14]
        assertEquals("2027-01-15", day15.date)
        assertEquals("मकर संक्रांती", day15.festival1)
        assertTrue(day15.isHoliday)

        // Day 22 Shakambhari Pournima
        val day22 = janDays[21]
        assertEquals("2027-01-22", day22.date)
        assertTrue(day22.hasPurnima)

        // Day 25 Sankashti Chaturthi (isSankashti must be TRUE, hasChaturthi must be TRUE)
        val day25 = janDays[24]
        assertEquals("2027-01-25", day25.date)
        assertTrue(day25.isSankashti)
        assertTrue(day25.hasChaturthi)
        assertTrue(day25.festival1?.contains("संकष्ट") == true)
    }

    @Test
    fun testCalendarData2026_ParsesWithoutError() {
        val file = File("src/main/assets/calendar_data_2026.json")
        assertTrue("calendar_data_2026.json should exist", file.exists())

        val type = object : TypeToken<List<CalendarDay>>() {}.type
        val days: List<CalendarDay> = gson.fromJson(file.readText(), type)
        assertEquals(365, days.size)
    }
}