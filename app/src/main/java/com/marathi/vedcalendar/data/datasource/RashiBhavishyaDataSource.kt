package com.marathi.vedcalendar.data.datasource

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.marathi.vedcalendar.data.local.database.AppDatabase
import kotlinx.coroutines.runBlocking
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap

data class RashiDetail(
    val id: String,
    val nameMarathi: String,
    val nameEnglish: String,
    val symbol: String,
    val rashiSymbolName: String, // मेंढा, बैल, जुळे etc.
    val swami: String,
    val tatva: String,
    val shubhAnk: String,
    val shubhRang: String,
    val prediction: String
)

data class DailyRashiDetail(
    val id: String,
    val nameMarathi: String,
    val nameEnglish: String,
    val symbol: String,
    val rashiSymbolName: String,
    val swami: String,
    val tatva: String,
    val shubhAnk: String,
    val shubhRang: String,
    val shubhDisha: String,
    val prediction: String,
    val career: String,
    val finance: String,
    val family: String
)

data class RashiBhavishyaFile(
    @SerializedName("year") val year: Int = 2026,
    @SerializedName("rashis") val rashis: List<RashiItemJson>? = null
)

data class RashiItemJson(
    @SerializedName("id") val id: String = "",
    @SerializedName("nameMarathi") val nameMarathi: String = "",
    @SerializedName("nameEnglish") val nameEnglish: String = "",
    @SerializedName("symbol") val symbol: String = "",
    @SerializedName("rashiSymbolName") val rashiSymbolName: String = "",
    @SerializedName("swami") val swami: String = "",
    @SerializedName("tatva") val tatva: String = "",
    @SerializedName("shubhAnk") val shubhAnk: String = "",
    @SerializedName("shubhRang") val shubhRang: String = "",
    @SerializedName("monthlyPredictions") val monthlyPredictions: Map<String, String>? = null
)

object RashiBhavishyaDataSource {

    private val monthsMarathi = listOf(
        "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
        "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
    )
    private val monthsEnglish = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val monthsHindi = listOf(
        "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
    )

    val allMonths: List<String>
        get() = when (com.marathi.vedcalendar.util.LanguageManager.getCurrentLanguageOrDefault()) {
            com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH -> monthsEnglish
            com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI -> monthsHindi
            else -> monthsMarathi
        }

    private val gson = Gson()
    private val cacheByYear = ConcurrentHashMap<Pair<Int, String>, RashiBhavishyaFile>()

    private var appContext: Context? = null

    private val rawJsonCacheByYear = ConcurrentHashMap<Pair<Int, String>, String>()

    fun updateRashiJson(year: Int, jsonStr: String, lang: String = com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI) {
        val cacheKey = Pair(year, lang)
        if (jsonStr.isNotBlank()) {
            rawJsonCacheByYear[cacheKey] = jsonStr
            try {
                val file = gson.fromJson(jsonStr, RashiBhavishyaFile::class.java)
                if (file != null) {
                    cacheByYear[cacheKey] = file
                }
            } catch (_: Exception) {}
        }
    }

    fun clearCache() {
        cacheByYear.clear()
        rawJsonCacheByYear.clear()
        cachedAvailableYears = null
    }

    private fun safeText(value: String?, fallback: String = ""): String =
        if (value.isNullOrBlank()) fallback else value

    /**
     * Loads Rashi Bhavishya for the given month and year.
     * Tries Room Database first (populated from encrypted CDN), fallback to assets if available.
     */
    fun getRashiBhavishya(context: Context, monthName: String, year: Int = 2026): List<RashiDetail> {
        appContext = context.applicationContext
        val lang = com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)
        val isEn = lang == com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH
        val isHi = lang == com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI
        val monthIdx = (allMonths.indexOfFirst { monthName.contains(it, ignoreCase = true) }
            .takeIf { it >= 0 }
            ?: monthsMarathi.indexOfFirst { monthName.contains(it) }.takeIf { it >= 0 }
            ?: monthsEnglish.indexOfFirst { monthName.contains(it, ignoreCase = true) }.takeIf { it >= 0 }
            ?: 10).coerceIn(0, allMonths.lastIndex)
        val cleanMonth = allMonths[monthIdx]

        var dbMonthlyJson: Map<String, Any>? = null
        try {
            val fallbackYear = getAvailableYears(context).firstOrNull() ?: year
            val cacheKey = Pair(year, lang)
            val fallbackKey = Pair(fallbackYear, lang)
            val jsonStr = rawJsonCacheByYear[cacheKey] ?: rawJsonCacheByYear[fallbackKey] ?: run {
                val db = AppDatabase.getInstance(context)
                runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                    db.calendarDao().getRashiBhavishyaJson(year, lang)
                        ?: db.calendarDao().getRashiBhavishyaJson(fallbackYear, lang)
                }
            }
            if (!jsonStr.isNullOrBlank()) {
                rawJsonCacheByYear[cacheKey] = jsonStr
                val rootMap = gson.fromJson(jsonStr, Map::class.java)
                @Suppress("UNCHECKED_CAST")
                val monthlyMap = rootMap?.get("monthly") as? Map<String, Any>
                @Suppress("UNCHECKED_CAST")
                dbMonthlyJson = (monthlyMap?.get(cleanMonth)
                    ?: monthlyMap?.get(monthsEnglish[monthIdx])
                    ?: monthlyMap?.get(monthsMarathi[monthIdx])) as? Map<String, Any>
            }
        } catch (e: Exception) {
            Log.w("RashiBhavishyaDS", "Error reading monthly rashi JSON from DB", e)
            com.marathi.vedcalendar.util.CrashReporter.recordNonFatal(e, "RashiBhavishyaDS monthly parse year=$year lang=$lang")
        }

        val dataFile = loadYearData(context, year)
        val defaults = when {
            isEn -> defaultRashiItemsEn
            isHi -> defaultRashiItemsHi
            else -> defaultRashiItems
        }
        val rawRashis = dataFile.rashis.orEmpty()
        val defaultList = if (rawRashis.isNotEmpty()) rawRashis else defaults

        return defaultList.mapIndexed { idx, rashiJson ->
            val fallback = defaults.firstOrNull { it.id == rashiJson.id } ?: defaults[idx % defaults.size]
            val rId = safeText(rashiJson.id, fallback.id)
            val rNameMr = safeText(rashiJson.nameMarathi, fallback.nameMarathi)
            val rNameEn = safeText(rashiJson.nameEnglish, fallback.nameEnglish)
            val rSymbol = safeText(rashiJson.symbol, fallback.symbol)
            val rSymbolName = safeText(rashiJson.rashiSymbolName, fallback.rashiSymbolName)
            val rSwami = safeText(rashiJson.swami, fallback.swami)
            val rTatva = safeText(rashiJson.tatva, fallback.tatva)
            val rAnk = safeText(rashiJson.shubhAnk, fallback.shubhAnk)
            val rRang = safeText(rashiJson.shubhRang, fallback.shubhRang)

            @Suppress("UNCHECKED_CAST")
            val rashiOverride = (dbMonthlyJson?.get(rNameMr)
                ?: dbMonthlyJson?.get(rNameEn)
                ?: dbMonthlyJson?.get(rId)) as? Map<String, Any>

            val pred = rashiOverride?.get("pred")?.toString()?.takeIf { it.isNotBlank() }
                ?: rashiJson.monthlyPredictions?.get(cleanMonth)?.takeIf { it.isNotBlank() }
                ?: rashiJson.monthlyPredictions?.get(monthsEnglish[monthIdx])?.takeIf { it.isNotBlank() }
                ?: if (isEn) {
                    "Planetary positions in $cleanMonth $year favor steady progress. Hard work will bring positive outcomes and financial planning will keep things balanced."
                } else if (isHi) {
                    "$cleanMonth $year में ग्रहों की स्थिति अनुकूल रहेगी। आपके परिश्रम का उत्तम फल प्राप्त होगा। आर्थिक योजना व्यवस्थित रखें।"
                } else {
                    "$cleanMonth $year महिन्यात ग्रहमानाची अनुकूल साथ लाभेल. परिश्रमाला चांगले फळ मिळेल. आर्थिक नियोजन व्यवस्थित ठेवावे."
                }

            val finalSwami = rashiOverride?.get("swami")?.toString()?.takeIf { it.isNotBlank() } ?: rSwami
            val finalTatva = rashiOverride?.get("tatva")?.toString()?.takeIf { it.isNotBlank() } ?: rTatva
            val finalAnk = rashiOverride?.get("shubhAnk")?.toString()?.takeIf { it.isNotBlank() } ?: rAnk
            val finalRang = rashiOverride?.get("shubhRang")?.toString()?.takeIf { it.isNotBlank() } ?: rRang

            RashiDetail(
                id = rId,
                nameMarathi = rNameMr,
                nameEnglish = rNameEn,
                symbol = rSymbol,
                rashiSymbolName = rSymbolName,
                swami = finalSwami,
                tatva = finalTatva,
                shubhAnk = finalAnk,
                shubhRang = finalRang,
                prediction = pred
            )
        }
    }

    private val defaultRashiItems = listOf(
        RashiItemJson("mesh", "मेष", "Aries", "♈", "मेंढा", "मंगळ", "अग्नी", "९", "लाल", null),
        RashiItemJson("vrushabh", "वृषभ", "Taurus", "♉", "बैल", "शुक्र", "पृथ्वी", "६", "पांढरा/गुलाबी", null),
        RashiItemJson("mithun", "मिथुन", "Gemini", "♊", "जुळे", "बुध", "वायू", "५", "हिरवा", null),
        RashiItemJson("kark", "कर्क", "Cancer", "♋", "खेकडा", "चंद्र", "जल", "२", "पांढरा/मोती", null),
        RashiItemJson("simha", "सिंह", "Leo", "♌", "सिंह", "सूर्य", "अग्नी", "१", "केशरी/सोनेरी", null),
        RashiItemJson("kanya", "कन्या", "Virgo", "♍", "देवकन्या", "बुध", "पृथ्वी", "५", "हिरवा/पिवळा", null),
        RashiItemJson("tula", "तूळ", "Libra", "♎", "तराजू", "शुक्र", "वायू", "६", "गुलाबी/पांढरा", null),
        RashiItemJson("vrushchik", "वृश्चिक", "Scorpio", "♏", "विंचू", "मंगळ", "जल", "९", "गडद लाल", null),
        RashiItemJson("dhanu", "धनु", "Sagittarius", "♐", "धनुर्धारी", "गुरू", "अग्नी", "३", "पिवळा", null),
        RashiItemJson("makar", "मकर", "Capricorn", "♑", "मकर", "शनी", "पृथ्वी", "८", "काळा/गडद निळा", null),
        RashiItemJson("kumbh", "कुंभ", "Aquarius", "♒", "कळस", "शनी", "वायू", "८", "जांभळा/आसमानी", null),
        RashiItemJson("meen", "मीन", "Pisces", "♓", "मासे", "गुरू", "जल", "३", "हळदी पिवळा", null)
    )

    private val defaultRashiItemsEn = listOf(
        RashiItemJson("mesh", "Aries", "Aries", "♈", "Ram", "Mars", "Fire", "9", "Red", null),
        RashiItemJson("vrushabh", "Taurus", "Taurus", "♉", "Bull", "Venus", "Earth", "6", "White / Pink", null),
        RashiItemJson("mithun", "Gemini", "Gemini", "♊", "Twins", "Mercury", "Air", "5", "Green", null),
        RashiItemJson("kark", "Cancer", "Cancer", "♋", "Crab", "Moon", "Water", "2", "White / Pearl", null),
        RashiItemJson("simha", "Leo", "Leo", "♌", "Lion", "Sun", "Fire", "1", "Orange / Gold", null),
        RashiItemJson("kanya", "Virgo", "Virgo", "♍", "Maiden", "Mercury", "Earth", "5", "Green / Yellow", null),
        RashiItemJson("tula", "Libra", "Libra", "♎", "Scales", "Venus", "Air", "6", "Pink / White", null),
        RashiItemJson("vrushchik", "Scorpio", "Scorpio", "♏", "Scorpion", "Mars", "Water", "9", "Deep Red", null),
        RashiItemJson("dhanu", "Sagittarius", "Sagittarius", "♐", "Archer", "Jupiter", "Fire", "3", "Yellow", null),
        RashiItemJson("makar", "Capricorn", "Capricorn", "♑", "Sea-Goat", "Saturn", "Earth", "8", "Black / Navy", null),
        RashiItemJson("kumbh", "Aquarius", "Aquarius", "♒", "Water-Bearer", "Saturn", "Air", "8", "Purple / Sky Blue", null),
        RashiItemJson("meen", "Pisces", "Pisces", "♓", "Fish", "Jupiter", "Water", "3", "Turmeric Yellow", null)
    )

    private val defaultRashiItemsHi = listOf(
        RashiItemJson("mesh", "मेष", "Aries", "♈", "मेड़ा", "मंगल", "अग्नि", "९", "लाल", null),
        RashiItemJson("vrushabh", "वृषभ", "Taurus", "♉", "बैल", "शुक्र", "पृथ्वी", "६", "सफेद/गुलाबी", null),
        RashiItemJson("mithun", "मिथुन", "Gemini", "♊", "जुड़वां", "बुध", "वायु", "५", "हरा", null),
        RashiItemJson("kark", "कर्क", "Cancer", "♋", "केकड़ा", "चंद्र", "जल", "२", "सफेद/मोती", null),
        RashiItemJson("simha", "सिंह", "Leo", "♌", "सिंह", "सूर्य", "अग्नि", "१", "केसरिया/सुनहरा", null),
        RashiItemJson("kanya", "कन्या", "Virgo", "♍", "कन्या", "बुध", "पृथ्वी", "५", "हरा/पीला", null),
        RashiItemJson("tula", "तुला", "Libra", "♎", "तराजू", "शुक्र", "वायु", "६", "गुलाबी/सफेद", null),
        RashiItemJson("vrushchik", "वृश्चिक", "Scorpio", "♏", "बिच्छू", "मंगल", "जल", "९", "गहरा लाल", null),
        RashiItemJson("dhanu", "धनु", "Sagittarius", "♐", "धनुर्धारी", "गुरु", "अग्नि", "३", "पीला", null),
        RashiItemJson("makar", "मकर", "Capricorn", "♑", "मगर", "शनि", "पृथ्वी", "८", "काला/गहरा नीला", null),
        RashiItemJson("kumbh", "कुंभ", "Aquarius", "♒", "कलश", "शनि", "वायु", "८", "बैंगनी/आसमानी", null),
        RashiItemJson("meen", "मीन", "Pisces", "♓", "मछली", "गुरु", "जल", "३", "हल्दी पीला", null)
    )

    @Volatile
    private var cachedAvailableYears: List<Int>? = null

    /**
     * ॲप सुरू होताना बॅकग्राउंड थ्रेडवर (IO Dispatcher) राशी भविष्य डेटा मेमरीमध्ये प्री-वॉर्म करणे
     */
    suspend fun prewarm(context: Context, years: List<Int> = listOf(2026, 2027)) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val lang = com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)
        try {
            val db = AppDatabase.getInstance(context)
            val activeYears = db.calendarDao().getAvailableYearsDirect(lang).ifEmpty { years }
            for (year in activeYears) {
                val cacheKey = Pair(year, lang)
                if (!cacheByYear.containsKey(cacheKey)) {
                    val json = db.calendarDao().getRashiBhavishyaJson(year, lang)
                    if (!json.isNullOrBlank()) {
                        rawJsonCacheByYear[cacheKey] = json
                        val file = gson.fromJson(json, RashiBhavishyaFile::class.java)
                        if (file != null) {
                            cacheByYear[cacheKey] = file
                        }
                    }
                }
            }
        } catch (_: Exception) {}
    }

    suspend fun getRashiBhavishyaSuspend(context: Context, monthName: String, year: Int = 2026): List<RashiDetail> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            prewarm(context, listOf(year))
            getRashiBhavishya(context, monthName, year)
        }
    }

    suspend fun getDailyRashiBhavishyaSuspend(
        context: Context,
        calendar: java.util.Calendar = java.util.Calendar.getInstance()
    ): List<DailyRashiDetail> {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            prewarm(context, listOf(calendar.get(java.util.Calendar.YEAR)))
            getDailyRashiBhavishya(context, calendar)
        }
    }

    fun getAvailableYears(context: Context): List<Int> {
        cachedAvailableYears?.let { return it }
        val lang = com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)
        return try {
            val db = AppDatabase.getInstance(context)
            val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
            val dbYears = if (isMainThread) {
                runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                    db.calendarDao().getAvailableYearsDirectSync(lang)
                }
            } else {
                db.calendarDao().getAvailableYearsDirectSync(lang)
            }
            val syncedYears = com.marathi.vedcalendar.data.remote.CalendarSyncManager.getSyncedActiveYears(context, lang)
            val combined = (dbYears + syncedYears).distinct().sorted()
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

    private fun loadYearData(context: Context, year: Int): RashiBhavishyaFile {
        val lang = com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)
        val cacheKey = Pair(year, lang)
        cacheByYear[cacheKey]?.let { return it }

        // 1. Try Room Database first
        try {
            val json = rawJsonCacheByYear[cacheKey] ?: run {
                val db = AppDatabase.getInstance(context)
                runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                    db.calendarDao().getRashiBhavishyaJson(year, lang)
                }
            }
            if (!json.isNullOrBlank()) {
                rawJsonCacheByYear[cacheKey] = json
                val file = gson.fromJson(json, RashiBhavishyaFile::class.java)
                if (file != null && !file.rashis.isNullOrEmpty()) {
                    cacheByYear[cacheKey] = file
                    return file
                }
            }
        } catch (e: Exception) {
            Log.e("RashiBhavishyaDS", "Error reading Rashi Bhavishya from Room DB", e)
        }

        // 2. Fallback to assets if file exists
        val fileName = "rashi_bhavishya_$year.json"
        try {
            context.assets.open(fileName).use { inputStream ->
                InputStreamReader(inputStream, "UTF-8").use { reader ->
                    val file = gson.fromJson(reader, RashiBhavishyaFile::class.java)
                    if (file != null) {
                        cacheByYear[cacheKey] = file
                        return file
                    }
                }
            }
        } catch (_: Exception) {}

        return RashiBhavishyaFile(year, emptyList())
    }

    /**
     * आजचे दैनिक राशीभविष्य (केवळ २०२६ साठी अधिकृत व शुभ ग्रहाधारित मार्गदर्शक)
     */
    fun getDailyRashiBhavishya(
        context: Context? = null,
        calendar: java.util.Calendar = java.util.Calendar.getInstance()
    ): List<DailyRashiDetail> {
        if (context != null) appContext = context.applicationContext

        val dayOfYear = calendar.get(java.util.Calendar.DAY_OF_YEAR)
        val year = calendar.get(java.util.Calendar.YEAR)

        val lang = appContext?.let { com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(it) }
            ?: com.marathi.vedcalendar.util.LanguageManager.getCurrentLanguageOrDefault()

        @Suppress("UNCHECKED_CAST")
        var dbDailyJson: Map<String, Any>? = null
        try {
            val fallbackYear = appContext?.let { getAvailableYears(it).firstOrNull() } ?: year
            val cacheKey = Pair(year, lang)
            val fallbackKey = Pair(fallbackYear, lang)
            val jsonStr = rawJsonCacheByYear[cacheKey] ?: rawJsonCacheByYear[fallbackKey] ?: run {
                if (appContext != null) {
                    val db = AppDatabase.getInstance(appContext!!)
                    runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                        db.calendarDao().getRashiBhavishyaJson(year, lang)
                            ?: db.calendarDao().getRashiBhavishyaJson(fallbackYear, lang)
                    }
                } else null
            }
            if (!jsonStr.isNullOrBlank()) {
                rawJsonCacheByYear[cacheKey] = jsonStr
                val rootMap = gson.fromJson(jsonStr, Map::class.java)
                @Suppress("UNCHECKED_CAST")
                dbDailyJson = rootMap?.get("daily") as? Map<String, Any>
            }
        } catch (e: Exception) {
            Log.w("RashiBhavishyaDS", "Error reading daily rashi JSON from DB", e)
            com.marathi.vedcalendar.util.CrashReporter.recordNonFatal(e, "RashiBhavishyaDS daily parse year=$year lang=$lang")
        }

        val rashiConfigs = listOf(
            DailyConfig("mesh", "मेष", "Aries", "♈", "मेंढा", "मंगळ", "अग्नी", "९", "लाल", "पूर्व",
                listOf(
                    "आजचा दिवस ऊर्जा आणि आत्मविश्वासाने भरलेला असेल. अडकलेली कामे गती घेतील. सहकाऱ्यांचे उत्तम सहकार्य लाभेल.",
                    "नवीन संधी चालून येतील. उत्साहाच्या भरात घाईगडबडीने निर्णय घेणे टाळा. संध्याकाळी शुभवार्ता मिळण्याची शक्यता आहे.",
                    "कामाच्या ठिकाणी तुमचा प्रभाव वाढेल. वरिष्ठांचे मार्गदर्शन फायदेशीर ठरेल. आरोग्य उत्तम राहील."
                ),
                listOf("नोकरीत पदोन्नती किंवा नवीन जबाबदारीचे योग आहेत.", "व्यावसायिकांना नवीन ग्राहक व चांगला नफा मिळेल."),
                listOf("आर्थिक बाजू भक्कम राहील. अचानक धनलाभाची शक्यता आहे.", "खर्च नियंत्रणात ठेवा, बचतीवर भर द्या."),
                listOf("कुटुंबात आनंदाचे वातावरण राहील. जोडीदाराची उत्तम साथ लाभेल.", "भावंडांशी संवाद वाढेल, घरात शुभकार्य ठरेल.")
            ),
            DailyConfig("vrushabh", "वृषभ", "Taurus", "♉", "बैल", "शुक्र", "पृथ्वी", "६", "पांढरा/गुलाबी", "आग्नेय",
                listOf(
                    "आज मन प्रसन्न व शांत राहील. कला, संगीत किंवा सर्जनशील क्षेत्रात यश लाभेल. आर्थिक बाबतीत सावधगिरी बाळगा.",
                    "महत्त्वाच्या कामांमध्ये यश मिळेल. मित्रांचा सल्ला मोलाचा ठरेल. घरामध्ये शांतता राखण्याचा प्रयत्न करा.",
                    "व्यावसायिक भागीदारांशी सामंजस्य ठेवा. रखडलेली आर्थिक येणी वसूल होण्याची शक्यता आहे."
                ),
                listOf("कामात संयम ठेवा, कामाचे कौतुक होईल.", "व्यवसायात नवीन प्रकल्पाचा शुभारंभ यशस्वी ठरेल."),
                listOf("विलासी वस्तूंवर खर्च होऊ शकतो, बजेट पाळा.", "स्थिर उत्पन्नाचे नवीन स्रोत सापडतील."),
                listOf("दांपत्य जीवनात गोडवा वाढेल.", "वडिलधाऱ्यांचे आशीर्वाद लाभतील, मानसिक समाधान लाभेल.")
            ),
            DailyConfig("mithun", "मिथुन", "Gemini", "♊", "जुळे", "बुध", "वायू", "५", "हिरवा", "उत्तर",
                listOf(
                    "आज तुमच्या संवाद कौशल्याने अवघड कामे सोपी होतील. बौद्धिक चर्चेत मान-सन्मान मिळेल. प्रवास घडण्याचे योग आहेत.",
                    "कामाचा ताण जाणवला तरी कामे वेळेवर पूर्ण होतील. मित्रांसोबत सुखद वेळ व्यतीत होईल.",
                    "नवीन लोकांशी परिचय फायदेशीर ठरेल. आरोग्याची काळजी घ्या, आहारावर नियंत्रण ठेवा."
                ),
                listOf("मीडिया, आयटी व शिक्षणातील लोकांना उत्तम यश.", "नवीन व्यावसायिक करारांवर स्वाक्षरी होऊ शकते."),
                listOf("आर्थिक स्थिती चांगली राहील. गुंतवणूक विचारपूर्वक करा.", "अनावश्यक खरेदी टाळा, नफ्याची संधी मिळेल."),
                listOf("कुटुंबासोबत प्रवासाचे नियोजन ठरेल.", "मुलांच्या प्रगतीमुळे मन समाधानी राहील.")
            ),
            DailyConfig("kark", "कर्क", "Cancer", "♋", "खेकडा", "चंद्र", "जल", "२", "पांढरा/मोती", "वायव्य",
                listOf(
                    "आज भावूक निर्णय घेणे टाळा. आध्यात्मिक कार्याकडे ओढ राहील. जुन्या मित्रांची भेट आनंददायी ठरेल.",
                    "कामात एकाग्रता ठेवा, कामाचा ताण कमी होईल. आर्थिक लाभाचे योग जुळून येत आहेत.",
                    "घरगुती जबाबदाऱ्या वाढतील, पण त्या आनंदाने पार पाडाल. आईचे आशीर्वाद लाभतील."
                ),
                listOf("कामाच्या ठिकाणी संयमाने वागा, सकारात्मक बदल घडेल.", "भागीदारी व्यवसायात पारदर्शकता ठेवा."),
                listOf("आर्थिक व्यवहार सुरळीत होतील. गुंतवणुकीवर चांगला परतावा.", "अपेक्षित धनलाभ होईल."),
                listOf("कुटुंबात सलोखा राहील. जोडीदाराच्या भावनांचा आदर करा.", "घरात धार्मिक वातावरणाचा लाभ होईल.")
            ),
            DailyConfig("simha", "सिंह", "Leo", "♌", "सिंह", "सूर्य", "अग्नी", "१", "केशरी/सोनेरी", "पूर्व",
                listOf(
                    "आज तुमचे नेतृत्व गुण उजळून निघतील. समाजात मान-प्रतिष्ठा वाढेल. प्रशासकीय कामात मोठे यश लाभेल.",
                    "आत्मविश्वासाने पाऊल उचला, यश निश्चित मिळेल. विरोधक माघार घेतील.",
                    "नवीन प्रकल्पाची सुरुवात करण्यासाठी आजचा दिवस अत्यंत अनुकूल आहे. उत्साह टिकवून ठेवा."
                ),
                listOf("वरिष्ठ अधिकाऱ्यांचे विशेष सहकार्य लाभेल.", "मोठ्या व्यवसायात गुंतवणुकीचे सकारात्मक फळ मिळेल."),
                listOf("आर्थिक लाभ उत्तम होईल. जुनी येणी परत मिळतील.", "धार्मिक कार्यावर खर्च होईल, समाधान लाभेल."),
                listOf("कुटुंबाचा पाठिंबा मिळेल. वडील किंवा मोठ्या व्यक्तींचे सहकार्य.", "घरात उत्साही व मंगलमय वातावरण राहील.")
            ),
            DailyConfig("kanya", "कन्या", "Virgo", "♍", "कुमारी", "बुध", "पृथ्वी", "५", "हिरवा/पिवळा", "दक्षिण",
                listOf(
                    "आज नियोजनबद्ध कामांना यश येईल. बारकावे लक्षात ठेवून कामे केल्यास मोठा फायदा होईल. आरोग्याकडे दुर्लक्ष करू नका.",
                    "विद्यार्थ्यांसाठी उत्तम दिवस. अभ्यासात प्रगती होईल. कामाचा व्याप वाढेल पण समाधान मिळेल.",
                    "आर्थिक शिस्त पाळल्यास भविष्यातील अडचणी दूर होतील. सकारात्मक विचार ठेवा."
                ),
                listOf("अकाउंट्स, रिसर्च व तांत्रिक कामात विशेष प्राविण्य.", "कष्टाचे फळ नक्की मिळेल, संयम बाळगा."),
                listOf("पैशांचे नियोजन यशस्वी ठरेल. अचानक खर्चावर नियंत्रण राहील.", "बँकिंग व कर्जाचे प्रश्न सुटतील."),
                listOf("नातेवाईकांकडून सहकार्य मिळेल.", "घरातील सदस्यांचे मत जाणून घेऊन निर्णय घ्या.")
            ),
            DailyConfig("tula", "तूळ", "Libra", "♎", "तराजू", "शुक्र", "वायू", "६", "पांढरा/निळा", "पश्चिम",
                listOf(
                    "आज निर्णय घेताना संतुलन राखा. भागीदारीच्या कामात यश मिळेल. सामाजिक कार्यात सक्रिय सहभाग राहील.",
                    "सौंदर्य व कलात्मक गोष्टींकडे कल वाढेल. मन प्रसन्न ठेवणाऱ्या घटना घडतील.",
                    "कायदेशीर बाबी किंवा वाद सामोपचाराने मिटतील. जोडीदाराशी सुसंवाद ठेवा."
                ),
                listOf("सहकाऱ्यांसोबत समन्वयाने काम केल्यास मोठे यश.", "कला, डिझायनिंग व व्यापारात भरभराट."),
                listOf("उत्पन्नाचे नवे मार्ग खुले होतील.", "आर्थिक संतुलन उत्तम राहील, बचत वाढेल."),
                listOf("दांपत्य जीवनात सुख-शांती लाभेल.", "मित्रांचे मोलाचे सहकार्य लाभेल.")
            ),
            DailyConfig("vrushchik", "वृश्चिक", "Scorpio", "♏", "विंचू", "मंगळ", "जल", "९", "गडद लाल", "उत्तर",
                listOf(
                    "आज दृढनिश्चय आणि साहसाने कठीण कामे पूर्ण कराल. गूढ व संशोधनात्मक विषयांत रुची वाढेल.",
                    "गोपनीयता बाळगा, स्वतःच्या योजना कोणाशीही लगेच सांगू नका. कामात प्रगती होईल.",
                    "राग आणि उतावळेपणावर नियंत्रण ठेवा. संध्याकाळ आनंदात व्यतीत होईल."
                ),
                listOf("स्पर्धेत विजय मिळेल. आव्हानात्मक जबाबदाऱ्या यशस्वीपणे पार पाडाल.", "उद्योग-धंद्यात विस्तार संभवतो."),
                listOf("अपेक्षित आर्थिक स्त्रोत बळकट होतील.", "जमीन किंवा मालमत्तेच्या व्यवहारातून नफा संभवतो."),
                listOf("कुटुंबातील सदस्यांची काळजी घ्या.", "जोडीदाराच्या विश्वासाने मनोधैर्य वाढेल.")
            ),
            DailyConfig("dhanu", "धनु", "Sagittarius", "♐", "धनुर्धारी", "गुरू", "अग्नी", "३", "पिवळा", "ईशान्य",
                listOf(
                    "आज नशिबाची भक्कम साथ लाभेल. दूरवरच्या प्रवासाचे योग जुळून येतील. गुरुजनांचे आशीर्वाद फलदायी ठरतील.",
                    "धार्मिक व सामाजिक कार्यात सहभाग वाढेल. सकारात्मक ऊर्जेचा संचार राहील.",
                    "उच्च शिक्षणासाठी प्रयत्न करणाऱ्यांना शुभवार्ता मिळेल. आत्मविश्वास द्विगुणीत होईल."
                ),
                listOf("नोकरीत बढती किंवा बदलीचे अनुकूल योग.", "सल्लागार व शैक्षणिक क्षेत्रातील व्यक्तींना विशेष लाभ."),
                listOf("आर्थिक वृद्धी होईल. गुंतवणुकीतून दीर्घकालीन फायदा.", "दानधर्म व सत्पात्री खर्चाचे योग."),
                listOf("घरात मांगल्याचे वातावरण राहील. मुलांकडून आनंदवार्ता.", "वडिलधाऱ्यांशी गोड संवाद लाभेल.")
            ),
            DailyConfig("makar", "मकर", "Capricorn", "♑", "मकर", "शनी", "पृथ्वी", "८", "काळा/गडद निळा", "दक्षिण",
                listOf(
                    "आज कष्टाला योग्य प्रतिष्ठा मिळेल. संयम आणि शिस्तीने कामे मार्गी लागतील. कामावर पूर्ण लक्ष केंद्रित करा.",
                    "वरिष्ठांकडून कामाची दखल घेतली जाईल. जबाबदाऱ्या वाढतील पण त्या समर्थपणे पेलू शकाल.",
                    "आरोग्य सामान्य राहील, पुरेशी विश्रांती घ्या. नकारात्मक विचारांना दूर ठेवा."
                ),
                listOf("दीर्घकालीन कामांचा पाया रचण्यासाठी चांगला दिवस.", "मॅनेजमेंट व बांधकाम क्षेत्रातील लोकांना लाभ."),
                listOf("काटकसर आणि योग्य नियोजनामुळे आर्थिक स्थिरता.", "जुनी कर्जे फेडण्यात यश मिळेल."),
                listOf("कुटुंबातील मोठ्या व्यक्तींचे मार्गदर्शन मिळेल.", "घरगुती शांतता राखा, वाद टाळा.")
            ),
            DailyConfig("kumbh", "कुंभ", "Aquarius", "♒", "कुंभ", "शनी", "वायू", "८", "जांभळा/आसमानी", "पश्चिम",
                listOf(
                    "आज नाविन्यपूर्ण विचार मनात येतील. सामाजिक किंवा मित्रमंडळीत लोकप्रिय व्हाल. तंत्रज्ञानात गती लाभेल.",
                    "मानसिक समाधान आणि शांतता लाभेल. समाजोपयोगी कामात रस घ्याल.",
                    "अचानक घडणाऱ्या घटना फायदेशीर ठरतील. नवीन कामाची प्रेरणा मिळेल."
                ),
                listOf("ग्रुप प्रोजेक्ट्स आणि टीमवर्कमध्ये उत्कृष्ट कामगिरी.", "स्टार्टअप किंवा नवीन कल्पनांना चांगला प्रतिसाद."),
                listOf("आर्थिक स्थिती समाधानकारक राहील. अचानक लाभ संभवतो.", "भविष्यासाठी सुरक्षित गुंतवणूक करा."),
                listOf("मित्र आणि नातेवाईकांचा उत्तम पाठिंबा.", "घरात प्रेमळ व मोकळे वातावरण राहील.")
            ),
            DailyConfig("meen", "मीन", "Pisces", "♓", "मासे", "गुरू", "जल", "३", "हळदी पिवळा", "ईशान्य",
                listOf(
                    "आज मन शांत व समाधानी राहील. आध्यात्मिक अनुभूती आणि अंतःप्रेरणेने कामे कराल. परोपकाराची भावना राहील.",
                    "सृजनशीलता आणि कलेत आनंद मिळेल. लोकांचे सहकार्य सहज प्राप्त होईल.",
                    "आर्थिक बाबतीत देवाणघेवाण करताना सतर्क राहा. आरोग्य चांगले राहील."
                ),
                listOf("शैक्षणिक, वैद्यकीय व सेवाभावी क्षेत्रातील व्यक्तींना यश.", "कामात सहकाऱ्यांचे सौहार्द लाभेल."),
                listOf("आर्थिक ओघ निरंतर राहील. खर्चावर योग्य ताळा ठेवा.", "अनपेक्षित देणगी किंवा सन्मान शक्य."),
                listOf("कुटुंबात स्नेह व आपुलकीचे वातावरण राहील.", "जोडीदारासोबत सुखद संवाद घडेल.")
            )
        )

        val rashiConfigsEn = listOf(
            DailyConfig("mesh", "Aries", "Aries", "♈", "Ram", "Mars", "Fire", "9", "Red", "East",
                listOf("A day filled with energy and confidence. Pending tasks will gain momentum with good support from colleagues.", "New opportunities may arise. Avoid hasty decisions and stay focused on your priorities."),
                listOf("Good prospects for recognition or new responsibilities at work.", "Business owners can expect steady progress and new leads."),
                listOf("Financial stability remains strong; avoid impulsive spending.", "Plan investments carefully for long-term gains."),
                listOf("Warmth and harmony at home; enjoy meaningful time with loved ones.", "Support from family members keeps spirits high.")
            ),
            DailyConfig("vrushabh", "Taurus", "Taurus", "♉", "Bull", "Venus", "Earth", "6", "White/Pink", "South-East",
                listOf("A calm and pleasant day ahead. Creative pursuits will bring satisfaction; stay mindful in financial matters.", "Steady efforts lead to success in important tasks. Helpful advice from friends proves valuable."),
                listOf("Patience at the workplace brings appreciation.", "New initiatives and collaborations progress smoothly."),
                listOf("Keep discretionary expenses in check to maintain your budget.", "Consistent income keeps finances comfortable."),
                listOf("Harmony in relationships and peaceful atmosphere at home.", "Elders' blessings bring peace of mind.")
            ),
            DailyConfig("mithun", "Gemini", "Gemini", "♊", "Twins", "Mercury", "Air", "5", "Green", "North",
                listOf("Your communication skills help resolve tricky matters smoothly today. Short travel is possible.", "Even with a busy schedule, tasks finish on time. Pleasant moments with friends lift your mood."),
                listOf("Great day for professionals in media, IT, and education.", "Productive discussions can lead to promising agreements."),
                listOf("Finances stay balanced; evaluate options before committing funds.", "Avoid unnecessary purchases today."),
                listOf("Family plans and light conversations bring joy.", "Good news related to younger family members.")
            ),
            DailyConfig("kark", "Cancer", "Cancer", "♋", "Crab", "Moon", "Water", "2", "White/Pearl", "North-West",
                listOf("Avoid emotional decisions today. Spiritual or reflective activities bring peace. Reconnecting with an old friend delights you.", "Stay focused at work; steady routine reduces stress."),
                listOf("Diplomatic handling of workplace matters yields positive results.", "Maintain transparency in partnerships."),
                listOf("Financial dealings run smoothly; steady returns on savings.", "Planned expenses stay well within reach."),
                listOf("Affection and understanding prevail at home.", "A calm and supportive family environment keeps you grounded.")
            ),
            DailyConfig("simha", "Leo", "Leo", "♌", "Lion", "Sun", "Fire", "1", "Saffron/Gold", "East",
                listOf("Leadership qualities shine today. Recognition and respect grow in your social and professional circles.", "Move forward with confidence; obstacles clear naturally."),
                listOf("Strong support from seniors and mentors at work.", "Favorable day for expanding business plans."),
                listOf("Good financial inflow and recovery of pending dues.", "Spending on meaningful causes brings satisfaction."),
                listOf("Strong backing from family and elders.", "Cheerful and vibrant atmosphere at home.")
            ),
            DailyConfig("kanya", "Virgo", "Virgo", "♍", "Maiden", "Mercury", "Earth", "5", "Green/Yellow", "South",
                listOf("Well-planned tasks succeed today. Attention to detail brings clear rewards; take care of rest and diet.", "Productive day for students and learners."),
                listOf("Analytical, technical, and financial tasks progress well.", "Consistent effort pays off steadily."),
                listOf("Smart budgeting prevents unexpected outlays.", "Banking and paperwork settle smoothly."),
                listOf("Helpful support from relatives and close friends.", "Discuss decisions openly with family members.")
            ),
            DailyConfig("tula", "Libra", "Libra", "♎", "Scales", "Venus", "Air", "6", "White/Blue", "West",
                listOf("Maintain balance in every decision today. Teamwork and partnerships bring rewarding outcomes.", "Interest in art, beauty, and creative hobbies increases."),
                listOf("Collaborative efforts lead to strong accomplishments.", "Design, trade, and client-facing roles thrive."),
                listOf("New avenues for income may open up.", "Financial balance remains healthy with steady savings."),
                listOf("Peace and sweetness in personal relationships.", "Supportive friends stand by you.")
            ),
            DailyConfig("vrushchik", "Scorpio", "Scorpio", "♏", "Scorpion", "Mars", "Water", "9", "Deep Red", "North",
                listOf("Determination and courage help you complete challenging tasks. Research and deep study feel rewarding.", "Keep plans private until they take shape."),
                listOf("You handle competitive or demanding tasks effectively.", "Business growth looks encouraging."),
                listOf("Financial resources strengthen steadily.", "Property or long-term asset discussions look favorable."),
                listOf("Care and attentiveness toward family needs strengthen bonds.", "Trust in close relationships boosts morale.")
            ),
            DailyConfig("dhanu", "Sagittarius", "Sagittarius", "♐", "Archer", "Jupiter", "Fire", "3", "Yellow", "North-East",
                listOf("Fortune favors your efforts today. Travel or higher learning brings positive momentum.", "Positive energy guides your social and spiritual interests."),
                listOf("Favorable developments in career or advisory roles.", "Mentorship and teaching efforts receive appreciation."),
                listOf("Financial growth and wise long-term investments.", "Generous and purposeful spending brings peace."),
                listOf("Joyful moments and warm conversations at home.", "Good news from children or younger relatives.")
            ),
            DailyConfig("makar", "Capricorn", "Capricorn", "♑", "Crocodile", "Saturn", "Earth", "8", "Black/Dark Blue", "South",
                listOf("Hard work earns due respect today. Discipline and patience keep everything on track.", "Prioritize rest alongside responsibilities."),
                listOf("Good day to lay the foundation for long-term projects.", "Management and operations tasks flow steadily."),
                listOf("Prudent saving keeps finances secure.", "Progress on clearing old obligations."),
                listOf("Guidance from senior family members helps.", "Keep household discussions calm and constructive.")
            ),
            DailyConfig("kumbh", "Aquarius", "Aquarius", "♒", "Water Bearer", "Saturn", "Air", "8", "Purple/Sky Blue", "West",
                listOf("Fresh, innovative ideas spark today. Technology and group collaborations move quickly.", "Mental clarity and peace keep you productive."),
                listOf("Strong performance in team projects and creative problem-solving.", "New concepts receive encouraging feedback."),
                listOf("Satisfactory financial flow; focus on safe savings.", "Unexpected small gains are possible."),
                listOf("Great support from friends and social circle.", "Open and friendly environment at home.")
            ),
            DailyConfig("meen", "Pisces", "Pisces", "♓", "Fishes", "Jupiter", "Water", "3", "Turmeric Yellow", "North-East",
                listOf("Peace of mind and intuition guide you well today. Creative and compassionate acts bring fulfillment.", "Stay attentive during financial transactions."),
                listOf("Success for those in education, healthcare, and service fields.", "Cordial cooperation from coworkers."),
                listOf("Steady income flow; keep track of routine expenses.", "Appreciation or small rewards may come your way."),
                listOf("Affection and warmth surround family life.", "Pleasant conversations strengthen close bonds.")
            )
        )

        val rashiConfigsHi = listOf(
            DailyConfig("mesh", "मेष", "Aries", "♈", "मेड़ा", "मंगल", "अग्नि", "९", "लाल", "पूर्व",
                listOf(
                    "आज का दिन ऊर्जा और आत्मविश्वास से भरा रहेगा। रुके हुए कार्य गति पकड़ेंगे और सहकर्मियों का उत्तम सहयोग मिलेगा।",
                    "नए अवसर प्राप्त होंगे। उत्साह में जल्दबाज़ी से निर्णय लेने से बचें। शाम को शुभ समाचार मिल सकता है।"
                ),
                listOf("कार्यक्षेत्र में आपकी मेहनत की सराहना होगी। नई ज़िम्मेदारियां मिल सकती हैं।", "व्यवसाय में लाभदायक अवसर प्राप्त होंगे।"),
                listOf("आर्थिक स्थिति मज़बूत रहेगी। अचानक धन लाभ के योग हैं।", "खर्च पर नियंत्रण रखें, बचत में वृद्धि होगी।"),
                listOf("परिवार में सुख-शांति का वातावरण रहेगा। जीवनसाथी का भरपूर सहयोग मिलेगा।", "घर में मेहमानों का आगमन हो सकता है।")
            ),
            DailyConfig("vrushabh", "वृषभ", "Taurus", "♉", "बैल", "शुक्र", "पृथ्वी", "६", "सफेद/गुलाबी", "आग्नेय",
                listOf(
                    "आज मन प्रसन्न और शांत रहेगा। कला, संगीत और रचनात्मक कार्यों में सफलता मिलेगी।",
                    "कार्यस्थल पर धैर्य बनाए रखें, आपके काम की प्रशंसा होगी।"
                ),
                listOf("सहकर्मियों से तालमेल अच्छा रहेगा। नए प्रोजेक्ट की शुरुआत के लिए शुभ दिन।", "व्यापार में स्थिर प्रगति होगी।"),
                listOf("स्थिर आय के नए स्रोत बनेंगे। अनावश्यक खर्च पर नियंत्रण रखें।", "निवेश के लिए समय अनुकूल है।"),
                listOf("दांपत्य जीवन में मधुरता बढ़ेगी और मानसिक संतोष प्राप्त होगा।", "माता-पिता का आशीर्वाद लाभदायक रहेगा।")
            ),
            DailyConfig("mithun", "मिथुन", "Gemini", "♊", "जुड़वां", "बुध", "वायु", "५", "हरा", "उत्तर",
                listOf(
                    "आज आपकी संवाद कला से कठिन कार्य भी सहजता से पूरे होंगे। बौद्धिक चर्चाओं में सम्मान मिलेगा।",
                    "व्यस्तता के बावजूद कार्य समय पर पूर्ण होंगे। मित्रों के साथ आनंदमय समय बीतेगा।"
                ),
                listOf("मीडिया, आईटी और शिक्षा क्षेत्र से जुड़े लोगों के लिए उत्तम दिन।", "नए व्यावसायिक समझौते लाभप्रद रहेंगे।"),
                listOf("आर्थिक स्थिति संतुलित रहेगी। निवेश सोच-समझकर करें।", "अनावश्यक ख़रीदारी से बचें।"),
                listOf("परिवार के साथ यात्रा की योजना बन सकती है।", "संतान की प्रगति से मन प्रसन्न रहेगा।")
            ),
            DailyConfig("kark", "कर्क", "Cancer", "♋", "केकड़ा", "चंद्र", "जल", "२", "सफेद/मोती", "वायव्य",
                listOf(
                    "आज भावुक होकर निर्णय लेने से बचें। आध्यात्मिक और शांतिपूर्ण कार्यों में मन लगेगा।",
                    "काम में एकाग्रता बनाए रखें, मानसिक तनाव कम होगा।"
                ),
                listOf("कार्यक्षेत्र में कूटनीति और धैर्य से अच्छे परिणाम मिलेंगे।", "साझेदारी के व्यापार में पारदर्शिता बनाए रखें।"),
                listOf("आर्थिक लाभ के सुंदर योग बन रहे हैं।", "बचत और निवेश से अच्छा प्रतिफल मिलेगा।"),
                listOf("पुराने मित्र से भेंट आनंददायक रहेगी। परिवार का पूरा सहयोग मिलेगा।", "घर में शांतिपूर्ण और सौहार्दपूर्ण माहौल रहेगा।")
            ),
            DailyConfig("simha", "सिंह", "Leo", "♌", "सिंह", "सूर्य", "अग्नि", "१", "केसरिया/सुनहरा", "पूर्व",
                listOf(
                    "आज आपके नेतृत्व गुण निखर कर सामने आएंगे। समाज में मान-सम्मान बढ़ेगा।",
                    "आत्मविश्वास से आगे बढ़ें, सफलता निश्चित मिलेगी।"
                ),
                listOf("वरिष्ठ अधिकारियों का विशेष सहयोग मिलेगा।", "नए प्रोजेक्ट या व्यापार विस्तार के लिए अनुकूल दिन।"),
                listOf("आर्थिक लाभ उत्तम होगा। रुका हुआ धन वापस मिल सकता है।", "धार्मिक कार्यों में खर्च से संतोष मिलेगा।"),
                listOf("परिवार का भरपूर समर्थन मिलेगा। बड़े-बुजुर्गों का आशीर्वाद प्राप्त होगा।", "घर में उत्साह और मंगलमय वातावरण रहेगा।")
            ),
            DailyConfig("kanya", "कन्या", "Virgo", "♍", "कन्या", "बुध", "पृथ्वी", "५", "हरा/पीला", "दक्षिण",
                listOf(
                    "आज योजनाबद्ध कार्यों में सफलता मिलेगी। बारीकियों पर ध्यान देने से बड़ा लाभ होगा।",
                    "विद्यार्थियों के लिए उत्तम दिन। स्वास्थ्य के प्रति सजग रहें।"
                ),
                listOf("अकाउंट्स, रिसर्च और तकनीकी कार्यों में विशेष दक्षता दिखेगी।", "मेहनत का पूरा फल मिलेगा, धैर्य रखें।"),
                listOf("धन का सही प्रबंधन सफल रहेगा। अचानक खर्च पर नियंत्रण रहेगा।", "बैंकिंग से जुड़े कार्य सहजता से पूरे होंगे।"),
                listOf("रिश्तेदारों से सहयोग मिलेगा।", "घर के सदस्यों की सलाह लेकर निर्णय लें।")
            ),
            DailyConfig("tula", "तुला", "Libra", "♎", "तराजू", "शुक्र", "वायु", "६", "सफेद/नीला", "पश्चिम",
                listOf(
                    "आज निर्णय लेते समय संतुलन बनाए रखें। साझेदारी के कार्यों में सफलता मिलेगी।",
                    "सौंदर्य व कलात्मक विषयों में रुचि बढ़ेगी। मन प्रसन्न रहेगा।"
                ),
                listOf("सहकर्मियों के साथ तालमेल से बड़ी सफलता मिलेगी।", "व्यापार और डिज़ाइनिंग के क्षेत्र में उन्नति होगी।"),
                listOf("आय के नए मार्ग खुलेंगे।", "आर्थिक संतुलन उत्तम रहेगा और बचत बढ़ेगी।"),
                listOf("दांपत्य जीवन में सुख-शांति रहेगी।", "मित्रों का महत्वपूर्ण सहयोग प्राप्त होगा।")
            ),
            DailyConfig("vrushchik", "वृश्चिक", "Scorpio", "♏", "बिच्छू", "मंगल", "जल", "९", "गहरा लाल", "उत्तर",
                listOf(
                    "आज दृढ़ निश्चय और साहस से कठिन कार्य पूर्ण होंगे। शोध व अध्ययन में रुचि बढ़ेगी।",
                    "अपनी योजनाएं समय से पहले साझा न करें। कार्य में प्रगति होगी।"
                ),
                listOf("प्रतिस्पर्धा में विजय मिलेगी। चुनौतीपूर्ण कार्य सफलता से पूरे करेंगे।", "व्यापार विस्तार के योग हैं।"),
                listOf("आर्थिक स्रोत मज़बूत होंगे।", "संपत्ति या भूमि से जुड़े सौदों में लाभ संभव है।"),
                listOf("परिवार के सदस्यों का ध्यान रखें।", "जीवनसाथी के विश्वास से मनोबल बढ़ेगा।")
            ),
            DailyConfig("dhanu", "धनु", "Sagittarius", "♐", "धनुर्धारी", "गुरु", "अग्नि", "३", "पीला", "ईशान्य",
                listOf(
                    "आज भाग्य का पूरा साथ मिलेगा। यात्रा के योग बनेंगे और गुरुजनों का आशीर्वाद फलदायी रहेगा।",
                    "धार्मिक व सामाजिक कार्यों में सहभागिता बढ़ेगी।"
                ),
                listOf("नौकरी में पदोन्नति या अनुकूल बदलाव के योग हैं।", "शिक्षा व परामर्श क्षेत्र से जुड़े लोगों को विशेष लाभ होगा।"),
                listOf("आर्थिक वृद्धि होगी। दीर्घकालीन निवेश से लाभ मिलेगा।", "सत्कर्मों में धन व्यय होगा।"),
                listOf("घर में मांगलिक वातावरण रहेगा। संतान से शुभ समाचार मिलेगा।", "बड़ों के साथ मधुर संवाद होगा।")
            ),
            DailyConfig("makar", "मकर", "Capricorn", "♑", "मगर", "शनि", "पृथ्वी", "८", "काला/गहरा नीला", "दक्षिण",
                listOf(
                    "आज कठिन परिश्रम का उचित सम्मान मिलेगा। अनुशासन और धैर्य से कार्य समय पर पूर्ण होंगे।",
                    "काम के साथ विश्राम को भी महत्व दें।"
                ),
                listOf("नए और दीर्घकालीन कार्यों की नींव रखने के लिए शुभ दिन।", "प्रबंधन से जुड़े कार्य सुचारु रूप से पूरे होंगे।"),
                listOf("विवेकपूर्ण बचत से आर्थिक पक्ष सुरक्षित रहेगा।", "पुराने बकाया चुकाने में प्रगति होगी।"),
                listOf("वरिष्ठ परिजनों का मार्गदर्शन लाभदायक रहेगा।", "परिवार में शांत व सकारात्मक संवाद रखें।")
            ),
            DailyConfig("kumbh", "कुंभ", "Aquarius", "♒", "कलश", "शनि", "वायु", "८", "बैंगनी/आसमानी", "पश्चिम",
                listOf(
                    "आज नए व रचनात्मक विचार मन में आएंगे। तकनीक और टीमवर्क से कार्य तेजी से पूरे होंगे।",
                    "मानसिक स्पष्टता और शांति से कार्यक्षमता बढ़ेगी।"
                ),
                listOf("टीम प्रोजेक्ट्स में उत्कृष्ट प्रदर्शन रहेगा।", "नए विचारों को सराहना मिलेगी।"),
                listOf("आर्थिक स्थिति संतोषजनक रहेगी; सुरक्षित बचत पर ध्यान दें।", "छोटे आकस्मिक लाभ की संभावना है।"),
                listOf("मित्रों और सामाजिक दायरे से अच्छा सहयोग मिलेगा।", "घर में खुला और मैत्रीपूर्ण वातावरण रहेगा।")
            ),
            DailyConfig("meen", "मीन", "Pisces", "♓", "मछली", "गुरु", "जल", "३", "हल्दी पीला", "ईशान्य",
                listOf(
                    "आज मन की शांति और अंतर्ज्ञान सही दिशा दिखाएंगे। रचनात्मक व सेवा कार्यों से संतोष मिलेगा।",
                    "आर्थिक लेन-देन में सावधानी बनाए रखें।"
                ),
                listOf("शिक्षा, स्वास्थ्य व सेवा क्षेत्र के लोगों को सफलता मिलेगी।", "सहकर्मियों से मधुर सहयोग प्राप्त होगा।"),
                listOf("नियमित आय बनी रहेगी; खर्च का हिसाब रखें।", "मेहनत का उचित पुरस्कार मिल सकता है।"),
                listOf("पारिवारिक जीवन में स्नेह और अपनापन रहेगा।", "प्रियजनों से सुखद संवाद होगा।")
            )
        )

        val activeConfigs = when (lang) {
            com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH -> rashiConfigsEn
            com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI -> rashiConfigsHi
            else -> rashiConfigs
        }
        return activeConfigs.map { config ->
            val pIndex = (dayOfYear + config.nameMarathi.hashCode()) % config.predictions.size
            val cIndex = (dayOfYear + 1) % config.careerList.size
            val fIndex = (dayOfYear + 2) % config.financeList.size
            val famIndex = (dayOfYear + 3) % config.familyList.size

            val rawOverride = dbDailyJson?.get(config.nameMarathi)
                ?: dbDailyJson?.get(config.id)
                ?: dbDailyJson?.get(config.nameEnglish)

            @Suppress("UNCHECKED_CAST")
            val rashiOverrideMap = rawOverride as? Map<String, Any>
            val rashiOverrideStr = rawOverride as? String

            val finalPred = rashiOverrideMap?.get("pred")?.toString()?.takeIf { it.isNotBlank() }
                ?: rashiOverrideStr?.takeIf { it.isNotBlank() }
                ?: config.predictions[kotlin.math.abs(pIndex)]
            val finalCareer = rashiOverrideMap?.get("career")?.toString()?.takeIf { it.isNotBlank() }
                ?: config.careerList[kotlin.math.abs(cIndex)]
            val finalFinance = rashiOverrideMap?.get("finance")?.toString()?.takeIf { it.isNotBlank() }
                ?: config.financeList[kotlin.math.abs(fIndex)]
            val finalFamily = rashiOverrideMap?.get("family")?.toString()?.takeIf { it.isNotBlank() }
                ?: config.familyList[kotlin.math.abs(famIndex)]
            val finalAnk = rashiOverrideMap?.get("shubhAnk")?.toString()?.takeIf { it.isNotBlank() }
                ?: config.shubhAnk
            val finalRang = rashiOverrideMap?.get("shubhRang")?.toString()?.takeIf { it.isNotBlank() }
                ?: config.shubhRang
            val finalDisha = rashiOverrideMap?.get("shubhDisha")?.toString()?.takeIf { it.isNotBlank() }
                ?: config.shubhDisha

            DailyRashiDetail(
                id = config.id,
                nameMarathi = config.nameMarathi,
                nameEnglish = config.nameEnglish,
                symbol = config.symbol,
                rashiSymbolName = config.rashiSymbolName,
                swami = config.swami,
                tatva = config.tatva,
                shubhAnk = finalAnk,
                shubhRang = finalRang,
                shubhDisha = finalDisha,
                prediction = finalPred,
                career = finalCareer,
                finance = finalFinance,
                family = finalFamily
            )
        }
    }

    private data class DailyConfig(
        val id: String,
        val nameMarathi: String,
        val nameEnglish: String,
        val symbol: String,
        val rashiSymbolName: String,
        val swami: String,
        val tatva: String,
        val shubhAnk: String,
        val shubhRang: String,
        val shubhDisha: String,
        val predictions: List<String>,
        val careerList: List<String>,
        val financeList: List<String>,
        val familyList: List<String>
    )
}

