package com.marathi.vedcalendar.data.datasource

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap

data class PanchangExtrasFile(
    @SerializedName("year") val year: Int,
    @SerializedName("vivahMuhurtas") val vivahMuhurtas: List<VivahMuhurtaItem>,
    @SerializedName("chaturmasNotice") val chaturmasNotice: ChaturmasNotice?,
    @SerializedName("sankashtiTimings") val sankashtiTimings: List<SankashtiTimingItem>,
    @SerializedName("ekadashiList") val ekadashiList: List<EkadashiItem>? = emptyList(),
    @SerializedName("govtHolidays") val govtHolidays: List<GovtHolidayItem>
)

data class VivahMuhurtaItem(
    @SerializedName("month") val month: String,
    @SerializedName("hinduMonth") val hinduMonth: String,
    @SerializedName("datesDisplay") val datesDisplay: String,
    @SerializedName("shubhTime") val shubhTime: String,
    @SerializedName("nakshatras") val nakshatras: String
)

data class ChaturmasNotice(
    @SerializedName("title") val title: String,
    @SerializedName("period") val period: String,
    @SerializedName("description") val description: String
)

data class SankashtiTimingItem(
    @SerializedName("date") val date: String,
    @SerializedName("day") val day: String,
    @SerializedName("hinduMonth") val hinduMonth: String,
    @SerializedName("moonriseTime") val moonriseTime: String,
    @SerializedName("type") val type: String = "संकष्टी चतुर्थी",
    @SerializedName("isSankashti") val isSankashti: Boolean = true,
    @SerializedName("isAngarki") val isAngarki: Boolean = false
)

data class EkadashiItem(
    @SerializedName("name") val name: String,
    @SerializedName("date") val date: String,
    @SerializedName("day") val day: String,
    @SerializedName("hinduMonth") val hinduMonth: String,
    @SerializedName("paksha") val paksha: String = "शुक्ल पक्ष",
    @SerializedName("isMahaEkadashi") val isMahaEkadashi: Boolean = false,
    @SerializedName("significance") val significance: String = ""
)

data class GovtHolidayItem(
    @SerializedName("date") val date: String,
    @SerializedName("day") val day: String,
    @SerializedName("name") val name: String,
    @SerializedName("type") val type: String
)

object PanchangExtrasDataSource {
    private val gson = Gson()
    private val cache = ConcurrentHashMap<Int, PanchangExtrasFile>()

    fun getAvailableYears(context: Context): List<Int> {
        return try {
            val files = context.assets.list("") ?: emptyArray()
            val years = files.mapNotNull { name ->
                val match = Regex("""panchang_extras_(\d{4})\.json""").matchEntire(name)
                match?.groupValues?.get(1)?.toIntOrNull()
            }.distinct().sorted()
            if (years.isNotEmpty()) years else listOf(2026, 2027)
        } catch (_: Exception) {
            listOf(2026, 2027)
        }
    }

    /**
     * ॲप सुरू होताना बॅकग्राउंड थ्रेडवर (IO Dispatcher) डेटा मेमरीमध्ये प्री-वॉर्म करणे
     */
    suspend fun prewarm(context: Context, years: List<Int> = listOf(2026, 2027)) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
            for (year in years) {
                if (!cache.containsKey(year)) {
                    val json = db.calendarDao().getPanchangExtrasJson(year)
                    if (!json.isNullOrBlank()) {
                        val extras = gson.fromJson(json, PanchangExtrasFile::class.java)
                        cache[year] = extras
                    }
                }
            }
        } catch (_: Exception) {}
    }

    fun getExtrasForYear(context: Context, year: Int): PanchangExtrasFile {
        cache[year]?.let { return it }

        // Try Room Database first
        try {
            val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
            val jsonFromDb = kotlinx.coroutines.runBlocking {
                db.calendarDao().getPanchangExtrasJson(year)
            }
            if (!jsonFromDb.isNullOrBlank()) {
                val extras = gson.fromJson(jsonFromDb, PanchangExtrasFile::class.java)
                cache[year] = extras
                return extras
            }
        } catch (_: Exception) {}

        return PanchangExtrasFile(
            year = year,
            vivahMuhurtas = emptyList(),
            chaturmasNotice = null,
            sankashtiTimings = emptyList(),
            ekadashiList = emptyList(),
            govtHolidays = emptyList()
        )
    }
}
