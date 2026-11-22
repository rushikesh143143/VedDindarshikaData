package com.marathi.vedcalendar

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.marathi.vedcalendar.data.security.CryptoManager
import com.marathi.vedcalendar.domain.model.CalendarDay
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class ExampleUnitTest {
    private val gson = Gson()

    @Test
    fun testCalendarData2027_JanuaryAuthentic() {
        val file = File("src/main/assets/calendar_data_2027.json").takeIf { it.exists() }
            ?: File("../data/calendar_data_2027.json").takeIf { it.exists() }
            ?: File("data/calendar_data_2027.json")
        assertTrue("calendar_data_2027.json should exist in assets or data", file.exists())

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
        val file = File("src/main/assets/calendar_data_2027.json").takeIf { it.exists() }
            ?: File("../data/calendar_data_2027.json").takeIf { it.exists() }
            ?: File("data/calendar_data_2027.json")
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
        val file = File("src/main/assets/calendar_data_2027.json").takeIf { it.exists() }
            ?: File("../data/calendar_data_2027.json").takeIf { it.exists() }
            ?: File("data/calendar_data_2027.json")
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
    fun testCalendarData2027_AprilToDecemberAuthentic() {
        val file = File("src/main/assets/calendar_data_2027.json").takeIf { it.exists() }
            ?: File("../data/calendar_data_2027.json").takeIf { it.exists() }
            ?: File("data/calendar_data_2027.json")
        val type = object : TypeToken<List<CalendarDay>>() {}.type
        val days: List<CalendarDay> = gson.fromJson(file.readText(), type)

        assertEquals(365, days.size)
        val dateSet = days.map { it.date }.toSet()
        assertEquals(365, dateSet.size)

        val byDate = days.associateBy { it.date }

        // April
        val apr2 = byDate["2027-04-02"]!!
        assertTrue("Apr 2 must be Papamochani Ekadashi", apr2.isEkadashi && apr2.hasEkadashi)
        val apr6 = byDate["2027-04-06"]!!
        assertTrue("Apr 6 must be Darsha Amavasya", apr6.isAmavasya)
        val apr7 = byDate["2027-04-07"]!!
        assertTrue("Apr 7 must be Gudi Padwa holiday", apr7.isHoliday)
        val apr10 = byDate["2027-04-10"]!!
        assertFalse("Apr 10 Vinayak Chaturthi is NOT Sankashti", apr10.isSankashti || apr10.hasChaturthi)
        val apr14 = byDate["2027-04-14"]!!
        assertTrue("Apr 14 Ambedkar Jayanti holiday", apr14.isHoliday)
        val apr17 = byDate["2027-04-17"]!!
        assertTrue("Apr 17 Kamada Ekadashi", apr17.isEkadashi && apr17.hasEkadashi)
        val apr20 = byDate["2027-04-20"]!!
        assertTrue("Apr 20 Hanuman Jayanti Pournima", apr20.hasPurnima)
        val apr24 = byDate["2027-04-24"]!!
        assertTrue("Apr 24 Sankashti Chaturthi", apr24.isSankashti && apr24.hasChaturthi)

        // May
        val may1 = byDate["2027-05-01"]!!
        assertTrue("May 1 Maharashtra Din holiday", may1.isHoliday)
        val may2 = byDate["2027-05-02"]!!
        assertTrue("May 2 Varuthini Ekadashi", may2.isEkadashi && may2.hasEkadashi)
        val may6 = byDate["2027-05-06"]!!
        assertTrue("May 6 Amavasya", may6.isAmavasya)
        val may9 = byDate["2027-05-09"]!!
        assertTrue("May 9 Akshaya Tritiya Shubh Diwas", may9.isShubhDiwas)
        val may16 = byDate["2027-05-16"]!!
        assertTrue("May 16 Mohini Ekadashi", may16.isEkadashi && may16.hasEkadashi)
        val may20 = byDate["2027-05-20"]!!
        assertTrue("May 20 Buddha Pournima", may20.isHoliday && may20.hasPurnima)
        val may23 = byDate["2027-05-23"]!!
        assertTrue("May 23 Sankashti Chaturthi", may23.isSankashti && may23.hasChaturthi)

        // June
        val jun1 = byDate["2027-06-01"]!!
        assertTrue("Jun 1 Apara Ekadashi", jun1.isEkadashi && jun1.hasEkadashi)
        val jun4 = byDate["2027-06-04"]!!
        assertTrue("Jun 4 Amavasya", jun4.isAmavasya)
        val jun14 = byDate["2027-06-14"]!!
        assertTrue("Jun 14 Nirjala Ekadashi", jun14.isEkadashi && jun14.hasEkadashi)
        val jun18 = byDate["2027-06-18"]!!
        assertTrue("Jun 18 Vat Pournima", jun18.hasPurnima)
        val jun22 = byDate["2027-06-22"]!!
        assertTrue("Jun 22 Angarki Sankashti Chaturthi", jun22.isSankashti && jun22.hasChaturthi)
        val jun30 = byDate["2027-06-30"]!!
        assertTrue("Jun 30 Yogini Ekadashi", jun30.isEkadashi && jun30.hasEkadashi)

        // July
        val jul14 = byDate["2027-07-14"]!!
        assertTrue("Jul 14 Ashadhi Devshayani Ekadashi", jul14.isEkadashi && jul14.hasEkadashi)
        val jul18 = byDate["2027-07-18"]!!
        assertTrue("Jul 18 Guru Pournima", jul18.hasPurnima)
        val jul22 = byDate["2027-07-22"]!!
        assertTrue("Jul 22 Sankashti Chaturthi", jul22.isSankashti && jul22.hasChaturthi)

        // August
        val aug15 = byDate["2027-08-15"]!!
        assertTrue("Aug 15 Swatantrya Din holiday", aug15.isHoliday)
        val aug17 = byDate["2027-08-17"]!!
        assertTrue("Aug 17 Narali Pournima / Raksha Bandhan", aug17.hasPurnima)
        val aug20 = byDate["2027-08-20"]!!
        assertTrue("Aug 20 Sankashti Chaturthi", aug20.isSankashti && aug20.hasChaturthi)

        // September
        val sep4 = byDate["2027-09-04"]!!
        assertTrue("Sep 4 Ganesh Chaturthi holiday", sep4.isHoliday)
        assertFalse("Sep 4 Ganesh Chaturthi is NOT Sankashti", sep4.isSankashti || sep4.hasChaturthi)
        val sep11 = byDate["2027-09-11"]!!
        assertTrue("Sep 11 Parivartini Ekadashi", sep11.isEkadashi && sep11.hasEkadashi)
        val sep14 = byDate["2027-09-14"]!!
        assertEquals("अनंत चतुर्दशी", sep14.festival1)
        assertTrue(sep14.isShubhDiwas)
        val sep15 = byDate["2027-09-15"]!!
        assertTrue("Sep 15 Bhadrapada Pournima", sep15.hasPurnima)
        val sep19 = byDate["2027-09-19"]!!
        assertTrue("Sep 19 Sankashti Chaturthi", sep19.isSankashti && sep19.hasChaturthi)
        val sep29 = byDate["2027-09-29"]!!
        assertTrue("Sep 29 Sarvapitri Amavasya", sep29.isAmavasya)
        val sep30 = byDate["2027-09-30"]!!
        assertTrue("Sep 30 Ghatasthapana holiday", sep30.isHoliday)

        // October
        val oct2 = byDate["2027-10-02"]!!
        assertTrue("Oct 2 Gandhi Jayanti holiday", oct2.isHoliday)
        val oct9 = byDate["2027-10-09"]!!
        assertTrue("Oct 9 Dasara holiday", oct9.isHoliday)
        val oct15 = byDate["2027-10-15"]!!
        assertTrue("Oct 15 Kojagiri Pournima", oct15.hasPurnima)
        val oct18 = byDate["2027-10-18"]!!
        assertTrue("Oct 18 Sankashti Chaturthi", oct18.isSankashti && oct18.hasChaturthi)
        val oct29 = byDate["2027-10-29"]!!
        assertTrue("Oct 29 Lakshmi Pujan / Amavasya holiday", oct29.isHoliday && oct29.isAmavasya)
        val oct30 = byDate["2027-10-30"]!!
        assertTrue("Oct 30 Diwali Padwa holiday", oct30.isHoliday)
        val oct31 = byDate["2027-10-31"]!!
        assertTrue("Oct 31 Bhaubeej holiday", oct31.isHoliday)

        // November
        val nov10 = byDate["2027-11-10"]!!
        assertTrue("Nov 10 Prabodhini Ekadashi", nov10.isEkadashi && nov10.hasEkadashi)
        val nov14 = byDate["2027-11-14"]!!
        assertTrue("Nov 14 Guru Nanak Jayanti / Tripurari Pournima holiday", nov14.isHoliday && nov14.hasPurnima)
        val nov17 = byDate["2027-11-17"]!!
        assertTrue("Nov 17 Sankashti Chaturthi", nov17.isSankashti && nov17.hasChaturthi)

        // December
        val dec9 = byDate["2027-12-09"]!!
        assertTrue("Dec 9 Mokshada Ekadashi", dec9.isEkadashi && dec9.hasEkadashi)
        val dec13 = byDate["2027-12-13"]!!
        assertTrue("Dec 13 Datta Jayanti Pournima", dec13.hasPurnima)
        val dec16 = byDate["2027-12-16"]!!
        assertTrue("Dec 16 Sankashti Chaturthi", dec16.isSankashti && dec16.hasChaturthi)
        val dec25 = byDate["2027-12-25"]!!
        assertTrue("Dec 25 Christmas holiday", dec25.isHoliday)
        val dec27 = byDate["2027-12-27"]!!
        assertTrue("Dec 27 Darsha Somvati Amavasya", dec27.isAmavasya)
    }

    @Test
    fun testCalendarData2026_ParsesWithoutError() {
        val encFile = File("D:/VedDindarshikaData/calendar_data_2026.enc")
        if (encFile.exists()) {
            val decrypted = CryptoManager.decrypt(encFile.readBytes())
            val type = object : TypeToken<List<CalendarDay>>() {}.type
            val days: List<CalendarDay> = gson.fromJson(decrypted, type)
            assertEquals(365, days.size)
        } else {
            val file = File("build/tmp/calendar_data_2026.json").takeIf { it.exists() }
                ?: File("../data/calendar_data_2026.json").takeIf { it.exists() }
                ?: File("data/calendar_data_2026.json")
            if (file.exists()) {
                val type = object : TypeToken<List<CalendarDay>>() {}.type
                val days: List<CalendarDay> = gson.fromJson(file.readText(), type)
                assertEquals(365, days.size)
            }
        }
    }

    @Test
    fun testObfuscatedKeyCalculation() {
        val target = "VedDindarshikaPanchangSecret2027"
        val bytes = target.toByteArray(Charsets.UTF_8)
        assertEquals(32, bytes.size)

        val payload = intArrayOf(
            97, 173, 137, 194, 50, 18, 117, 75,
            189, 147, 237, 55, 24, 117, 121, 163,
            137, 219, 53, 23, 101, 75, 146, 255,
            220, 34, 16, 122, 17, 244, 171, 133
        )

        // Verify reconstruction
        val reconstructed = ByteArray(32) { i ->
            val mask = ((i * 37 + 109) xor 0x5A) and 0xFF
            (payload[i] xor mask).toByte()
        }
        val resultStr = String(reconstructed, Charsets.UTF_8)
        assertEquals(target, resultStr)

        // Verify with actual .enc file if present
        val encFile = File("D:/VedDindarshikaData/calendar_data_2026.enc")
        if (encFile.exists()) {
            val decryptedJson = CryptoManager.decrypt(encFile.readBytes())
            assertTrue(decryptedJson.contains("2026-01-01"))
        }
    }

    @Test
    fun testRashiBhavishyaDecryption() {
        for (year in listOf(2026, 2027)) {
            val encFile = File("D:/VedDindarshikaData/rashi_bhavishya_$year.enc")
            if (encFile.exists()) {
                val decrypted = CryptoManager.decrypt(encFile.readBytes())
                assertTrue("Rashi Bhavishya for $year must contain mesh", decrypted.contains("mesh"))
                assertTrue("Rashi Bhavishya for $year must contain मेष", decrypted.contains("मेष"))
            }
        }
    }

    @Test
    fun test8FestivalsHandling() {
        val dayWith8Festivals = CalendarDay(
            date = "2027-10-31",
            day = 31,
            month = 10,
            year = 2027,
            dayOfWeek = "रविवार",
            dayOfWeekIndex = 1,
            isHoliday = true,
            marathiMonth = "कार्तिक",
            tithi = "कार्तिक शु. १",
            festival1 = "बलिप्रतिपदा (दिवाळी पाडवा)",
            festival2 = "गोवर्धन पूजा",
            festival3 = "अन्नकूट उत्सव",
            festival4 = "महावीर निर्वाण संवत २५५४ प्रारंभ",
            festival5 = "नेपाळ संवत ११४८ प्रारंभ",
            festival6 = "विक्रम संवत २०८४ प्रारंभ",
            festival7 = "इंद्र पूजा",
            festival8 = "गोक्रीडा उत्सव"
        )

        assertEquals(8, dayWith8Festivals.safeFestivals.size)
        assertEquals("बलिप्रतिपदा (दिवाळी पाडवा)", dayWith8Festivals.safeFestivals[0])
        assertEquals("गोक्रीडा उत्सव", dayWith8Festivals.safeFestivals[7])

        // Verify grid festivals (only first 2 for calendar grid cell)
        assertEquals(2, dayWith8Festivals.gridFestivals.size)

        // Verify all 8 are joined without drop
        val allJoined = dayWith8Festivals.safeFestivals.joinToString(" • ")
        for (fest in dayWith8Festivals.safeFestivals) {
            assertTrue("All 8 festivals must be present in joined string", allJoined.contains(fest))
        }
    }
}