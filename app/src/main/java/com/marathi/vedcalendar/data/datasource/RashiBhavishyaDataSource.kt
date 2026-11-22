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

data class RashiBhavishyaFile(
    @SerializedName("year") val year: Int,
    @SerializedName("rashis") val rashis: List<RashiItemJson>
)

data class RashiItemJson(
    @SerializedName("id") val id: String,
    @SerializedName("nameMarathi") val nameMarathi: String,
    @SerializedName("nameEnglish") val nameEnglish: String,
    @SerializedName("symbol") val symbol: String,
    @SerializedName("rashiSymbolName") val rashiSymbolName: String,
    @SerializedName("swami") val swami: String,
    @SerializedName("tatva") val tatva: String,
    @SerializedName("shubhAnk") val shubhAnk: String,
    @SerializedName("shubhRang") val shubhRang: String,
    @SerializedName("monthlyPredictions") val monthlyPredictions: Map<String, String>?
)

object RashiBhavishyaDataSource {

    val allMonths = listOf(
        "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
        "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
    )

    private val gson = Gson()
    private val cacheByYear = ConcurrentHashMap<Int, RashiBhavishyaFile>()

    /**
     * Loads Rashi Bhavishya for the given month and year.
     * Tries Room Database first (populated from encrypted CDN), fallback to assets if available.
     */
    fun getRashiBhavishya(context: Context, monthName: String, year: Int = 2026): List<RashiDetail> {
        val cleanMonth = allMonths.firstOrNull { monthName.contains(it) } ?: "नोव्हेंबर"
        val dataFile = loadYearData(context, year)

        return dataFile.rashis.map { rashiJson ->
            val pred = rashiJson.monthlyPredictions?.get(cleanMonth)
                ?: "${cleanMonth} $year महिन्यात ग्रहमानाची अनुकूल साथ लाभेल. परिश्रमाला चांगले फळ मिळेल. आर्थिक नियोजन व्यवस्थित ठेवावे."
            RashiDetail(
                id = rashiJson.id,
                nameMarathi = rashiJson.nameMarathi,
                nameEnglish = rashiJson.nameEnglish,
                symbol = rashiJson.symbol,
                rashiSymbolName = rashiJson.rashiSymbolName,
                swami = rashiJson.swami,
                tatva = rashiJson.tatva,
                shubhAnk = rashiJson.shubhAnk,
                shubhRang = rashiJson.shubhRang,
                prediction = pred
            )
        }
    }

    fun getAvailableYears(context: Context): List<Int> {
        // Try Room DB
        try {
            val db = AppDatabase.getInstance(context)
            val yearsFromDb = runBlocking {
                val list = mutableListOf<Int>()
                if (!db.calendarDao().getRashiBhavishyaJson(2026).isNullOrBlank()) list.add(2026)
                if (!db.calendarDao().getRashiBhavishyaJson(2027).isNullOrBlank()) list.add(2027)
                if (!db.calendarDao().getRashiBhavishyaJson(2028).isNullOrBlank()) list.add(2028)
                list
            }
            if (yearsFromDb.isNotEmpty()) return yearsFromDb
        } catch (_: Exception) {}

        // Fallback to assets
        return try {
            val files = context.assets.list("") ?: emptyArray()
            val years = files.mapNotNull { name ->
                val match = Regex("""rashi_bhavishya_(\d{4})\.json""").matchEntire(name)
                match?.groupValues?.get(1)?.toIntOrNull()
            }.distinct().sorted()
            if (years.isNotEmpty()) years else listOf(2026, 2027)
        } catch (_: Exception) {
            listOf(2026, 2027)
        }
    }

    private fun loadYearData(context: Context, year: Int): RashiBhavishyaFile {
        cacheByYear[year]?.let { return it }

        // 1. Try Room Database first
        try {
            val db = AppDatabase.getInstance(context)
            val json = runBlocking {
                db.calendarDao().getRashiBhavishyaJson(year)
            }
            if (!json.isNullOrBlank()) {
                val file = gson.fromJson(json, RashiBhavishyaFile::class.java)
                if (file != null) {
                    cacheByYear[year] = file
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
                        cacheByYear[year] = file
                        return file
                    }
                }
            }
        } catch (_: Exception) {}

        return RashiBhavishyaFile(year, emptyList())
    }
}
