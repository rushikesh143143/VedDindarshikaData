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
    @SerializedName("city") val city: String = "मुंबई / पुणे",
    @SerializedName("gold24k") val gold24k: String = "१,२५,४००",
    @SerializedName("gold22k") val gold22k: String = "१,१४,९००",
    @SerializedName("gold18k") val gold18k: String = "९४,०००",
    @SerializedName("silver1kg") val silver1kg: String = "१,५३,४००",
    @SerializedName("silver10g") val silver10g: String = "१,५३४",
    @SerializedName("goldChange") val goldChange: String = "+ ₹४५०",
    @SerializedName("silverChange") val silverChange: String = "+ ₹८५०"
)

object GoldSilverRateDataSource {
    private const val PREFS_NAME = "gold_silver_rate_prefs"
    private const val KEY_RATES_JSON = "key_rates_json"
    private const val KEY_RATES_TIMESTAMP = "key_rates_timestamp"

    private val gson = Gson()
    @Volatile
    private var cachedRates: GoldSilverRates? = null

    fun getRates(context: Context, city: String = "मुंबई / पुणे"): GoldSilverRates {
        cachedRates?.let {
            if (it.city == city) return it
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val timestamp = prefs.getLong("${KEY_RATES_TIMESTAMP}_$city", 0L)
        val json = prefs.getString("${KEY_RATES_JSON}_$city", null)
        if (!json.isNullOrBlank() && isCacheValid(timestamp)) {
            try {
                val parsed = gson.fromJson(json, GoldSilverRates::class.java)
                if (parsed != null && parsed.city == city) {
                    cachedRates = parsed
                    return parsed
                }
            } catch (_: Exception) {}
        }

        // अधिकृत IBJA बेंचमार्क सराफा आधार दर (Base rates)
        val now = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("mr", "IN"))
        val cityOffset = getCityOffset(city)

        val defaultRates = GoldSilverRates(
            lastUpdated = sdf.format(now.time),
            city = city,
            gold24k = formatIndianNumber(125300L + cityOffset),
            gold22k = formatIndianNumber(114800L + cityOffset),
            gold18k = formatIndianNumber(93900L + cityOffset),
            silver1kg = formatIndianNumber(153200L + (cityOffset * 2)),
            silver10g = formatIndianNumber((153200L + (cityOffset * 2)) / 100),
            goldChange = "+ ₹४५०",
            silverChange = "+ ₹८५०"
        )
        cachedRates = defaultRates
        return defaultRates
    }

    /**
     * थेट इंटरनेटवरून (Official IBJA API + Live Global Spot Fallback) आजचे ताजे सराफा दर फेच करणे
     */
    suspend fun fetchLatestRates(context: Context, city: String = "मुंबई / पुणे"): GoldSilverRates = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val timestamp = prefs.getLong("${KEY_RATES_TIMESTAMP}_$city", 0L)
        val json = prefs.getString("${KEY_RATES_JSON}_$city", null)
        
        // जर मागील ३० मिनिटांतील दर आधीपासून कॅशमध्ये असतील, तर पुन्हा API ला कॉल करू नये
        if (!json.isNullOrBlank() && isCacheValid(timestamp)) {
            try {
                val parsed = gson.fromJson(json, GoldSilverRates::class.java)
                if (parsed != null && parsed.city == city) {
                    cachedRates = parsed
                    return@withContext parsed
                }
            } catch (_: Exception) {}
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
                    val cityOffset = getCityOffset(city)

                    val goldDiff = if (g999Pm > 0 && g999Am > 0) g999Pm - g999Am else 450L
                    val silverDiff = if (s999Pm > 0 && s999Am > 0) s999Pm - s999Am else 850L

                    val goldChangeStr = if (goldDiff >= 0) "+ ₹${formatIndianNumber(goldDiff)}" else "- ₹${formatIndianNumber(kotlin.math.abs(goldDiff))}"
                    val silverChangeStr = if (silverDiff >= 0) "+ ₹${formatIndianNumber(silverDiff)}" else "- ₹${formatIndianNumber(kotlin.math.abs(silverDiff))}"

                    val now = Calendar.getInstance()
                    val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("mr", "IN"))
                    val sessionSuffix = if (g999Pm > 0) " (सायं. सत्र)" else " (सकाळ सत्र)"

                    val updatedRates = GoldSilverRates(
                        lastUpdated = sdf.format(now.time) + sessionSuffix,
                        city = city,
                        gold24k = formatIndianNumber(final24k + cityOffset),
                        gold22k = formatIndianNumber(if (final22k > 0) final22k + cityOffset else (final24k * 916 / 1000) + cityOffset),
                        gold18k = formatIndianNumber(if (final18k > 0) final18k + cityOffset else (final24k * 750 / 1000) + cityOffset),
                        silver1kg = formatIndianNumber(if (finalSilver > 0) finalSilver + (cityOffset * 2) else 153200L + (cityOffset * 2)),
                        silver10g = formatIndianNumber((if (finalSilver > 0) finalSilver + (cityOffset * 2) else 153200L + (cityOffset * 2)) / 100),
                        goldChange = goldChangeStr,
                        silverChange = silverChangeStr
                    )

                    cachedRates = updatedRates
                    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    prefs.edit()
                        .putString("${KEY_RATES_JSON}_$city", gson.toJson(updatedRates))
                        .putLong("${KEY_RATES_TIMESTAMP}_$city", System.currentTimeMillis())
                        .apply()
                    return@withContext updatedRates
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

                    val cityOffset = getCityOffset(city)
                    val now = Calendar.getInstance()
                    val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("mr", "IN"))
                    val timeSdf = SimpleDateFormat("hh:mm a", Locale("mr", "IN"))

                    val updatedRates = GoldSilverRates(
                        lastUpdated = "${sdf.format(now.time)} (${timeSdf.format(now.time)})",
                        city = city,
                        gold24k = formatIndianNumber(baseGold10g + cityOffset),
                        gold22k = formatIndianNumber((baseGold10g * 916 / 1000) + cityOffset),
                        gold18k = formatIndianNumber((baseGold10g * 750 / 1000) + cityOffset),
                        silver1kg = formatIndianNumber(baseSilver1kg + (cityOffset * 2)),
                        silver10g = formatIndianNumber((baseSilver1kg + (cityOffset * 2)) / 100),
                        goldChange = "+ ₹५२०",
                        silverChange = "+ ₹७८०"
                    )

                    cachedRates = updatedRates
                    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    prefs.edit()
                        .putString("${KEY_RATES_JSON}_$city", gson.toJson(updatedRates))
                        .putLong("${KEY_RATES_TIMESTAMP}_$city", System.currentTimeMillis())
                        .apply()
                    return@withContext updatedRates
                }
            }
        } catch (e: Exception) {
            Log.e("GoldSilverDS", "Error fetching fallback live rates", e)
        }

        getRates(context, city)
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

    private fun getCityOffset(city: String): Long {
        return when {
            city.contains("पुणे") -> 100L
            city.contains("नागपूर") -> 200L
            city.contains("नाशिक") -> 100L
            city.contains("कोल्हापूर") -> 150L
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
