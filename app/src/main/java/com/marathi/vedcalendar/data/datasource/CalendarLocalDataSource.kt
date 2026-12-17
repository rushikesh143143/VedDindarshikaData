package com.marathi.vedcalendar.data.datasource

import android.content.Context
import android.util.Log
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.MonthCalendarData
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import java.io.InputStreamReader

class CalendarLocalDataSource(private val context: Context) {
    private val gson = Gson()
    private val daysCacheByYear = java.util.concurrent.ConcurrentHashMap<Pair<Int, String>, List<CalendarDay>>()
    private val monthDataCache = java.util.concurrent.ConcurrentHashMap<Triple<Int, Int, String>, MonthCalendarData>()
    @Volatile
    private var cachedAvailableYears: List<Int>? = null
    val dataUpdateFlow = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    companion object {
        val marathiMonthNames = mapOf(
            1 to "जानेवारी", 2 to "फेब्रुवारी", 3 to "मार्च", 4 to "एप्रिल",
            5 to "मे", 6 to "जून", 7 to "जुलै", 8 to "ऑगस्ट",
            9 to "सप्टेंबर", 10 to "ऑक्टोबर", 11 to "नोव्हेंबर", 12 to "डिसेंबर"
        )
        val englishMonthNames = mapOf(
            1 to "January", 2 to "February", 3 to "March", 4 to "April",
            5 to "May", 6 to "June", 7 to "July", 8 to "August",
            9 to "September", 10 to "October", 11 to "November", 12 to "December"
        )
        val hindiMonthNames = mapOf(
            1 to "जनवरी", 2 to "फ़रवरी", 3 to "मार्च", 4 to "अप्रैल",
            5 to "मई", 6 to "जून", 7 to "जुलाई", 8 to "अगस्त",
            9 to "सितंबर", 10 to "अक्टूबर", 11 to "नवंबर", 12 to "दिसंबर"
        )

        val MONTH_NAMES_MARATHI = listOf(
            "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
            "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
        )
        val MONTH_NAMES_ENGLISH = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        val MONTH_NAMES_HINDI = listOf(
            "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
            "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
        )

        fun getMonthNamesList(): List<String> =
            when (com.marathi.vedcalendar.util.LanguageManager.getCurrentLanguageOrDefault()) {
                com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH -> MONTH_NAMES_ENGLISH
                com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI -> MONTH_NAMES_HINDI
                else -> MONTH_NAMES_MARATHI
            }

        fun getMonthName(month: Int): String =
            when (com.marathi.vedcalendar.util.LanguageManager.getCurrentLanguageOrDefault()) {
                com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH -> englishMonthNames[month] ?: ""
                com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI -> hindiMonthNames[month] ?: ""
                else -> marathiMonthNames[month] ?: ""
            }

        /**
         * अधिकृत शासकीय व सार्वजनिक सुट्ट्यांची यादी (Official Public & Govt Holidays)
         * या दिवशी सुट्टीचे नेमके नाव festival 1 मध्ये प्राधान्याने दाखवले जाते
         */
        val OFFICIAL_HOLIDAYS_MAP = mapOf(
            // २०२६
            "2026-01-26" to "प्रजासत्ताक दिन",
            "2026-02-19" to "छत्रपती शिवाजी महाराज जयंती",
            "2026-03-03" to "धुलिवंदन",
            "2026-03-04" to "होळी (हुताशनी पौर्णिमा)",
            "2026-03-19" to "गुढीपाडवा (मराठी नववर्ष)",
            "2026-03-21" to "रमझान ईद (ईद-उल-फित्र)",
            "2026-04-03" to "गुड फ्रायडे",
            "2026-04-14" to "डॉ. बाबासाहेब आंबेडकर जयंती",
            "2026-05-01" to "महाराष्ट्र दिन",
            "2026-05-27" to "बकरी ईद (ईद-उल-झुहा)",
            "2026-08-15" to "स्वातंत्र्य दिन",
            "2026-09-14" to "श्री गणेश चतुर्थी",
            "2026-09-24" to "अनंत चतुर्दशी (विसर्जन)",
            "2026-10-02" to "महात्मा गांधी जयंती",
            "2026-10-20" to "दसरा (विजयादशमी)",
            "2026-11-08" to "लक्ष्मीपूजन (दिवाळी)",
            "2026-11-09" to "सोमवती अमावास्या / अभ्यंगस्नान",
            "2026-11-10" to "दिवाळी पाडवा / बलिप्रतिपदा",
            "2026-11-11" to "भाऊबीज",
            "2026-11-24" to "गुरु नानक जयंती",
            "2026-12-25" to "नाताळ (ख्रिसमस)",

            // २०२७
            "2027-01-26" to "प्रजासत्ताक दिन",
            "2027-02-19" to "छत्रपती शिवाजी महाराज जयंती",
            "2027-03-06" to "महाशिवरात्री",
            "2027-03-22" to "धुलीवंदन (होळी)",
            "2027-03-26" to "गुड फ्रायडे",
            "2027-04-07" to "गुढीपाडवा (मराठी नववर्ष)",
            "2027-04-10" to "रमझान ईद (ईद-उल-फित्र)",
            "2027-04-14" to "डॉ. बाबासाहेब आंबेडकर जयंती",
            "2027-04-15" to "श्री रामनवमी",
            "2027-05-01" to "महाराष्ट्र दिन",
            "2027-05-20" to "बुद्ध पौर्णिमा",
            "2027-06-16" to "बकरी ईद (ईद-उल-झुहा)",
            "2027-08-15" to "स्वातंत्र्य दिन",
            "2027-09-05" to "श्री गणेश चतुर्थी",
            "2027-09-14" to "अनंत चतुर्दशी",
            "2027-10-02" to "महात्मा गांधी जयंती",
            "2027-10-10" to "दसरा (विजयादशमी)",
            "2027-10-28" to "लक्ष्मीपूजन (दिवाळी)",
            "2027-10-30" to "दिवाळी पाडवा / बलिप्रतिपदा",
            "2027-10-31" to "भाऊबीज",
            "2027-11-13" to "गुरु नानक जयंती",
            "2027-12-25" to "नाताळ (ख्रिसमस)"
        )

        fun getDaysInMonth(year: Int, month: Int): Int {
            if (month !in 1..12) return 0
            val cal = java.util.Calendar.getInstance().apply {
                clear()
                set(year, month - 1, 1)
            }
            return cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
        }

        fun buildPlaceholderDay(year: Int, month: Int, dayOfMonth: Int): CalendarDay {
            val cal = java.util.Calendar.getInstance().apply {
                clear()
                set(year, month - 1, dayOfMonth)
            }
            val dayOfWeekIdx = cal.get(java.util.Calendar.DAY_OF_WEEK) // 1=Sunday .. 7=Saturday
            val isEn = com.marathi.vedcalendar.util.LanguageManager.isEnglish()
            val dayNames = if (isEn) {
                arrayOf("", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
            } else {
                arrayOf("", "रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार")
            }
            val dateStr = String.format(java.util.Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth)
            return CalendarDay(
                date = dateStr,
                day = dayOfMonth,
                month = month,
                year = year,
                dayOfWeek = dayNames.getOrElse(dayOfWeekIdx) { "" },
                dayOfWeekIndex = dayOfWeekIdx,
                isHoliday = false,
                isShubhDiwas = false,
                marathiMonth = "",
                tithi = "",
                nakshatra = "",
                yoga = "",
                karana = "",
                rashi = "",
                festival1 = "",
                festival2 = "",
                festival3 = "",
                festival4 = "",
                festival5 = "",
                festival6 = "",
                festival7 = "",
                festival8 = "",
                sunrise = if (isEn) "06:45" else "०६:४५",
                sunset = if (isEn) "18:30" else "१८:३०",
                moonrise = "",
                isSankashti = false,
                isEkadashi = false,
                isPurnima = false,
                isPournima = false,
                isAmavasya = false,
                isShravan = false
            )
        }

        fun fillMissingMonthDays(year: Int, month: Int, existingDays: List<CalendarDay>): List<CalendarDay> {
            val maxDays = getDaysInMonth(year, month)
            if (maxDays <= 0) return emptyList()
            val byDay = existingDays.filter { it.year == year && it.month == month }.associateBy { it.day }
            return (1..maxDays).map { d -> byDay[d] ?: buildPlaceholderDay(year, month, d) }
        }

        /**
         * कालनिर्णय पारंपारिक ग्रिड (७ ओळी x फिक्स ५ आठवडे स्तंभ) तयार करणे
         * ६ व्या स्तंभातील तारखा (उदा. ३०, ३१) पहिल्या स्तंभातील (col 0) रिकाम्या जागेत वळवल्या जातात
         */
        fun buildKalnirnayMatrix(days: List<CalendarDay>): List<List<CalendarDay?>> {
            val fixedWeeks = 5
            if (days.isEmpty()) return List(7) { List(fixedWeeks) { null } }

            val sortedDays = days.sortedBy { it.day }
            val firstDay = sortedDays.first()
            val leadingEmptySlots = ((firstDay.dayOfWeekIndex - 1 - ((firstDay.day - 1) % 7)) + 7) % 7

            val matrix = MutableList(7) { MutableList<CalendarDay?>(fixedWeeks) { null } }

            for (day in sortedDays) {
                val slotIndex = leadingEmptySlots + (day.day - 1)
                val row = slotIndex % 7 // 0=Sunday, 1=Monday, ..., 6=Saturday
                val col = slotIndex / 7 // Week 0, Week 1, ..., Week 4

                // ६ व्या कॉलममधील तारीख (col >= 5) पहिल्या कॉलममधील (col 0) रिकाम्या जागेत दाखवणे
                val targetCol = if (col >= fixedWeeks) 0 else col

                if (row in 0..6 && targetCol in 0 until fixedWeeks) {
                    matrix[row][targetCol] = day
                }
            }

            return matrix
        }
    }

    /**
     * assets फोल्डरमधील calendar_data_{year}.json फाईल्स तपासून
     * उपलब्ध असलेली सर्व वर्षे डायनॅमिकपणे शोधणे (उदा. २०२६, २०२७, २०२८)
     */
    private fun currentLang(): String =
        com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)

    fun getAvailableYears(): List<Int> {
        cachedAvailableYears?.let { return it }
        val lang = currentLang()
        return try {
            val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
            val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
            val yearsFromDb = if (isMainThread) {
                kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                    db.calendarDao().getAvailableYearsDirectSync(lang)
                }
            } else {
                db.calendarDao().getAvailableYearsDirectSync(lang)
            }
            val syncedYears = com.marathi.vedcalendar.data.remote.CalendarSyncManager.getSyncedActiveYears(context, lang)
            val combined = (yearsFromDb + syncedYears).distinct().sorted()
            if (combined.isNotEmpty()) {
                cachedAvailableYears = combined
                combined
            } else {
                listOf(2026, 2027)
            }
        } catch (_: Exception) {
            listOf(2026, 2027)
        }
    }

    /**
     * कोणत्याही वर्षासाठी (उदा. २०२६, २०२७, २०२८) अचूक शके संवत गणना
     */
    fun getShakaSamvat(year: Int, month: Int): String {
        val baseShaka = year - 78
        val prevShaka = year - 79
        val isEn = currentLang() == com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH
        val isHi = currentLang() == com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI

        val baseFormatted = if (isEn) baseShaka.toString() else baseShaka.toMarathiDigits()
        val prevFormatted = if (isEn) prevShaka.toString() else prevShaka.toMarathiDigits()

        if (isEn) {
            return when (month) {
                1 -> "Pausha / Magha Shaka $prevFormatted"
                2 -> "Magha / Phalguna Shaka $prevFormatted"
                3 -> "Phalguna / Chaitra Shaka $prevFormatted-$baseFormatted"
                4 -> "Chaitra / Vaishakha Shaka $baseFormatted"
                5 -> "Vaishakha / Jyeshtha Shaka $baseFormatted"
                6 -> "Jyeshtha / Ashadha Shaka $baseFormatted"
                7 -> "Ashadha / Shravana Shaka $baseFormatted"
                8 -> "Shravana / Bhadrapada Shaka $baseFormatted"
                9 -> "Bhadrapada Shaka $baseFormatted"
                10 -> "Bhadrapada / Ashwin Shaka $baseFormatted"
                11 -> "Ashwin / Kartik Shaka $baseFormatted"
                12 -> "Kartik / Margashirsha Shaka $baseFormatted"
                else -> "Shaka $baseFormatted"
            }
        }

        if (isHi) {
            return when (month) {
                1 -> "पौष / माघ शक $prevFormatted"
                2 -> "माघ / फाल्गुन शक $prevFormatted"
                3 -> "फाल्गुन / चैत्र शक $prevFormatted-$baseFormatted"
                4 -> "चैत्र / वैशाख शक $baseFormatted"
                5 -> "वैशाख / ज्येष्ठ शक $baseFormatted"
                6 -> "ज्येष्ठ / आषाढ़ शक $baseFormatted"
                7 -> "आषाढ़ / श्रावण शक $baseFormatted"
                8 -> "श्रावण / भाद्रपद शक $baseFormatted"
                9 -> "भाद्रपद शक $baseFormatted"
                10 -> "भाद्रपद / आश्विन शक $baseFormatted"
                11 -> "आश्विन / कार्तिक शक $baseFormatted"
                12 -> "कार्तिक / मार्गशीर्ष शक $baseFormatted"
                else -> "शक $baseFormatted"
            }
        }

        return when (month) {
            1 -> "पौष / माघ शके $prevFormatted"
            2 -> "माघ / फाल्गुन शके $prevFormatted"
            3 -> "फाल्गुन / चैत्र शके $prevFormatted-$baseFormatted"
            4 -> "चैत्र / वैशाख शके $baseFormatted"
            5 -> "वैशाख / ज्येष्ठ शके $baseFormatted"
            6 -> "ज्येष्ठ / आषाढ शके $baseFormatted"
            7 -> "आषाढ / श्रावण शके $baseFormatted"
            8 -> "श्रावण / भाद्रपद शके $baseFormatted"
            9 -> "भाद्रपद शके $baseFormatted"
            10 -> "भाद्रपद / आश्विन शके $baseFormatted"
            11 -> "आश्विन / कार्तिक शके $baseFormatted"
            12 -> "कार्तिक / मार्गशीर्ष शके $baseFormatted"
            else -> "शके $baseFormatted"
        }
    }

    /**
     * ॲप सुरू होताना बॅकग्राउंड थ्रेडवर (IO Dispatcher) सर्व दिवसांचा डेटा मेमरी कॅशमध्ये लोड करणे
     */
    suspend fun prewarm(years: List<Int> = listOf(2026, 2027)) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val lang = currentLang()
        try {
            val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
            val activeYears = db.calendarDao().getAvailableYearsDirect(lang).ifEmpty { years }
            cachedAvailableYears = activeYears
            for (year in activeYears) {
                val cacheKey = Pair(year, lang)
                if (!daysCacheByYear.containsKey(cacheKey)) {
                    val entities = db.calendarDao().getDaysForYearDirect(year, lang)
                    if (entities.isNotEmpty()) {
                        daysCacheByYear[cacheKey] = entities.map { it.toDomainModel() }
                    }
                }
            }
        } catch (_: Exception) {}
    }

    fun getDaysForYear(year: Int): List<CalendarDay> {
        val lang = currentLang()
        val cacheKey = Pair(year, lang)
        daysCacheByYear[cacheKey]?.let { return it }

        try {
            val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
            val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
            val allYearEntities = if (isMainThread) {
                kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                    db.calendarDao().getDaysForYearDirectSync(year, lang)
                }
            } else {
                db.calendarDao().getDaysForYearDirectSync(year, lang)
            }
            if (allYearEntities.isNotEmpty()) {
                val allYearDays = allYearEntities.map { it.toDomainModel() }
                daysCacheByYear[cacheKey] = allYearDays
                return allYearDays
            }
        } catch (e: Exception) {
            Log.e("CalendarLocalDS", "Room read failed", e)
        }

        return emptyList()
    }

    fun getAllDays(): List<CalendarDay> {
        val years = getAvailableYears()
        return years.flatMap { getDaysForYear(it) }
    }

    fun getDayDetail(date: String): CalendarDay? {
        val parts = date.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull()
            ?: getAvailableYears().firstOrNull()
            ?: 2026
        getDaysForYear(year).firstOrNull { it.date == date }?.let { return it }

        val month = parts.getOrNull(1)?.toIntOrNull() ?: return null
        val dayOfMonth = parts.getOrNull(2)?.toIntOrNull() ?: return null
        val availableYears = getAvailableYears()
        if (year !in availableYears || month !in 1..12) return null
        val maxDays = getDaysInMonth(year, month)
        if (dayOfMonth !in 1..maxDays) return null
        return buildPlaceholderDay(year, month, dayOfMonth)
    }

    fun getMonthData(year: Int, month: Int): MonthCalendarData {
        val lang = currentLang()
        val cacheKey = Triple(year, month, lang)
        monthDataCache[cacheKey]?.let { return it }

        val rawDays = getDaysForYear(year).filter { it.year == year && it.month == month }
        val days = fillMissingMonthDays(year, month, rawDays)
        val monthName = getMonthName(month)
        val shaka = getShakaSamvat(year, month)

        val matrix = buildKalnirnayMatrix(days)

        val monthData = MonthCalendarData(
            monthNumber = month,
            year = year,
            monthNameMarathi = monthName,
            shakaSamvat = shaka,
            allDays = days,
            gridMatrix = matrix
        )
        monthDataCache[cacheKey] = monthData
        return monthData
    }

    private fun enrichDayData(raw: CalendarDay): CalendarDay {
        val holidayName = OFFICIAL_HOLIDAYS_MAP[raw.date]
        if (holidayName != null && currentLang() == com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI) {
            val f1 = raw.festival1?.trim() ?: ""
            val f2 = raw.festival2?.trim() ?: ""
            val f3 = raw.festival3?.trim() ?: ""

            val (newF1, newF2) = when {
                holidayName in f1 || f1 in holidayName -> holidayName to f2
                holidayName in f2 || f2 in holidayName -> holidayName to f1
                holidayName in f3 || f3 in holidayName -> holidayName to f1
                f1.isNotEmpty() && f1 != holidayName -> holidayName to f1
                else -> holidayName to f2
            }

            return raw.copy(
                isHoliday = true,
                festival1 = newF1,
                festival2 = if (newF2.isNotBlank() && newF2 != newF1) newF2 else null,
                sunrise = if (!raw.sunrise.isNullOrBlank()) raw.sunrise else "०६:४५",
                sunset = if (!raw.sunset.isNullOrBlank()) raw.sunset else "१८:३०"
            )
        }

        val defRise = if (currentLang() == com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH) "06:45" else "०६:४५"
        val defSet = if (currentLang() == com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH) "18:30" else "१८:३०"
        return raw.copy(
            sunrise = if (!raw.sunrise.isNullOrBlank()) raw.sunrise else defRise,
            sunset = if (!raw.sunset.isNullOrBlank()) raw.sunset else defSet
        )
    }

    fun getPanchangTable(year: Int): kotlinx.coroutines.flow.Flow<com.marathi.vedcalendar.domain.model.PanchangDoc?> {
        val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
        val lang = currentLang()
        return kotlinx.coroutines.flow.flow {
            db.calendarDao().getPanchangTableJson(year, lang).collect { json ->
                val doc = if (!json.isNullOrBlank()) {
                    try {
                        gson.fromJson(json, com.marathi.vedcalendar.domain.model.PanchangDoc::class.java)
                    } catch (e: Exception) {
                        null
                    }
                } else {
                    null
                }
                emit(doc)
            }
        }
    }

    suspend fun getNextLunarMilestoneDates(currentDate: String): Pair<String?, String?> {
        val lang = currentLang()
        return try {
            val dao = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context).calendarDao()
            val nextPurnima = dao.getNextPurnimaDate(currentDate, lang)
            val nextAmavasya = dao.getNextAmavasyaDate(currentDate, lang)
            if (nextPurnima != null || nextAmavasya != null) {
                nextPurnima to nextAmavasya
            } else {
                findLunarMilestonesInMemory(currentDate)
            }
        } catch (_: Exception) {
            findLunarMilestonesInMemory(currentDate)
        }
    }

    private fun findLunarMilestonesInMemory(currentDate: String): Pair<String?, String?> {
        val futureDays = getAllDays().filter { it.date >= currentDate }.sortedBy { it.date }
        val pDate = futureDays.firstOrNull { d ->
            d.hasPurnima || (d.tithi?.contains("पौर्णिमा") == true) ||
                (d.tithi?.contains("पूर्णिमा") == true) || (d.tithi?.contains("purnima", true) == true)
        }?.date
        val aDate = futureDays.firstOrNull { d ->
            d.hasAmavasya || (d.tithi?.contains("अमावास्या") == true) ||
                (d.tithi?.contains("अमावस्या") == true) || (d.tithi?.contains("amavasya", true) == true)
        }?.date
        return pDate to aDate
    }

    fun clearCache() {
        daysCacheByYear.clear()
        monthDataCache.clear()
        cachedAvailableYears = null
        dataUpdateFlow.tryEmit(Unit)
    }
}
