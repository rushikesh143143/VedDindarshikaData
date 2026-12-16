package com.marathi.vedcalendar.data.datasource

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.util.concurrent.ConcurrentHashMap

data class PanchangExtrasFile(
    @SerializedName("year") val year: Int,
    @SerializedName("vivahMuhurtas") val vivahMuhurtas: List<VivahMuhurtaItem> = emptyList(),
    @SerializedName("chaturmasNotice") val chaturmasNotice: ChaturmasNotice? = null,
    @SerializedName("sankashtiTimings") val sankashtiTimings: List<SankashtiTimingItem> = emptyList(),
    @SerializedName("ekadashiList") val ekadashiList: List<EkadashiItem>? = emptyList(),
    @SerializedName("govtHolidays") val govtHolidays: List<GovtHolidayItem> = emptyList()
)

data class VivahMuhurtFile(
    @SerializedName("year") val year: Int,
    @SerializedName("vivahMuhurtas") val vivahMuhurtas: List<VivahMuhurtaItem> = emptyList(),
    @SerializedName("chaturmasNotice") val chaturmasNotice: ChaturmasNotice? = null
)

data class ChaturthiFile(
    @SerializedName("year") val year: Int,
    @SerializedName("sankashtiTimings") val sankashtiTimings: List<SankashtiTimingItem> = emptyList()
)

data class EkadashiFile(
    @SerializedName("year") val year: Int,
    @SerializedName("ekadashiList") val ekadashiList: List<EkadashiItem> = emptyList()
)

data class GovtHolidaysFile(
    @SerializedName("year") val year: Int,
    @SerializedName("govtHolidays") val govtHolidays: List<GovtHolidayItem> = emptyList()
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
    private val vivahCache = ConcurrentHashMap<Int, VivahMuhurtFile>()
    private val chaturthiCache = ConcurrentHashMap<Int, ChaturthiFile>()
    private val ekadashiCache = ConcurrentHashMap<Int, EkadashiFile>()
    private val govtHolidaysCache = ConcurrentHashMap<Int, GovtHolidaysFile>()

    var dataVersion by mutableIntStateOf(0)
        private set

    @Volatile
    private var cachedAvailableYears: List<Int>? = null

    fun clearCache() {
        vivahCache.clear()
        chaturthiCache.clear()
        ekadashiCache.clear()
        govtHolidaysCache.clear()
        cachedAvailableYears = null
        dataVersion++
    }

    fun getCachedAvailableYears(): List<Int>? = cachedAvailableYears

    fun getCachedExtrasForYear(year: Int): PanchangExtrasFile? {
        val v = vivahCache[year]
        val c = chaturthiCache[year]
        val e = ekadashiCache[year]
        val g = govtHolidaysCache[year]
        if (v == null && c == null && e == null && g == null) return null
        return PanchangExtrasFile(
            year = year,
            vivahMuhurtas = v?.vivahMuhurtas ?: emptyList(),
            chaturmasNotice = v?.chaturmasNotice,
            sankashtiTimings = c?.sankashtiTimings ?: emptyList(),
            ekadashiList = e?.ekadashiList ?: emptyList(),
            govtHolidays = g?.govtHolidays ?: emptyList()
        )
    }

    private fun currentLang(context: Context): String =
        com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)

    suspend fun getAvailableYearsSuspend(context: Context): List<Int> {
        cachedAvailableYears?.let { return it }
        val lang = currentLang(context)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
                val dbYears = db.calendarDao().getAvailableYearsDirect(lang)
                val syncedYears = com.marathi.vedcalendar.data.remote.CalendarSyncManager.getSyncedActiveYears(context, lang)
                val combined = (dbYears + syncedYears).distinct().sorted()
                if (combined.isNotEmpty()) {
                    cachedAvailableYears = combined
                    return@withContext combined
                }
            } catch (_: Exception) {}
            listOf(2026, 2027)
        }
    }

    fun getAvailableYears(context: Context): List<Int> {
        cachedAvailableYears?.let { return it }
        val lang = currentLang(context)
        return try {
            val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
            val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
            val dbYears = if (isMainThread) {
                kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                    db.calendarDao().getAvailableYearsDirectSync(lang)
                }
            } else {
                db.calendarDao().getAvailableYearsDirectSync(lang)
            }
            val syncedYears = com.marathi.vedcalendar.data.remote.CalendarSyncManager.getSyncedActiveYears(context, lang)
            val combined = (dbYears + syncedYears).distinct().sorted()
            if (combined.isNotEmpty()) {
                cachedAvailableYears = combined
                return combined
            }

            val files = context.assets.list("") ?: emptyArray()
            val years = files.mapNotNull { name ->
                val match = Regex("""(?:vivah_muhurt|calendar_data)_(\d{4})\.json""").matchEntire(name)
                match?.groupValues?.get(1)?.toIntOrNull()
            }.distinct().sorted()
            years.ifEmpty { listOf(2026, 2027) }
        } catch (_: Exception) {
            listOf(2026, 2027)
        }
    }

    suspend fun getExtrasForYearSuspend(context: Context, year: Int): PanchangExtrasFile {
        getCachedExtrasForYear(year)?.let { cached ->
            if (vivahCache.containsKey(year) && chaturthiCache.containsKey(year) &&
                ekadashiCache.containsKey(year) && govtHolidaysCache.containsKey(year)
            ) return cached
        }
        val lang = currentLang(context)
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
                val dao = db.calendarDao()
                if (!vivahCache.containsKey(year)) {
                    dao.getVivahMuhurtJson(year, lang)?.takeIf { it.isNotBlank() }?.let { json ->
                        gson.fromJson(json, VivahMuhurtFile::class.java)?.sanitize()?.let { vivahCache[year] = it }
                    }
                }
                if (!chaturthiCache.containsKey(year)) {
                    dao.getChaturthiJson(year, lang)?.takeIf { it.isNotBlank() }?.let { json ->
                        gson.fromJson(json, ChaturthiFile::class.java)?.sanitize()?.let { chaturthiCache[year] = it }
                    }
                }
                if (!ekadashiCache.containsKey(year)) {
                    dao.getEkadashiJson(year, lang)?.takeIf { it.isNotBlank() }?.let { json ->
                        gson.fromJson(json, EkadashiFile::class.java)?.sanitize()?.let { ekadashiCache[year] = it }
                    }
                }
                if (!govtHolidaysCache.containsKey(year)) {
                    dao.getGovtHolidaysJson(year, lang)?.takeIf { it.isNotBlank() }?.let { json ->
                        gson.fromJson(json, GovtHolidaysFile::class.java)?.sanitize()?.let { govtHolidaysCache[year] = it }
                    }
                }
            } catch (e: Exception) {
                com.marathi.vedcalendar.util.CrashReporter.recordNonFatal(e, "PanchangExtrasDS getExtrasSuspend year=$year lang=$lang")
            }
            PanchangExtrasFile(
                year = year,
                vivahMuhurtas = vivahCache[year]?.vivahMuhurtas ?: emptyList(),
                chaturmasNotice = vivahCache[year]?.chaturmasNotice,
                sankashtiTimings = chaturthiCache[year]?.sankashtiTimings ?: emptyList(),
                ekadashiList = ekadashiCache[year]?.ekadashiList ?: emptyList(),
                govtHolidays = govtHolidaysCache[year]?.govtHolidays ?: emptyList()
            )
        }
    }

    /**
     * ॲप सुरू होताना बॅकग्राउंड थ्रेडवर (IO Dispatcher) स्वतंत्र फाईल्सचा डेटा मेमरीमध्ये प्री-वॉर्म करणे
     */
    suspend fun prewarm(context: Context, years: List<Int> = listOf(2026, 2027)) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val lang = currentLang(context)
        try {
            val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
            val activeYears = db.calendarDao().getAvailableYearsDirect(lang).ifEmpty { years }
            for (year in activeYears) {
                if (!vivahCache.containsKey(year)) {
                    val vivahJson = db.calendarDao().getVivahMuhurtJson(year, lang)
                    if (!vivahJson.isNullOrBlank()) {
                        val vivah = gson.fromJson(vivahJson, VivahMuhurtFile::class.java)?.sanitize()
                        if (vivah != null) vivahCache[year] = vivah
                    }
                }
                if (!chaturthiCache.containsKey(year)) {
                    val cJson = db.calendarDao().getChaturthiJson(year, lang)
                    if (!cJson.isNullOrBlank()) {
                        val ch = gson.fromJson(cJson, ChaturthiFile::class.java)?.sanitize()
                        if (ch != null) chaturthiCache[year] = ch
                    }
                }
                if (!ekadashiCache.containsKey(year)) {
                    val eJson = db.calendarDao().getEkadashiJson(year, lang)
                    if (!eJson.isNullOrBlank()) {
                        val ek = gson.fromJson(eJson, EkadashiFile::class.java)?.sanitize()
                        if (ek != null) ekadashiCache[year] = ek
                    }
                }
                if (!govtHolidaysCache.containsKey(year)) {
                    val hJson = db.calendarDao().getGovtHolidaysJson(year, lang)
                    if (!hJson.isNullOrBlank()) {
                        val gh = gson.fromJson(hJson, GovtHolidaysFile::class.java)?.sanitize()
                        if (gh != null) govtHolidaysCache[year] = gh
                    }
                }
            }
        } catch (e: Exception) {
            com.marathi.vedcalendar.util.CrashReporter.recordNonFatal(e, "PanchangExtrasDS prewarm lang=$lang")
        }
    }

    fun getExtrasForYear(context: Context, year: Int): PanchangExtrasFile {
        val lang = currentLang(context)
        var vivahFile = vivahCache[year]
        var chaturthiFile = chaturthiCache[year]
        var ekadashiFile = ekadashiCache[year]
        var govtHolidaysFile = govtHolidaysCache[year]

        if (vivahFile == null || chaturthiFile == null || ekadashiFile == null || govtHolidaysFile == null) {
            try {
                val db = com.marathi.vedcalendar.data.local.database.AppDatabase.getInstance(context)
                kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                    if (vivahFile == null) {
                        val vivahJsonFromDb = db.calendarDao().getVivahMuhurtJson(year, lang)
                        if (!vivahJsonFromDb.isNullOrBlank()) {
                            val parsedVivah = gson.fromJson(vivahJsonFromDb, VivahMuhurtFile::class.java)?.sanitize()
                            if (parsedVivah != null) {
                                vivahCache[year] = parsedVivah
                                vivahFile = parsedVivah
                            }
                        }
                    }
                    if (chaturthiFile == null) {
                        val cJson = db.calendarDao().getChaturthiJson(year, lang)
                        if (!cJson.isNullOrBlank()) {
                            val parsedC = gson.fromJson(cJson, ChaturthiFile::class.java)?.sanitize()
                            if (parsedC != null) {
                                chaturthiCache[year] = parsedC
                                chaturthiFile = parsedC
                            }
                        }
                    }
                    if (ekadashiFile == null) {
                        val eJson = db.calendarDao().getEkadashiJson(year, lang)
                        if (!eJson.isNullOrBlank()) {
                            val parsedE = gson.fromJson(eJson, EkadashiFile::class.java)?.sanitize()
                            if (parsedE != null) {
                                ekadashiCache[year] = parsedE
                                ekadashiFile = parsedE
                            }
                        }
                    }
                    if (govtHolidaysFile == null) {
                        val hJson = db.calendarDao().getGovtHolidaysJson(year, lang)
                        if (!hJson.isNullOrBlank()) {
                            val parsedH = gson.fromJson(hJson, GovtHolidaysFile::class.java)?.sanitize()
                            if (parsedH != null) {
                                govtHolidaysCache[year] = parsedH
                                govtHolidaysFile = parsedH
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                com.marathi.vedcalendar.util.CrashReporter.recordNonFatal(e, "PanchangExtrasDS getExtrasForYear year=$year lang=$lang")
            }
        }

        val resolvedVivah = vivahFile
        val resolvedChaturthi = chaturthiFile
        val resolvedEkadashi = ekadashiFile
        val resolvedGovt = govtHolidaysFile

        return PanchangExtrasFile(
            year = year,
            vivahMuhurtas = resolvedVivah?.vivahMuhurtas ?: emptyList(),
            chaturmasNotice = resolvedVivah?.chaturmasNotice,
            sankashtiTimings = resolvedChaturthi?.sankashtiTimings ?: emptyList(),
            ekadashiList = resolvedEkadashi?.ekadashiList ?: emptyList(),
            govtHolidays = resolvedGovt?.govtHolidays ?: emptyList()
        )
    }

    private fun nonNull(value: String?, fallback: String = ""): String = value ?: fallback

    private fun VivahMuhurtFile.sanitize(): VivahMuhurtFile {
        val list: List<VivahMuhurtaItem>? = vivahMuhurtas
        val notice: ChaturmasNotice? = chaturmasNotice
        return VivahMuhurtFile(
            year = year,
            vivahMuhurtas = list.orEmpty().map {
                VivahMuhurtaItem(
                    month = nonNull(it.month),
                    hinduMonth = nonNull(it.hinduMonth),
                    datesDisplay = nonNull(it.datesDisplay),
                    shubhTime = nonNull(it.shubhTime),
                    nakshatras = nonNull(it.nakshatras)
                )
            },
            chaturmasNotice = notice?.let {
                ChaturmasNotice(
                    title = nonNull(it.title),
                    period = nonNull(it.period),
                    description = nonNull(it.description)
                )
            }
        )
    }

    private fun ChaturthiFile.sanitize(): ChaturthiFile {
        val list: List<SankashtiTimingItem>? = sankashtiTimings
        return ChaturthiFile(
            year = year,
            sankashtiTimings = list.orEmpty().map {
                SankashtiTimingItem(
                    date = nonNull(it.date),
                    day = nonNull(it.day),
                    hinduMonth = nonNull(it.hinduMonth),
                    moonriseTime = nonNull(it.moonriseTime),
                    type = nonNull(it.type, "संकष्टी चतुर्थी"),
                    isSankashti = it.isSankashti,
                    isAngarki = it.isAngarki
                )
            }
        )
    }

    private fun EkadashiFile.sanitize(): EkadashiFile {
        val list: List<EkadashiItem>? = ekadashiList
        return EkadashiFile(
            year = year,
            ekadashiList = list.orEmpty().map {
                EkadashiItem(
                    name = nonNull(it.name),
                    date = nonNull(it.date),
                    day = nonNull(it.day),
                    hinduMonth = nonNull(it.hinduMonth),
                    paksha = nonNull(it.paksha, "शुक्ल पक्ष"),
                    isMahaEkadashi = it.isMahaEkadashi,
                    significance = nonNull(it.significance)
                )
            }
        )
    }

    private fun GovtHolidaysFile.sanitize(): GovtHolidaysFile {
        val list: List<GovtHolidayItem>? = govtHolidays
        return GovtHolidaysFile(
            year = year,
            govtHolidays = list.orEmpty().map {
                GovtHolidayItem(
                    date = nonNull(it.date),
                    day = nonNull(it.day),
                    name = nonNull(it.name),
                    type = nonNull(it.type)
                )
            }
        )
    }
}
