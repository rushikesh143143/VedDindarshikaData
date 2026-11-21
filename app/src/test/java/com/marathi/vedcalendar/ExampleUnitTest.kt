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
    fun testCalendarData2027_FebruaryAuthentic() {
        val file = File("src/main/assets/calendar_data_2027.json")
        val type = object : TypeToken<List<CalendarDay>>() {}.type
        val days: List<CalendarDay> = gson.fromJson(file.readText(), type)

        val febDays = days.filter { it.month == 2 }
        assertEquals(28, febDays.size)

        // Day 2 Shat-tila Ekadashi
        val day2 = febDays[1]
        assertEquals("2027-02-02", day2.date)
        assertTrue(day2.isEkadashi)

        // Day 6 Darsha Amavasya
        val day6 = febDays[5]
        assertEquals("2027-02-06", day6.date)
        assertTrue(day6.isAmavasya)

        // Day 10 Vinayak Chaturthi (isSankashti false)
        val day10 = febDays[9]
        assertEquals("2027-02-10", day10.date)
        assertFalse(day10.isSankashti)
        assertFalse(day10.hasChaturthi)

        // Day 19 Shivaji Maharaj Jayanti
        val day19 = febDays[18]
        assertEquals("2027-02-19", day19.date)
        assertTrue(day19.isHoliday)

        // Day 20 Pournima
        val day20 = febDays[19]
        assertEquals("2027-02-20", day20.date)
        assertTrue(day20.hasPurnima)

        // Day 24 Sankashti Chaturthi
        val day24 = febDays[23]
        assertEquals("2027-02-24", day24.date)
        assertTrue(day24.isSankashti)
        assertTrue(day24.hasChaturthi)
    }

    @Test
    fun testCalendarData2027_MarchAuthentic() {
        val file = File("src/main/assets/calendar_data_2027.json")
        val type = object : TypeToken<List<CalendarDay>>() {}.type
        val days: List<CalendarDay> = gson.fromJson(file.readText(), type)

        val marchDays = days.filter { it.month == 3 }
        assertEquals(31, marchDays.size)

        // Day 1
        val day1 = marchDays[0]
        assertEquals("2027-03-01", day1.date)
        assertEquals("सोमवार", day1.dayOfWeek)
        assertEquals("माघ कृ. ९", day1.tithi)
        assertEquals("श्री रामदास नवमी", day1.festival1)

        // Day 3 (tithi is माघ कृ. ११ but NOT Ekadashi day, flag/icon must be FALSE)
        val day3 = marchDays[2]
        assertEquals("2027-03-03", day3.date)
        assertEquals("माघ कृ. ११", day3.tithi)
        assertFalse(day3.isEkadashi)
        assertFalse(day3.hasEkadashi)

        // Day 4 Vijaya Ekadashi (authentic fasting day with flag)
        val day4 = marchDays[3]
        assertEquals("2027-03-04", day4.date)
        assertTrue(day4.isEkadashi)
        assertTrue(day4.hasEkadashi)
        assertTrue(day4.isShubhDiwas)

        // Day 6 Mahashivratri
        val day6 = marchDays[5]
        assertEquals("2027-03-06", day6.date)
        assertTrue(day6.festival1?.contains("महाशिवरात्री") == true)

        // Day 8 Somvati Amavasya
        val day8 = marchDays[7]
        assertEquals("2027-03-08", day8.date)
        assertTrue(day8.isAmavasya)

        // Day 10 Ramzan Id
        val day10 = marchDays[9]
        assertEquals("2027-03-10", day10.date)
        assertTrue(day10.isHoliday)

        // Day 12 Vinayak Chaturthi (isSankashti must be FALSE, hasChaturthi FALSE)
        val day12 = marchDays[11]
        assertEquals("2027-03-12", day12.date)
        assertEquals("विनायक चतुर्थी", day12.festival1)
        assertFalse(day12.isSankashti)
        assertFalse(day12.hasChaturthi)

        // Day 18 Amalaki Ekadashi
        val day18 = marchDays[17]
        assertEquals("2027-03-18", day18.date)
        assertTrue(day18.isEkadashi)
        assertTrue(day18.isShubhDiwas)

        // Day 21 Holi / Hutashani Pournima
        val day21 = marchDays[20]
        assertEquals("2027-03-21", day21.date)
        assertTrue(day21.hasPurnima)

        // Day 22 Dhulivandan
        val day22 = marchDays[21]
        assertEquals("2027-03-22", day22.date)
        assertTrue(day22.isHoliday)
        assertTrue(day22.hasPurnima)

        // Day 25 Sankashti Chaturthi (isSankashti must be TRUE, hasChaturthi TRUE)
        val day25 = marchDays[24]
        assertEquals("2027-03-25", day25.date)
        assertTrue(day25.isSankashti)
        assertTrue(day25.hasChaturthi)
        assertTrue(day25.festival1?.contains("संकष्ट") == true)

        // Day 26 Good Friday
        val day26 = marchDays[25]
        assertEquals("2027-03-26", day26.date)
        assertTrue(day26.isHoliday)

        // Day 27 Rangpanchami
        val day27 = marchDays[26]
        assertEquals("2027-03-27", day27.date)
        assertEquals("रंगपंचमी", day27.festival1)
        assertTrue(day27.isShubhDiwas)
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