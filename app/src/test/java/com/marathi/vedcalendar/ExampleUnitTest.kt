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
        assertEquals("कृ.नवमी", day1.tithi)
        assertEquals("श्री रामदास नवमी", day1.festival1)

        // Day 3 (tithi is कृ.एकादशी)
        val day3 = marchDays[2]
        assertEquals("2027-03-03", day3.date)
        assertEquals("कृ.एकादशी", day3.tithi)
        assertTrue(day3.isEkadashi)
        assertTrue(day3.hasEkadashi)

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
        assertTrue(day21.festival1?.contains("होळी") == true)

        // Day 22 Dhulivandan (Pournima tithi)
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
        val aug21 = byDate["2027-08-21"]!!
        assertTrue("Aug 21 Sankashti Chaturthi", aug21.isSankashti && aug21.hasChaturthi)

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
        val sep20 = byDate["2027-09-20"]!!
        assertTrue("Sep 20 Sankashti Chaturthi", sep20.isSankashti && sep20.hasChaturthi)
        val sep30 = byDate["2027-09-30"]!!
        assertTrue("Sep 30 Amavasya", sep30.isAmavasya)
        assertTrue("Sep 30 Ghatasthapana holiday", sep30.isHoliday)

        // October
        val oct2 = byDate["2027-10-02"]!!
        assertTrue("Oct 2 Gandhi Jayanti holiday", oct2.isHoliday)
        val oct9 = byDate["2027-10-09"]!!
        assertTrue("Oct 9 Dasara holiday", oct9.isHoliday)
        val oct15 = byDate["2027-10-15"]!!
        assertTrue("Oct 15 Kojagiri Pournima", oct15.hasPurnima)
        val oct19 = byDate["2027-10-19"]!!
        assertTrue("Oct 19 Sankashti Chaturthi", oct19.isSankashti && oct19.hasChaturthi)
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
        val dec17 = byDate["2027-12-17"]!!
        assertTrue("Dec 17 Sankashti Chaturthi", dec17.isSankashti && dec17.hasChaturthi)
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

    @Test
    fun testAmavasyaAndPlainPournimaFilteredOut() {
        // १. दर्श अमावस्या, साधी अमावस्या, साधी पौर्णिमा, चंद्रोदय वेळ यांना शुभेच्छा दिल्या जात नाहीत, ते वगळले पाहिजेत
        val rawList = listOf(
            "दर्श अमावस्या",
            "अमावास्या",
            "सोमवती अमावस्या",
            "पौर्णिमा",
            "पौष पौर्णिमा",
            "चंद्रोदय ०८.५१",
            "लक्ष्मीपूजन (दिवाळी अमावस्या)",
            "कोजागरी पौर्णिमा",
            "त्रिपुरारी पौर्णिमा (देवदिवाळी)"
        )

        val greetable = com.marathi.vedcalendar.util.EventHonorificEngine.filterGreetableFestivals(rawList)

        // दर्श अमावस्या, साधी अमावस्या, साधी पौर्णिमा, चंद्रोदय वगळले पाहिजेत
        assertFalse(greetable.contains("दर्श अमावस्या"))
        assertFalse(greetable.contains("अमावास्या"))
        assertFalse(greetable.contains("सोमवती अमावस्या"))
        assertFalse(greetable.contains("पौर्णिमा"))
        assertFalse(greetable.contains("पौष पौर्णिमा"))
        assertFalse(greetable.contains("चंद्रोदय ०८.५१"))

        // परंतु लक्ष्मीपूजन (सण) आणि कोजागरी, त्रिपुरारी (सण पौर्णिमा) ग्राह्य राहिले पाहिजेत
        assertTrue(greetable.contains("लक्ष्मीपूजन (दिवाळी अमावस्या)"))
        assertTrue(greetable.contains("कोजागरी पौर्णिमा"))
        assertTrue(greetable.contains("त्रिपुरारी पौर्णिमा (देवदिवाळी)"))
    }

    @Test
    fun testFestivalBannerHonorificRules() {
        // २. सण/उत्सवासाठी केवळ 'हार्दिक शुभेच्छा' आणि '॥ श्री गणेशाय नमः ॥' किंवा '॥ गणपती बाप्पा मोरया ॥'
        val diwaliInfo = com.marathi.vedcalendar.util.EventHonorificEngine.analyze("लक्ष्मीपूजन (दिवाळी अमावस्या)")
        assertEquals(com.marathi.vedcalendar.util.EventSentimentType.CELEBRATION, diwaliInfo.sentimentType)
        assertTrue(diwaliInfo.bannerHeaderLine.contains("लक्ष्मीपूजन च्या हार्दिक मनःपूर्वक शुभेच्छा!"))
        assertEquals("हार्दिक शुभेच्छा", diwaliInfo.badgeLabel)

        // ३. महापरिनिर्वाण / पुण्यतिथीसाठी केवळ 'विनम्र अभिवादन'
        val tributeInfo = com.marathi.vedcalendar.util.EventHonorificEngine.analyze("डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन")
        assertEquals(com.marathi.vedcalendar.util.EventSentimentType.TRIBUTE, tributeInfo.sentimentType)
        assertTrue(tributeInfo.bannerHeaderLine.contains("विनम्र अभिवादन"))
        assertEquals("विनम्र अभिवादन", tributeInfo.badgeLabel)
    }

    @Test
    fun testGoldSilverNumberFormatting() {
        // formatIndianNumber test
        val formatted = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.formatIndianNumber(125316L)
        assertEquals("१,२५,३१६", formatted)

        val formattedSilver = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.formatIndianNumber(153275L)
        assertEquals("१,५३,२७५", formattedSilver)
    }

    @Test
    fun testAppSecurityConfigEndpointsDecryption() {
        val rawUrl = com.marathi.vedcalendar.data.remote.AppSecurityConfig.PRIMARY_DATA_RAW_URL
        val cdnUrl = com.marathi.vedcalendar.data.remote.AppSecurityConfig.BASE_DATA_CDN_URL
        val verUrl = com.marathi.vedcalendar.data.remote.AppSecurityConfig.DATA_VERSION_CHECK_URL
        val ibjaGoldUrl = com.marathi.vedcalendar.data.remote.AppSecurityConfig.IBJA_GOLD_URL
        val ibjaSilverUrl = com.marathi.vedcalendar.data.remote.AppSecurityConfig.IBJA_SILVER_URL
        val spotGoldUrl = com.marathi.vedcalendar.data.remote.AppSecurityConfig.GLOBAL_SPOT_GOLD_URL
        val spotSilverUrl = com.marathi.vedcalendar.data.remote.AppSecurityConfig.GLOBAL_SPOT_SILVER_URL

        assertTrue("All URLs must be HTTPS", rawUrl.startsWith("https://"))
        assertTrue("All URLs must be HTTPS", cdnUrl.startsWith("https://"))
        assertTrue("All URLs must be HTTPS", verUrl.startsWith("https://"))
        assertTrue("All URLs must be HTTPS", ibjaGoldUrl.startsWith("https://"))
        assertTrue("All URLs must be HTTPS", ibjaSilverUrl.startsWith("https://"))
        assertTrue("All URLs must be HTTPS", spotGoldUrl.startsWith("https://"))
        assertTrue("All URLs must be HTTPS", spotSilverUrl.startsWith("https://"))

        assertTrue("Primary URL contains pages.dev or github", rawUrl.contains("pages.dev") || rawUrl.contains("githubusercontent.com"))
        assertTrue("CDN URL contains jsdelivr", cdnUrl.contains("jsdelivr.net"))
        assertTrue("IBJA Gold URL contains ibja", ibjaGoldUrl.contains("ibja"))
        assertTrue("IBJA Silver URL contains ibja", ibjaSilverUrl.contains("ibja"))
    }

    @Test
    fun testGoldSilverCacheTimingInvalidation() {
        val cal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.NOVEMBER, 27, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val morningPreCutoff = cal.timeInMillis // 10:00 AM

        cal.set(java.util.Calendar.HOUR_OF_DAY, 11)
        cal.set(java.util.Calendar.MINUTE, 35)
        val morningPostCutoff = cal.timeInMillis // 11:35 AM

        // १. जर 10:00 AM ला सेव्ह केले आणि 11:35 AM ला चेक केले (IBJA सकाळचे 11:30 चे सत्र ओलांडले), तर कॅश invalid झाली पाहिजे
        val validAfterMorningSession = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.isCacheValid(
            cachedTimestamp = morningPreCutoff,
            currentTimestamp = morningPostCutoff
        )
        assertFalse("Morning 11:30 cutoff must invalidate cache saved before 11:30", validAfterMorningSession)

        // २. जर 11:35 AM ला सेव्ह केले आणि 12:05 PM ला चेक केले (त्याच सत्रात, < २ तास), तर कॅश valid राहिली पाहिजे
        cal.set(java.util.Calendar.HOUR_OF_DAY, 12)
        cal.set(java.util.Calendar.MINUTE, 5)
        val noonTime = cal.timeInMillis
        val validInSameSession = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.isCacheValid(
            cachedTimestamp = morningPostCutoff,
            currentTimestamp = noonTime
        )
        assertTrue("Cache within same session (< 2 hours) should be valid", validInSameSession)

        // ३. जर 2:00 PM ला सेव्ह केले आणि 4:35 PM ला चेक केले (IBJA दुपारचे 4:30 चे सत्र ओलांडले), तर कॅश invalid झाली पाहिजे
        cal.set(java.util.Calendar.HOUR_OF_DAY, 14)
        cal.set(java.util.Calendar.MINUTE, 0)
        val afternoonPreCutoff = cal.timeInMillis // 2:00 PM

        cal.set(java.util.Calendar.HOUR_OF_DAY, 16)
        cal.set(java.util.Calendar.MINUTE, 35)
        val eveningPostCutoff = cal.timeInMillis // 4:35 PM

        val validAfterEveningSession = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.isCacheValid(
            cachedTimestamp = afternoonPreCutoff,
            currentTimestamp = eveningPostCutoff
        )
        assertFalse("Evening 4:30 cutoff must invalidate cache saved before 4:30", validAfterEveningSession)

        // ४. कालची कॅश असेल तर थेट invalid झाली पाहिजे (दिवस बदलला)
        cal.set(2026, java.util.Calendar.NOVEMBER, 26, 17, 0, 0)
        val yesterday = cal.timeInMillis
        val validYesterday = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.isCacheValid(
            cachedTimestamp = yesterday,
            currentTimestamp = morningPostCutoff
        )
        assertFalse("Yesterday cache must be invalid", validYesterday)

        // ५. २ तासांपेक्षा जास्त जुनी कॅश असल्यास invalid झाली पाहिजे
        val threeHoursAgo = eveningPostCutoff - (3 * 3600_000L)
        val validOver2Hours = com.marathi.vedcalendar.data.datasource.GoldSilverRateDataSource.isCacheValid(
            cachedTimestamp = threeHoursAgo,
            currentTimestamp = eveningPostCutoff
        )
        assertFalse("Cache older than 2 hours must be invalid", validOver2Hours)
    }

    @Test
    fun testTodayMarqueeTickerDataExtraction() {
        val testDay = CalendarDay(
            date = "2026-11-20",
            day = 20,
            month = 11,
            year = 2026,
            dayOfWeek = "शुक्रवार",
            dayOfWeekIndex = 6,
            tithi = "कार्तिक शु. ११",
            nakshatra = "रेवती",
            isEkadashi = true,
            isShubhDiwas = true,
            festival1 = "प्रबोधिनी एकादशी (कार्तिकी एकादशी)",
            festival2 = "चातुर्मास समाप्ती",
            sunrise = "०६:४५",
            sunset = "१८:३०"
        )

        val items = mutableListOf<String>()
        items.addAll(testDay.safeFestivals)
        if (testDay.hasEkadashi && items.none { it.contains("एकादशी") }) {
            items.add("एकादशी")
        }
        testDay.tithi?.trim()?.takeIf { it.isNotEmpty() }?.let {
            items.add("तिथी: $it")
        }
        if (testDay.isShubhDiwas && items.none { it.contains("शुभ दिवस") }) {
            items.add("शुभ दिवस")
        }
        testDay.nakshatra?.trim()?.takeIf { it.isNotEmpty() }?.let {
            items.add("नक्षत्र: $it")
        }
        items.add("सूर्योदय: ${testDay.safeSunrise}")
        items.add("सूर्यास्त: ${testDay.safeSunset}")

        val tickerText = items.joinToString("   ✦   ")

        assertTrue(tickerText.contains("प्रबोधिनी एकादशी"))
        assertTrue(tickerText.contains("चातुर्मास समाप्ती"))
        assertTrue(tickerText.contains("तिथी: कार्तिक शु. ११"))
        assertTrue(tickerText.contains("शुभ दिवस"))
        assertTrue(tickerText.contains("नक्षत्र: रेवती"))
        assertTrue(tickerText.contains("सूर्योदय: ०६:४५"))
        assertTrue(tickerText.contains("सूर्यास्त: १८:३०"))
        assertTrue(tickerText.contains("✦"))
    }

    @Test
    fun testCalendarDayFestivalIntegrity() {
        val day = CalendarDay(
            date = "2026-11-08",
            day = 8,
            month = 11,
            year = 2026,
            isAmavasya = true,
            festival1 = "लक्ष्मीपूजन (दिवाळी अमावस्या)",
            festival2 = "दर्श अमावस्या"
        )

        assertEquals(2, day.safeFestivals.size)
        assertTrue(day.hasAmavasya)
        assertEquals("लक्ष्मीपूजन (दिवाळी अमावस्या)", day.safeFestivals[0])
        assertEquals("दर्श अमावस्या", day.safeFestivals[1])
    }

    @Test
    fun testShareableFestivalsFiltering() {
        // ५ सण असलेला दिवस
        val dayWith5Festivals = CalendarDay(
            date = "2026-01-01",
            day = 1,
            month = 1,
            year = 2026,
            festival1 = "नवीन वर्षारंभ",
            festival2 = "स्थानिक उत्सव १",
            festival3 = "स्थानिक उत्सव २",
            festival4 = "सावित्रीबाई फुले जयंती पूर्वसंध्या",
            festival5 = "विशेष दिवस",
            shareableFestivals = listOf("नवीन वर्षारंभ", "सावित्रीबाई फुले जयंती पूर्वसंध्या") // फक्त २ सण चेक केले
        )

        // १. कॅलेंडरवर सर्व ५ सण सुरक्षित राहतील
        assertEquals(5, dayWith5Festivals.safeFestivals.size)

        // २. स्टेटससाठी फक्त २ निवडलेले सण मिळतील
        assertEquals(2, dayWith5Festivals.statusShareFestivals.size)
        assertTrue(dayWith5Festivals.statusShareFestivals.contains("नवीन वर्षारंभ"))
        assertTrue(dayWith5Festivals.statusShareFestivals.contains("सावित्रीबाई फुले जयंती पूर्वसंध्या"))
        assertFalse(dayWith5Festivals.statusShareFestivals.contains("स्थानिक उत्सव १"))
        assertFalse(dayWith5Festivals.statusShareFestivals.contains("स्थानिक उत्सव २"))
        assertFalse(dayWith5Festivals.statusShareFestivals.contains("विशेष दिवस"))

        // ३. जर shareableFestivals रिकामे ठेवले (सर्व अनचेक केले)
        val dayAllUnchecked = dayWith5Festivals.copy(shareableFestivals = emptyList())
        assertEquals(5, dayAllUnchecked.safeFestivals.size)
        assertTrue(dayAllUnchecked.statusShareFestivals.isEmpty())

        // ४. जर shareableFestivals सेट केले नसेल (null - जुना डेटा) तर सर्व सण उपलब्ध राहतील
        val dayDefaultOldData = dayWith5Festivals.copy(shareableFestivals = null)
        assertEquals(5, dayDefaultOldData.statusShareFestivals.size)
    }

    @Test
    fun testParseVersionResponse_RobustParsing() {
        val validJsonObject = """{"version": 96, "active_years": [2026, 2027]}"""
        val quotedJsonString = """"{\"version\": 96, \"active_years\": [2026, 2027]}""""
        val bomJsonObject = "\uFEFF   $validJsonObject   "
        val encryptedBytes = CryptoManager.encrypt(validJsonObject)

        // 1. Direct Gson parse of quotedJsonString fails with IllegalStateException (demonstrating original error)
        try {
            gson.fromJson(quotedJsonString, com.marathi.vedcalendar.data.remote.VersionResponse::class.java)
            fail("Expected Gson to fail on quoted JSON string without unwrapping")
        } catch (e: Exception) {
            assertTrue(e.message?.contains("Expected BEGIN_OBJECT but was STRING") == true)
        }

        // 2. Unwrapping logic test helper
        val parseHelper: (String, ByteArray?) -> com.marathi.vedcalendar.data.remote.VersionResponse = { text, bytes ->
            var cleanText = text.trim().removePrefix("\uFEFF")
            if (bytes != null && bytes.isNotEmpty() && !cleanText.startsWith("{")) {
                try {
                    val decrypted = CryptoManager.decrypt(bytes).trim().removePrefix("\uFEFF")
                    if (decrypted.startsWith("{") || decrypted.startsWith("\"")) {
                        cleanText = decrypted
                    }
                } catch (_: Exception) {}
            }
            var element: com.google.gson.JsonElement? = try {
                gson.fromJson(cleanText, com.google.gson.JsonElement::class.java)
            } catch (_: Exception) {
                if (bytes != null && bytes.isNotEmpty()) {
                    try {
                        val decrypted = CryptoManager.decrypt(bytes).trim().removePrefix("\uFEFF")
                        cleanText = decrypted
                        gson.fromJson(cleanText, com.google.gson.JsonElement::class.java)
                    } catch (_: Exception) { null }
                } else null
            }
            var depth = 0
            while (element != null && element.isJsonPrimitive && element.asJsonPrimitive.isString && depth < 3) {
                val unwrapped = element.asString.trim().removePrefix("\uFEFF")
                if (unwrapped.startsWith("{") || unwrapped.startsWith("\"")) {
                    element = try { gson.fromJson(unwrapped, com.google.gson.JsonElement::class.java) } catch (_: Exception) { break }
                } else break
                depth++
            }
            requireNotNull(element)
            assertTrue(element.isJsonObject)
            gson.fromJson(element, com.marathi.vedcalendar.data.remote.VersionResponse::class.java)
        }

        // Validate 1: Plain JSON Object
        val res1 = parseHelper(validJsonObject, null)
        assertEquals(96, res1.version)
        assertEquals(listOf(2026, 2027), res1.activeYears)

        // Validate 2: Quoted JSON String (Double-encoded JSON string)
        val res2 = parseHelper(quotedJsonString, null)
        assertEquals(96, res2.version)
        assertEquals(listOf(2026, 2027), res2.activeYears)

        // Validate 3: Encrypted Bytes
        val res3 = parseHelper("EncryptedRawData", encryptedBytes)
        assertEquals(96, res3.version)
        assertEquals(listOf(2026, 2027), res3.activeYears)

        // Validate 4: BOM JSON String
        val res4 = parseHelper(bomJsonObject, null)
        assertEquals(96, res4.version)
        assertEquals(listOf(2026, 2027), res4.activeYears)
    }
}