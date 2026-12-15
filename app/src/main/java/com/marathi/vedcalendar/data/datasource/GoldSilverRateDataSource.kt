package com.marathi.vedcalendar.data.datasource

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.annotations.SerializedName
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class GoldSilverRates(
    @SerializedName("lastUpdated") val lastUpdated: String = "",
    @SerializedName("city") val city: String = "Mumbai / Pune",
    @SerializedName("gold24k") val gold24k: String = "1,25,400",
    @SerializedName("gold22k") val gold22k: String = "1,14,900",
    @SerializedName("gold18k") val gold18k: String = "94,000",
    @SerializedName("silver1kg") val silver1kg: String = "1,53,400",
    @SerializedName("silver10g") val silver10g: String = "1,534",
    @SerializedName("goldChange") val goldChange: String = "+ ₹450",
    @SerializedName("silverChange") val silverChange: String = "+ ₹850"
)

object GoldSilverRateDataSource {
    private const val PREFS_NAME = "gold_silver_rate_prefs"
    private const val KEY_BASE_SNAPSHOT_JSON = "key_base_snapshot_json"

    private data class BaseRatesSnapshot(
        @SerializedName("gold24k") val gold24k: Long = 0L,
        @SerializedName("gold22k") val gold22k: Long = 0L,
        @SerializedName("gold18k") val gold18k: Long = 0L,
        @SerializedName("silver1kg") val silver1kg: Long = 0L,
        @SerializedName("goldDiff") val goldDiff: Long = 450L,
        @SerializedName("silverDiff") val silverDiff: Long = 850L,
        @SerializedName("sourceType") val sourceType: String = "IBJA_AM",
        @SerializedName("timestamp") val timestamp: Long = 0L
    )

    private val gson = Gson()
    @Volatile
    private var cachedBaseSnapshot: BaseRatesSnapshot? = null

    fun clearCache() {
        cachedBaseSnapshot = null
    }

    fun hasValidCache(context: Context): Boolean = getValidBaseSnapshot(context) != null

    fun getDefaultCity(isEnglish: Boolean = com.marathi.vedcalendar.util.LanguageManager.isEnglish()): String =
        if (isEnglish) "Mumbai / Pune" else "मुंबई / पुणे"

    fun localizeCityName(
        city: String,
        isEnglish: Boolean = com.marathi.vedcalendar.util.LanguageManager.isEnglish()
    ): String {
        val normalized = city.trim()
        return if (isEnglish) {
            when {
                normalized.contains("मुंबई") && normalized.contains("पुणे") -> "Mumbai / Pune"
                normalized.equals("मुंबई", ignoreCase = true) -> "Mumbai"
                normalized.equals("पुणे", ignoreCase = true) -> "Pune"
                normalized.equals("नागपूर", ignoreCase = true) -> "Nagpur"
                normalized.equals("नाशिक", ignoreCase = true) -> "Nashik"
                normalized.equals("कोल्हापूर", ignoreCase = true) -> "Kolhapur"
                else -> normalized
            }
        } else {
            when {
                normalized.equals("Mumbai / Pune", ignoreCase = true) -> "मुंबई / पुणे"
                normalized.equals("Mumbai", ignoreCase = true) -> "मुंबई"
                normalized.equals("Pune", ignoreCase = true) -> "पुणे"
                normalized.equals("Nagpur", ignoreCase = true) -> "नागपूर"
                normalized.equals("Nashik", ignoreCase = true) -> "नाशिक"
                normalized.equals("Kolhapur", ignoreCase = true) -> "कोल्हापूर"
                else -> normalized
            }
        }
    }

    private fun getValidBaseSnapshot(context: Context): BaseRatesSnapshot? {
        cachedBaseSnapshot?.let { snap ->
            if (snap.gold24k > 0L && isCacheValid(snap.timestamp)) {
                return snap
            }
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_BASE_SNAPSHOT_JSON, null)
        if (!json.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(json, BaseRatesSnapshot::class.java)
                if (parsed != null && parsed.gold24k > 0L && isCacheValid(parsed.timestamp)) {
                    cachedBaseSnapshot = parsed
                    return parsed
                }
            } catch (_: Exception) {}
        }
        return null
    }

    private fun saveBaseSnapshot(context: Context, snapshot: BaseRatesSnapshot) {
        cachedBaseSnapshot = snapshot
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BASE_SNAPSHOT_JSON, gson.toJson(snapshot))
            .apply()
    }

    private fun buildRatesForCity(
        snapshot: BaseRatesSnapshot?,
        targetCity: String,
        isEn: Boolean
    ): GoldSilverRates {
        val locale = if (isEn) Locale.ENGLISH else Locale.forLanguageTag("mr-IN")
        val sdf = SimpleDateFormat("dd MMMM yyyy", locale)
        val cityOffset = getCityOffset(targetCity)

        if (snapshot != null && snapshot.gold24k > 0L) {
            val cal = Calendar.getInstance().apply { timeInMillis = snapshot.timestamp }
            val dateStr = sdf.format(cal.time)
            val suffix = when (snapshot.sourceType) {
                "IBJA_PM" -> if (isEn) " (Evening)" else " (सायं. सत्र)"
                "IBJA_AM" -> if (isEn) " (Morning)" else " (सकाळ सत्र)"
                "SPOT" -> {
                    val timeSdf = SimpleDateFormat("hh:mm a", locale)
                    " (${timeSdf.format(cal.time)})"
                }
                else -> ""
            }
            val goldChangeStr = if (snapshot.goldDiff >= 0) {
                "+ ₹${formatIndianNumber(snapshot.goldDiff)}"
            } else {
                "- ₹${formatIndianNumber(kotlin.math.abs(snapshot.goldDiff))}"
            }
            val silverChangeStr = if (snapshot.silverDiff >= 0) {
                "+ ₹${formatIndianNumber(snapshot.silverDiff)}"
            } else {
                "- ₹${formatIndianNumber(kotlin.math.abs(snapshot.silverDiff))}"
            }
            val silverTotal = snapshot.silver1kg + (cityOffset * 2)

            return GoldSilverRates(
                lastUpdated = dateStr + suffix,
                city = targetCity,
                gold24k = formatIndianNumber(snapshot.gold24k + cityOffset),
                gold22k = formatIndianNumber(snapshot.gold22k + cityOffset),
                gold18k = formatIndianNumber(snapshot.gold18k + cityOffset),
                silver1kg = formatIndianNumber(silverTotal),
                silver10g = formatIndianNumber(silverTotal / 100),
                goldChange = goldChangeStr,
                silverChange = silverChangeStr
            )
        }

        val now = Calendar.getInstance()
        val silverTotal = 153200L + (cityOffset * 2)
        return GoldSilverRates(
            lastUpdated = sdf.format(now.time),
            city = targetCity,
            gold24k = formatIndianNumber(125300L + cityOffset),
            gold22k = formatIndianNumber(114800L + cityOffset),
            gold18k = formatIndianNumber(93900L + cityOffset),
            silver1kg = formatIndianNumber(silverTotal),
            silver10g = formatIndianNumber(silverTotal / 100),
            goldChange = "+ ₹${formatIndianNumber(450L)}",
            silverChange = "+ ₹${formatIndianNumber(850L)}"
        )
    }

    fun getRates(context: Context, city: String? = null): GoldSilverRates {
        val lang = com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)
        val isEn = lang == com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH
        val targetCity = localizeCityName(city ?: getDefaultCity(isEn), isEn)
        val snapshot = getValidBaseSnapshot(context)
        return buildRatesForCity(snapshot, targetCity, isEn)
    }

    /**
     * थेट इंटरनेटवरून (Official IBJA API + Live Global Spot Fallback) आजचे ताजे सराफा दर फेच करणे
     */
    suspend fun fetchLatestRates(context: Context, city: String? = null): GoldSilverRates = withContext(Dispatchers.IO) {
        val lang = com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)
        val isEn = lang == com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH
        val targetCity = localizeCityName(city ?: getDefaultCity(isEn), isEn)

        // जर मागील वैध सत्रातील दर आधीपासून कॅशमध्ये असतील, तर सर्व शहरांसाठी त्वरित त्याच बेसवरून भाव द्यावेत
        getValidBaseSnapshot(context)?.let { cachedSnap ->
            return@withContext buildRatesForCity(cachedSnap, targetCity, isEn)
        }

        // १. प्रथम अधिकृत IBJA API वरून AM/PM दर मिळवणे (सुरक्षित एनक्रिप्टेड URLs द्वारे)
        try {
            val goldDeferred = async { fetchJson(com.marathi.vedcalendar.data.remote.AppSecurityConfig.IBJA_GOLD_URL) }
            val silverDeferred = async { fetchJson(com.marathi.vedcalendar.data.remote.AppSecurityConfig.IBJA_SILVER_URL) }

            val goldJsonStr = goldDeferred.await()
            val silverJsonStr = silverDeferred.await()

            if (!goldJsonStr.isNullOrBlank()) {
                val goldObj = JsonParser.parseString(goldJsonStr).asJsonObject
                val silverObj = if (!silverJsonStr.isNullOrBlank()) {
                    try { JsonParser.parseString(silverJsonStr).asJsonObject } catch (_: Exception) { null }
                } else null

                // JsonNull सुरक्षितपणे हाताळणे (UnsupportedOperationException टाळण्यासाठी)
                val g999Pm = goldObj.getSafeLong("lblGold999_PM")
                val g999Am = goldObj.getSafeLong("lblGold999_AM")
                val g916Pm = goldObj.getSafeLong("lblGold916_PM")
                val g916Am = goldObj.getSafeLong("lblGold916_AM")
                val g750Pm = goldObj.getSafeLong("lblGold750_PM")
                val g750Am = goldObj.getSafeLong("lblGold750_AM")

                val final24k = if (g999Pm > 0) g999Pm else if (g999Am > 0) g999Am else 0L
                val final22k = if (g916Pm > 0) g916Pm else if (g916Am > 0) g916Am else 0L
                val final18k = if (g750Pm > 0) g750Pm else if (g750Am > 0) g750Am else 0L

                val s999Pm = silverObj?.getSafeLong("lblSilver999_PM") ?: 0L
                val s999Am = silverObj?.getSafeLong("lblSilver999_AM") ?: 0L
                val finalSilver = if (s999Pm > 0) s999Pm else if (s999Am > 0) s999Am else 0L

                if (final24k > 0L) {
                    val goldDiff = if (g999Pm > 0 && g999Am > 0) g999Pm - g999Am else 450L
                    val silverDiff = if (s999Pm > 0 && s999Am > 0) s999Pm - s999Am else 850L

                    val snapshot = BaseRatesSnapshot(
                        gold24k = final24k,
                        gold22k = if (final22k > 0) final22k else (final24k * 916 / 1000),
                        gold18k = if (final18k > 0) final18k else (final24k * 750 / 1000),
                        silver1kg = if (finalSilver > 0) finalSilver else 153200L,
                        goldDiff = goldDiff,
                        silverDiff = silverDiff,
                        sourceType = if (g999Pm > 0) "IBJA_PM" else "IBJA_AM",
                        timestamp = System.currentTimeMillis()
                    )

                    saveBaseSnapshot(context, snapshot)
                    return@withContext buildRatesForCity(snapshot, targetCity, isEn)
                }
            }
        } catch (e: Exception) {
            Log.e("GoldSilverDS", "Error fetching IBJA live rates, trying fallback", e)
        }

        // २. सेकंडरी फॉलबॅक: जागतिक लाइव्ह स्पॉट दर (Live Global Spot Rates in INR)
        try {
            val goldSpotJson = fetchJson(com.marathi.vedcalendar.data.remote.AppSecurityConfig.GLOBAL_SPOT_GOLD_URL)
            val silverSpotJson = fetchJson(com.marathi.vedcalendar.data.remote.AppSecurityConfig.GLOBAL_SPOT_SILVER_URL)

            if (!goldSpotJson.isNullOrBlank()) {
                val goldSpotObj = JsonParser.parseString(goldSpotJson).asJsonObject
                val silverSpotObj = if (!silverSpotJson.isNullOrBlank()) {
                    try { JsonParser.parseString(silverSpotJson).asJsonObject } catch (_: Exception) { null }
                } else null

                val goldPriceOz = goldSpotObj.getSafeDouble("price")
                val silverPriceOz = silverSpotObj?.getSafeDouble("price") ?: 0.0

                if (goldPriceOz > 0.0) {
                    // 1 Troy Ounce = 31.1034768g. 10g landing price = (price / 31.1034768 * 10) * 1.15 (Landing + Customs)
                    val baseGold10g = ((goldPriceOz / 31.1034768) * 10.0 * 1.15).toLong()
                    val baseSilver1kg = if (silverPriceOz > 0.0) {
                        ((silverPriceOz / 31.1034768) * 1000.0 * 1.15).toLong()
                    } else 153200L

                    val snapshot = BaseRatesSnapshot(
                        gold24k = baseGold10g,
                        gold22k = (baseGold10g * 916 / 1000),
                        gold18k = (baseGold10g * 750 / 1000),
                        silver1kg = baseSilver1kg,
                        goldDiff = 520L,
                        silverDiff = 780L,
                        sourceType = "SPOT",
                        timestamp = System.currentTimeMillis()
                    )

                    saveBaseSnapshot(context, snapshot)
                    return@withContext buildRatesForCity(snapshot, targetCity, isEn)
                }
            }
        } catch (e: Exception) {
            Log.e("GoldSilverDS", "Error fetching fallback live rates", e)
        }

        getRates(context, targetCity)
    }

    private fun JsonObject.getSafeLong(key: String): Long {
        val elem = get(key) ?: return 0L
        if (elem.isJsonNull) return 0L
        return try {
            elem.asString.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * कॅश अचूक व ताजी आहे का ते तपासणे (11:30 AM व 4:30 PM IBJA सत्र संक्रमण + २ तास वैधता)
     */
    fun isCacheValid(cachedTimestamp: Long, currentTimestamp: Long = System.currentTimeMillis()): Boolean {
        if (cachedTimestamp <= 0L) return false
        val now = Calendar.getInstance().apply { timeInMillis = currentTimestamp }
        val cachedCal = Calendar.getInstance().apply { timeInMillis = cachedTimestamp }

        // 1. दिवस बदलला असल्यास (कालचे किंवा जुने भाव थेट इनव्हॅलिडेट करणे)
        val isSameDay = now.get(Calendar.YEAR) == cachedCal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == cachedCal.get(Calendar.DAY_OF_YEAR)
        if (!isSameDay) return false

        // 2. IBJA सकाळ सत्र (11:30 AM): जर 11:30 AM नंतर ॲप उघडले व कॅश 11:30 च्या आधीची असेल तर रिफ्रेश
        val morningCutoff = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 11)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (now.after(morningCutoff) && cachedCal.before(morningCutoff)) {
            return false
        }

        // 3. IBJA दुपार सत्र (4:30 PM): जर 4:30 PM नंतर ॲप उघडले व कॅश 4:30 च्या आधीची असेल तर रिफ्रेश
        val eveningCutoff = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 16)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (now.after(eveningCutoff) && cachedCal.before(eveningCutoff)) {
            return false
        }

        // 4. कमाल कॅश वेळ: २ तास (7,200,000 ms)
        val maxDurationMs = 2 * 3600_000L
        if (currentTimestamp - cachedTimestamp > maxDurationMs) {
            return false
        }

        return true
    }

    private fun JsonObject.getSafeDouble(key: String): Double {
        val elem = get(key) ?: return 0.0
        if (elem.isJsonNull) return 0.0
        return try {
            elem.asString.toDoubleOrNull() ?: 0.0
        } catch (_: Exception) {
            0.0
        }
    }

    internal fun getCityOffset(city: String): Long {
        return when {
            city.contains("मुंबई") || city.contains("Mumbai", ignoreCase = true) -> 0L
            city.contains("पुणे") || city.contains("Pune", ignoreCase = true) -> 100L
            city.contains("नाशिक") || city.contains("Nashik", ignoreCase = true) -> 150L
            city.contains("कोल्हापूर") || city.contains("Kolhapur", ignoreCase = true) -> 250L
            city.contains("नागपूर") || city.contains("Nagpur", ignoreCase = true) -> 350L
            else -> 0L
        }
    }

    fun formatIndianNumber(number: Long): String {
        val s = number.toString()
        if (s.length <= 3) return s.toMarathiDigits()
        val lastThree = s.substring(s.length - 3)
        val remaining = s.substring(0, s.length - 3)
        val formattedRemaining = StringBuilder()
        var count = 0
        for (i in remaining.length - 1 downTo 0) {
            formattedRemaining.insert(0, remaining[i])
            count++
            if (count == 2 && i != 0) {
                formattedRemaining.insert(0, ',')
                count = 0
            }
        }
        return "$formattedRemaining,$lastThree".toMarathiDigits()
    }

    private fun fetchJson(urlString: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                setRequestProperty("Accept", "application/json")
            }
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
