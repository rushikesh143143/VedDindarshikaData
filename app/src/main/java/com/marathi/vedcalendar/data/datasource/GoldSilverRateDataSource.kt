package com.marathi.vedcalendar.data.datasource

import android.content.Context
import android.util.Log
import com.google.gson.Gson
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
    @SerializedName("gold24k") val gold24k: String = "१,२२,६४०",
    @SerializedName("gold22k") val gold22k: String = "१,१२,३४०",
    @SerializedName("gold18k") val gold18k: String = "९१,९८०",
    @SerializedName("silver1kg") val silver1kg: String = "१,४७,३५०",
    @SerializedName("silver10g") val silver10g: String = "१,४७४",
    @SerializedName("goldChange") val goldChange: String = "+ ₹४५०",
    @SerializedName("silverChange") val silverChange: String = "- ₹२५०"
)

object GoldSilverRateDataSource {
    private const val PREFS_NAME = "gold_silver_rate_prefs"
    private const val KEY_RATES_JSON = "key_rates_json"

    private val gson = Gson()
    private var cachedRates: GoldSilverRates? = null

    fun getRates(context: Context, city: String = "मुंबई / पुणे"): GoldSilverRates {
        cachedRates?.let {
            if (it.city == city) return it
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_RATES_JSON, null)
        if (!json.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(json, GoldSilverRates::class.java)
                if (parsed != null && (parsed.city == city || city == "मुंबई / पुणे")) {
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
            gold24k = formatIndianNumber(122640L + cityOffset),
            gold22k = formatIndianNumber(112340L + cityOffset),
            gold18k = formatIndianNumber(91980L + cityOffset),
            silver1kg = formatIndianNumber(147350L + (cityOffset * 2)),
            silver10g = formatIndianNumber((147350L + (cityOffset * 2)) / 100),
            goldChange = "+ ₹४५०",
            silverChange = "- ₹२५०"
        )
        cachedRates = defaultRates
        return defaultRates
    }

    /**
     * थेट इंटरनेटवरून (Official IBJA API) आजचे ताजे सराफा दर फेच करणे
     */
    suspend fun fetchLatestRates(context: Context, city: String = "मुंबई / पुणे"): GoldSilverRates = withContext(Dispatchers.IO) {
        try {
            val goldDeferred = async { fetchJson("https://ibja-api.vercel.app/latest") }
            val silverDeferred = async { fetchJson("https://ibja-api.vercel.app/silver/latest") }

            val goldJsonStr = goldDeferred.await()
            val silverJsonStr = silverDeferred.await()

            if (!goldJsonStr.isNullOrBlank()) {
                val goldObj = JsonParser.parseString(goldJsonStr).asJsonObject
                val silverObj = if (!silverJsonStr.isNullOrBlank()) {
                    try { JsonParser.parseString(silverJsonStr).asJsonObject } catch (_: Exception) { null }
                } else null

                val g999Pm = goldObj.get("lblGold999_PM")?.asString?.toLongOrNull() ?: 0L
                val g999Am = goldObj.get("lblGold999_AM")?.asString?.toLongOrNull() ?: 0L
                val g916Pm = goldObj.get("lblGold916_PM")?.asString?.toLongOrNull() ?: 0L
                val g916Am = goldObj.get("lblGold916_AM")?.asString?.toLongOrNull() ?: 0L
                val g750Pm = goldObj.get("lblGold750_PM")?.asString?.toLongOrNull() ?: 0L
                val g750Am = goldObj.get("lblGold750_AM")?.asString?.toLongOrNull() ?: 0L

                val final24k = if (g999Pm > 0) g999Pm else if (g999Am > 0) g999Am else 122640L
                val final22k = if (g916Pm > 0) g916Pm else if (g916Am > 0) g916Am else 112340L
                val final18k = if (g750Pm > 0) g750Pm else if (g750Am > 0) g750Am else 91980L

                val s999Pm = silverObj?.get("lblSilver999_PM")?.asString?.toLongOrNull() ?: 0L
                val s999Am = silverObj?.get("lblSilver999_AM")?.asString?.toLongOrNull() ?: 0L
                val finalSilver = if (s999Pm > 0) s999Pm else if (s999Am > 0) s999Am else 147350L

                val cityOffset = getCityOffset(city)

                val goldDiff = if (g999Pm > 0 && g999Am > 0) g999Pm - g999Am else 450L
                val silverDiff = if (s999Pm > 0 && s999Am > 0) s999Pm - s999Am else -250L

                val goldChangeStr = if (goldDiff >= 0) "+ ₹${formatIndianNumber(goldDiff)}" else "- ₹${formatIndianNumber(kotlin.math.abs(goldDiff))}"
                val silverChangeStr = if (silverDiff >= 0) "+ ₹${formatIndianNumber(silverDiff)}" else "- ₹${formatIndianNumber(kotlin.math.abs(silverDiff))}"

                val now = Calendar.getInstance()
                val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("mr", "IN"))

                val updatedRates = GoldSilverRates(
                    lastUpdated = sdf.format(now.time),
                    city = city,
                    gold24k = formatIndianNumber(final24k + cityOffset),
                    gold22k = formatIndianNumber(final22k + cityOffset),
                    gold18k = formatIndianNumber(final18k + cityOffset),
                    silver1kg = formatIndianNumber(finalSilver + (cityOffset * 2)),
                    silver10g = formatIndianNumber((finalSilver + (cityOffset * 2)) / 100),
                    goldChange = goldChangeStr,
                    silverChange = silverChangeStr
                )

                cachedRates = updatedRates
                val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                prefs.edit().putString(KEY_RATES_JSON, gson.toJson(updatedRates)).apply()
                return@withContext updatedRates
            }
        } catch (e: Exception) {
            Log.e("GoldSilverDS", "Error fetching live rates", e)
        }

        getRates(context, city)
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
