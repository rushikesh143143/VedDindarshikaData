package com.marathi.vedcalendar.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.local.dao.CalendarDao
import com.marathi.vedcalendar.data.local.database.AppDatabase
import com.marathi.vedcalendar.data.local.entity.CalendarDayEntity
import com.marathi.vedcalendar.data.local.entity.RashiBhavishyaEntity
import com.marathi.vedcalendar.data.security.CryptoManager
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.util.FeatureFlags
import com.marathi.vedcalendar.util.LanguageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class LanguageVersionConfig(
    @SerializedName("enabled") val enabled: Boolean? = true,
    @SerializedName("name") val name: String = "",
    @SerializedName("base_path") val basePath: String = "",
    @SerializedName("version") val version: Int = 1,
    @SerializedName("last_updated") val lastUpdated: String = "",
    @SerializedName("active_years") val activeYears: List<Int> = listOf(2026, 2027),
    @SerializedName("aarti_version") val aartiVersion: Int = 1,
    @SerializedName("aarti_file") val aartiFile: String = "aarti_data.enc",
    @SerializedName("status_photos_version") val statusPhotosVersion: Int = 1,
    @SerializedName("status_photos_file") val statusPhotosFile: String = "status_photos_manifest.json",
    @SerializedName("status_titles_version") val statusTitlesVersion: Int = 1,
    @SerializedName("status_titles_file") val statusTitlesFile: String = "status_titles.json",
    @SerializedName("years") val years: Map<String, YearFilesConfig> = emptyMap()
)

data class VersionResponse(
    @SerializedName("version") val version: Int = 1,
    @SerializedName("last_updated") val lastUpdated: String = "",
    @SerializedName("active_years") val activeYears: List<Int> = listOf(2026, 2027),
    @SerializedName("aarti_version") val aartiVersion: Int = 1,
    @SerializedName("aarti_file") val aartiFile: String = "aarti_data.enc",
    @SerializedName("status_photos_version") val statusPhotosVersion: Int = 1,
    @SerializedName("status_photos_file") val statusPhotosFile: String = "status_photos_manifest.json",
    @SerializedName("status_titles_version") val statusTitlesVersion: Int = 1,
    @SerializedName("status_titles_file") val statusTitlesFile: String = "status_titles.json",
    @SerializedName("enable_status_share") val enableStatusShare: Boolean = true,
    @SerializedName("enable_today_marquee") val enableTodayMarquee: Boolean = false,
    @SerializedName("enable_gold_silver") val enableGoldSilver: Boolean = false,
    @SerializedName("enable_ads") val enableAds: Boolean = true,
    @SerializedName("enable_banner_ads") val enableBannerAds: Boolean = true,
    @SerializedName("enable_interstitial_ads") val enableInterstitialAds: Boolean = true,
    @SerializedName("enable_native_ads") val enableNativeAds: Boolean = true,
    @SerializedName("enable_rewarded_ads") val enableRewardedAds: Boolean = true,
    @SerializedName("force_test_ads") val forceTestAds: Boolean = false,
    @SerializedName("interstitial_interval") val interstitialInterval: Int = 3,
    @SerializedName("years") val years: Map<String, YearFilesConfig> = emptyMap(),
    @SerializedName("languages") val languages: Map<String, LanguageVersionConfig>? = null
)

data class YearFilesConfig(
    @SerializedName("version") val version: Int = 1,
    @SerializedName("calendar_file") val calendarFile: String = "",
    @SerializedName("extras_file") val extrasFile: String = "",
    @SerializedName("vivah_file") val vivahFile: String? = "",
    @SerializedName("chaturthi_file") val chaturthiFile: String? = "",
    @SerializedName("ekadashi_file") val ekadashiFile: String? = "",
    @SerializedName("govt_holidays_file") val govtHolidaysFile: String? = "",
    @SerializedName("rashi_file") val rashiFile: String = "",
    @SerializedName("panchang_table_file") val panchangTableFile: String? = ""
)

internal data class ResolvedLangBundle(
    val lang: String,
    val basePath: String,
    val version: Int,
    val activeYears: List<Int>,
    val aartiVersion: Int,
    val aartiFile: String,
    val statusPhotosVersion: Int,
    val statusPhotosFile: String,
    val statusTitlesVersion: Int,
    val statusTitlesFile: String,
    val years: Map<String, YearFilesConfig>
)

class CalendarSyncManager(private val context: Context) {

    private val calendarDao: CalendarDao = AppDatabase.getInstance(context).calendarDao()
    private val gson = Gson()
    private val prefs = context.getSharedPreferences("calendar_sync_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val TAG = "CalendarSyncManager"
        private const val DATA_API_PREFIX = "v2/"
        private val IS_LOCAL_TEST_MODE: Boolean
            get() = com.marathi.vedcalendar.BuildConfig.DEBUG &&
                com.marathi.vedcalendar.BuildConfig.USE_LOCAL_TEST_SERVER
        private fun localTestBaseUrl(): String =
            if (com.marathi.vedcalendar.BuildConfig.DEBUG) "http://10.0.2.2:8090/data/${DATA_API_PREFIX}" else ""
        private val PRIMARY_RAW_BASE_URL: String
            get() = if (IS_LOCAL_TEST_MODE) localTestBaseUrl() else "${AppSecurityConfig.PRIMARY_DATA_RAW_URL}${DATA_API_PREFIX}"
        private val BASE_CDN_URL: String
            get() = if (IS_LOCAL_TEST_MODE) localTestBaseUrl() else "${AppSecurityConfig.BASE_DATA_CDN_URL}${DATA_API_PREFIX}"
        private val PRIMARY_VERSION_URL: String get() = "${PRIMARY_RAW_BASE_URL}version.json"
        private val FALLBACK_VERSION_URL: String get() = "${BASE_CDN_URL}version.json"

        private const val PREF_LOCAL_DATA_VERSION = "pref_local_data_version"
        private const val PREF_ACTIVE_YEARS = "pref_active_years"
        private const val PREF_EMPTY_CALENDAR_YEARS = "pref_empty_calendar_years"
        const val PREF_LOCAL_AARTI_VERSION = "pref_local_aarti_version"
        const val AARTI_DATA_FILE_NAME = "aarti_data_synced.json"

        @Volatile private var cachedVersionResponse: VersionResponse? = null
        @Volatile private var lastVersionFetchTime: Long = 0L
        private const val VERSION_CACHE_TTL_MS = 20_000L
        private val syncMutex = kotlinx.coroutines.sync.Mutex()

        fun prefKey(base: String, lang: String): String =
            if (lang == LanguageManager.LANG_MARATHI) base else "${base}_$lang"

        fun getAartiLocalFileName(lang: String): String =
            if (lang == LanguageManager.LANG_MARATHI) AARTI_DATA_FILE_NAME else "aarti_data_synced_$lang.json"

        fun getSyncedActiveYears(
            context: Context,
            lang: String = LanguageManager.getSelectedLanguage(context)
        ): List<Int> {
            return try {
                val raw = context.getSharedPreferences("calendar_sync_prefs", Context.MODE_PRIVATE)
                    .getString(prefKey(PREF_ACTIVE_YEARS, lang), null) ?: return emptyList()
                raw.split(",").mapNotNull { it.trim().toIntOrNull() }.distinct().sorted()
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun scheduleBackgroundSync(context: Context) {
            try {
                val constraints = androidx.work.Constraints.Builder()
                    .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                    .build()

                val syncRequest = androidx.work.OneTimeWorkRequestBuilder<CalendarSyncWorker>()
                    .setConstraints(constraints)
                    .setBackoffCriteria(
                        androidx.work.BackoffPolicy.EXPONENTIAL,
                        15,
                        java.util.concurrent.TimeUnit.MINUTES
                    )
                    .build()

                androidx.work.WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                    "calendar_data_sync_work",
                    androidx.work.ExistingWorkPolicy.REPLACE,
                    syncRequest
                )
                Log.d(TAG, "Enqueued calendar background sync work via WorkManager")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to schedule background sync work: ${e.message}", e)
            }
        }

        private val sharedGson = Gson()

        internal fun resolveEnglishEnabled(versionResponse: VersionResponse): Boolean {
            return versionResponse.languages?.get(LanguageManager.LANG_ENGLISH)?.enabled ?: true
        }

        internal fun resolveHindiEnabled(versionResponse: VersionResponse): Boolean {
            return versionResponse.languages?.get(LanguageManager.LANG_HINDI)?.enabled ?: true
        }

        internal fun resolveLanguageBundle(versionResponse: VersionResponse, lang: String): ResolvedLangBundle {
            if (lang == LanguageManager.LANG_MARATHI) {
                return ResolvedLangBundle(
                    lang = lang,
                    basePath = "",
                    version = versionResponse.version,
                    activeYears = versionResponse.activeYears.distinct().sorted(),
                    aartiVersion = versionResponse.aartiVersion,
                    aartiFile = versionResponse.aartiFile,
                    statusPhotosVersion = versionResponse.statusPhotosVersion,
                    statusPhotosFile = versionResponse.statusPhotosFile,
                    statusTitlesVersion = versionResponse.statusTitlesVersion,
                    statusTitlesFile = versionResponse.statusTitlesFile,
                    years = versionResponse.years
                )
            }
            val langNode = versionResponse.languages?.get(lang)
            val rawPath = langNode?.basePath?.trimStart('/') ?: "${if (lang == "en") "english" else lang}/"
            val normalizedBasePath = if (rawPath.isNotEmpty() && !rawPath.endsWith("/")) "$rawPath/" else rawPath
            return ResolvedLangBundle(
                lang = lang,
                basePath = normalizedBasePath,
                version = langNode?.version ?: 1,
                activeYears = (langNode?.activeYears ?: listOf(2026, 2027)).distinct().sorted(),
                aartiVersion = langNode?.aartiVersion ?: 1,
                aartiFile = langNode?.aartiFile ?: "aarti_data.enc",
                statusPhotosVersion = langNode?.statusPhotosVersion ?: 1,
                statusPhotosFile = langNode?.statusPhotosFile ?: "status_photos_manifest.json",
                statusTitlesVersion = langNode?.statusTitlesVersion ?: 1,
                statusTitlesFile = langNode?.statusTitlesFile ?: "status_titles.json",
                years = langNode?.years ?: emptyMap()
            )
        }

        internal fun parseVersionResponse(rawString: String, rawBytes: ByteArray? = null): VersionResponse {
            var text = rawString.trim().removePrefix("\uFEFF")

            if (rawBytes != null && rawBytes.isNotEmpty() && !text.startsWith("{")) {
                try {
                    val decrypted = CryptoManager.decrypt(rawBytes)
                    val cleanDecrypted = decrypted.trim().removePrefix("\uFEFF")
                    if (cleanDecrypted.startsWith("{") || cleanDecrypted.startsWith("\"")) {
                        text = cleanDecrypted
                    }
                } catch (_: Exception) {}
            }

            var element: JsonElement? = null
            try {
                element = sharedGson.fromJson(text, JsonElement::class.java)
            } catch (_: Exception) {
                if (rawBytes != null && rawBytes.isNotEmpty()) {
                    try {
                        val decrypted = CryptoManager.decrypt(rawBytes)
                        text = decrypted.trim().removePrefix("\uFEFF")
                        element = sharedGson.fromJson(text, JsonElement::class.java)
                    } catch (_: Exception) {}
                }
            }

            var depth = 0
            while (element != null && element.isJsonPrimitive && element.asJsonPrimitive.isString && depth < 3) {
                val unwrapped = element.asString.trim().removePrefix("\uFEFF")
                if (unwrapped.startsWith("{") || unwrapped.startsWith("\"")) {
                    element = try {
                        sharedGson.fromJson(unwrapped, JsonElement::class.java)
                    } catch (_: Exception) {
                        break
                    }
                } else {
                    break
                }
                depth++
            }

            if (element != null && element.isJsonObject) {
                return sharedGson.fromJson(element, VersionResponse::class.java)
            }

            if (element != null && element.isJsonPrimitive) {
                throw IOException("Expected JSON object for VersionResponse, but received primitive string: ${element.asString.take(100)}")
            }

            return sharedGson.fromJson(text, VersionResponse::class.java)
        }
    }

    private fun currentLang(): String = LanguageManager.getSelectedLanguage(context)

    private fun localizedCtx(lang: String = currentLang()): Context =
        LanguageManager.wrapContextForLang(context, lang)

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun getOrFetchVersionResponse(force: Boolean = false): VersionResponse {
        val now = System.currentTimeMillis()
        val cached = cachedVersionResponse
        if (!force && cached != null && (now - lastVersionFetchTime) < VERSION_CACHE_TTL_MS) {
            return cached
        }
        val (versionJsonString, rawBytes) = fetchLatestVersionData()
        val versionResponse = parseVersionResponse(versionJsonString, rawBytes)
        cachedVersionResponse = versionResponse
        lastVersionFetchTime = now
        return versionResponse
    }

    suspend fun hasNewDataVersion(lang: String = currentLang()): Boolean = withContext(Dispatchers.IO) {
        try {
            val netAvailable = isNetworkAvailable()
            if (!netAvailable) return@withContext false
            val versionResponse = getOrFetchVersionResponse()
            applyFeatureFlags(versionResponse)
            val bundle = resolveLanguageBundle(versionResponse, lang)
            val localVersion = prefs.getInt(prefKey(PREF_LOCAL_DATA_VERSION, lang), 0)
            val missingTablesOrYears = isDatabaseEmpty(bundle.activeYears, lang)
            bundle.version > localVersion || missingTablesOrYears
        } catch (e: Exception) {
            Log.e(TAG, "hasNewDataVersion error: ${e.message}", e)
            false
        }
    }

    private fun getSavedActiveYears(lang: String): List<Int>? {
        val raw = prefs.getString(prefKey(PREF_ACTIVE_YEARS, lang), null) ?: return null
        val parsed = raw.split(",").mapNotNull { it.trim().toIntOrNull() }
        return parsed.takeIf { it.isNotEmpty() }
    }

    private fun getSavedEmptyCalendarYears(lang: String): Set<Int> {
        val raw = prefs.getString(prefKey(PREF_EMPTY_CALENDAR_YEARS, lang), null) ?: return emptySet()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    suspend fun isDatabaseEmpty(
        expectedYears: List<Int>? = null,
        lang: String = currentLang()
    ): Boolean = withContext(Dispatchers.IO) {
        val dbYears = calendarDao.getAvailableYearsDirect(lang)
        val emptyCalYears = getSavedEmptyCalendarYears(lang)
        if (dbYears.isEmpty() && emptyCalYears.isEmpty()) return@withContext true

        val targetYears = expectedYears?.takeIf { it.isNotEmpty() }
            ?: getSavedActiveYears(lang)
            ?: dbYears

        for (year in targetYears) {
            if (year !in emptyCalYears && calendarDao.getDayCountForYear(year, lang) == 0) return@withContext true
            if (calendarDao.getRashiBhavishyaJson(year, lang).isNullOrBlank()) return@withContext true
            if (calendarDao.getVivahMuhurtJson(year, lang).isNullOrBlank()) return@withContext true
            if (calendarDao.getChaturthiJson(year, lang).isNullOrBlank()) return@withContext true
            if (calendarDao.getEkadashiJson(year, lang).isNullOrBlank()) return@withContext true
            if (calendarDao.getGovtHolidaysJson(year, lang).isNullOrBlank()) return@withContext true
        }
        false
    }

    suspend fun syncData(
        forceDownload: Boolean = false,
        lang: String = currentLang(),
        onProgress: (Float, String) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        syncMutex.lock()
        val lCtx = localizedCtx(lang)
        try {
            if (!isNetworkAvailable()) {
                throw IOException(lCtx.getString(R.string.splash_error_no_internet))
            }

            onProgress(0.05f, lCtx.getString(R.string.splash_status_checking_data))
            val versionResponse = getOrFetchVersionResponse(force = forceDownload)
            applyFeatureFlags(versionResponse)

            val bundle = resolveLanguageBundle(versionResponse, lang)
            val localVersion = prefs.getInt(prefKey(PREF_LOCAL_DATA_VERSION, lang), 0)
            val activeYears = bundle.activeYears
            val isDbEmpty = isDatabaseEmpty(activeYears, lang)

            if (!forceDownload && !isDbEmpty && localVersion >= bundle.version) {
                syncStatusPhotosInternal(bundle, forceDownload = false)
                Log.d(TAG, "Database ($lang) is already up to date (version $localVersion).")
                onProgress(1.0f, lCtx.getString(R.string.sync_status_already_up_to_date))
                return@withContext Result.success(Unit)
            }

            Log.d(TAG, "syncData ($lang): STARTING SYNC local=$localVersion, remote=${bundle.version}, basePath='${bundle.basePath}'")

            val totalSteps = (activeYears.size * 7).coerceAtLeast(1)
            var currentStep = 0
            val emptyCalYears = mutableSetOf<Int>()
            val syncingMsg = lCtx.getString(R.string.splash_status_fetching_server)

            for (year in activeYears) {
                val config = bundle.years[year.toString()] ?: continue

                // 1. Calendar days
                val calFileName = config.calendarFile
                if (calFileName.isNotBlank()) {
                    onProgress((0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f), syncingMsg)
                    try {
                        val calJson = downloadContentWithFallback("${bundle.basePath}$calFileName", bundle.version)
                        if (calJson.isNotBlank()) {
                            val dayListType = object : TypeToken<List<CalendarDay>>() {}.type
                            val dayList: List<CalendarDay> = gson.fromJson<List<CalendarDay>>(calJson, dayListType).orEmpty()
                            val entities = dayList.map { CalendarDayEntity.fromDomainModel(it, language = lang) }
                            if (entities.isNotEmpty()) {
                                calendarDao.insertCalendarDays(entities)
                            } else {
                                calendarDao.deleteDaysForYear(year, lang)
                                emptyCalYears.add(year)
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "calendar_data ($lang) sync skipped for $year: ${e.message}")
                    }
                }
                currentStep++

                // 2. Vivah Muhurt
                config.vivahFile?.takeIf { it.isNotBlank() }?.let { fileName ->
                    onProgress((0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f), syncingMsg)
                    try {
                        val json = downloadContentWithFallback("${bundle.basePath}$fileName", bundle.version)
                        if (json.isNotBlank()) {
                            calendarDao.insertVivahMuhurt(
                                com.marathi.vedcalendar.data.local.entity.VivahMuhurtEntity(
                                    language = lang,
                                    year = year,
                                    jsonContent = json
                                )
                            )
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "vivah_muhurt ($lang) sync skipped for $year: ${e.message}")
                    }
                }
                currentStep++

                // 3. Chaturthi
                config.chaturthiFile?.takeIf { it.isNotBlank() }?.let { fileName ->
                    onProgress((0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f), syncingMsg)
                    try {
                        val json = downloadContentWithFallback("${bundle.basePath}$fileName", bundle.version)
                        if (json.isNotBlank()) {
                            calendarDao.insertChaturthi(
                                com.marathi.vedcalendar.data.local.entity.ChaturthiEntity(
                                    language = lang,
                                    year = year,
                                    jsonContent = json
                                )
                            )
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "chaturthi ($lang) sync skipped for $year: ${e.message}")
                    }
                }
                currentStep++

                // 4. Ekadashi
                config.ekadashiFile?.takeIf { it.isNotBlank() }?.let { fileName ->
                    onProgress((0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f), syncingMsg)
                    try {
                        val json = downloadContentWithFallback("${bundle.basePath}$fileName", bundle.version)
                        if (json.isNotBlank()) {
                            calendarDao.insertEkadashi(
                                com.marathi.vedcalendar.data.local.entity.EkadashiEntity(
                                    language = lang,
                                    year = year,
                                    jsonContent = json
                                )
                            )
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "ekadashi ($lang) sync skipped for $year: ${e.message}")
                    }
                }
                currentStep++

                // 5. Govt Holidays
                config.govtHolidaysFile?.takeIf { it.isNotBlank() }?.let { fileName ->
                    onProgress((0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f), syncingMsg)
                    try {
                        val json = downloadContentWithFallback("${bundle.basePath}$fileName", bundle.version)
                        if (json.isNotBlank()) {
                            calendarDao.insertGovtHolidays(
                                com.marathi.vedcalendar.data.local.entity.GovtHolidaysEntity(
                                    language = lang,
                                    year = year,
                                    jsonContent = json
                                )
                            )
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "govt_holidays ($lang) sync skipped for $year: ${e.message}")
                    }
                }
                currentStep++

                // 6. Rashi Bhavishya
                config.rashiFile.takeIf { it.isNotBlank() }?.let { fileName ->
                    onProgress((0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f), syncingMsg)
                    try {
                        val rashiJson = downloadContentWithFallback("${bundle.basePath}$fileName", bundle.version)
                        if (rashiJson.isNotBlank()) {
                            calendarDao.insertRashiBhavishya(
                                RashiBhavishyaEntity(language = lang, year = year, jsonContent = rashiJson)
                            )
                            if (lang == currentLang()) {
                                com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource.updateRashiJson(year, rashiJson, lang)
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Optional rashi ($lang) sync skipped for $year: ${e.message}")
                    }
                }
                currentStep++

                // 7. Panchang Table
                config.panchangTableFile?.takeIf { it.isNotBlank() }?.let { fileName ->
                    onProgress((0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f), syncingMsg)
                    try {
                        val tableJson = downloadContentWithFallback("${bundle.basePath}$fileName", bundle.version)
                        if (tableJson.isNotBlank()) {
                            calendarDao.insertPanchangTable(
                                com.marathi.vedcalendar.data.local.entity.PanchangTableEntity(
                                    language = lang,
                                    year = year,
                                    jsonContent = tableJson
                                )
                            )
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Optional panchang_table ($lang) sync skipped for $year: ${e.message}")
                    }
                }
                currentStep++
            }

            // Old year cleanup scoped strictly to this language
            if (activeYears.isNotEmpty()) {
                calendarDao.deleteDaysNotInYears(activeYears, lang)
                calendarDao.deletePanchangExtrasNotInYears(activeYears, lang)
                calendarDao.deleteVivahMuhurtNotInYears(activeYears, lang)
                calendarDao.deleteChaturthiNotInYears(activeYears, lang)
                calendarDao.deleteEkadashiNotInYears(activeYears, lang)
                calendarDao.deleteGovtHolidaysNotInYears(activeYears, lang)
                calendarDao.deleteRashiBhavishyaNotInYears(activeYears, lang)
                calendarDao.deletePanchangTablesNotInYears(activeYears, lang)
            }

            // Aarti Sync scoped to this language
            val aartiPrefKey = prefKey(PREF_LOCAL_AARTI_VERSION, lang)
            val localAartiVersion = prefs.getInt(aartiPrefKey, 0)
            val aartiLocalFile = java.io.File(context.filesDir, getAartiLocalFileName(lang))
            if (forceDownload || !aartiLocalFile.exists() || bundle.aartiVersion > localAartiVersion) {
                try {
                    val aartiFileName = bundle.aartiFile.ifBlank { "aarti_data.enc" }
                    onProgress(0.95f, syncingMsg)
                    val aartiJson = downloadContentWithFallback("${bundle.basePath}$aartiFileName", bundle.version)
                    if (aartiJson.isNotBlank()) {
                        aartiLocalFile.writeText(aartiJson)
                        prefs.edit().putInt(aartiPrefKey, bundle.aartiVersion).apply()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to sync aarti data ($lang): ${e.message}", e)
                }
            }

            // Status photos & titles scoped to this language
            syncStatusPhotosInternal(bundle, forceDownload = forceDownload)

            prefs.edit()
                .putInt(prefKey(PREF_LOCAL_DATA_VERSION, lang), bundle.version)
                .putString(prefKey(PREF_ACTIVE_YEARS, lang), activeYears.joinToString(","))
                .putString(prefKey(PREF_EMPTY_CALENDAR_YEARS, lang), emptyCalYears.sorted().joinToString(","))
                .apply()

            // Invalidate memory caches when syncing the active language
            if (lang == currentLang()) {
                try {
                    com.marathi.vedcalendar.data.datasource.PanchangExtrasDataSource.clearCache()
                    com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource.clearCache()
                    val app = context.applicationContext as? com.marathi.vedcalendar.MarathiCalendarApp
                    app?.container?.localDataSource?.clearCache()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to clear in-memory cache: ${e.message}")
                }
            }

            onProgress(1.0f, lCtx.getString(R.string.sync_status_complete))
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Sync ($lang) failed: ${e.message}", e)
            Result.failure(e)
        } finally {
            syncMutex.unlock()
        }
    }

    suspend fun clearIncompleteData(lang: String = currentLang()) = withContext(Dispatchers.IO) {
        try {
            calendarDao.clearAllCalendarDays(lang)
            calendarDao.clearAllVivahMuhurt(lang)
            calendarDao.clearAllChaturthi(lang)
            calendarDao.clearAllEkadashi(lang)
            calendarDao.clearAllGovtHolidays(lang)
            calendarDao.clearAllRashiBhavishya(lang)
        } catch (e: Exception) {
            Log.e(TAG, "Clear incomplete data ($lang) failed: ${e.message}", e)
        }
    }

    suspend fun syncFeatureFlagsOnly(): Boolean = withContext(Dispatchers.IO) {
        try {
            if (!isNetworkAvailable()) return@withContext false
            val versionResponse = getOrFetchVersionResponse()
            applyFeatureFlags(versionResponse)
            true
        } catch (e: Exception) {
            Log.w(TAG, "syncFeatureFlagsOnly error: ${e.message}")
            false
        }
    }

    suspend fun syncStatusPhotosOnly(force: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        try {
            if (!isNetworkAvailable()) return@withContext false
            val versionResponse = getOrFetchVersionResponse(force = force)
            val bundle = resolveLanguageBundle(versionResponse, currentLang())
            syncStatusPhotosInternal(bundle, forceDownload = force)
            true
        } catch (e: Exception) {
            Log.w(TAG, "syncStatusPhotosOnly error: ${e.message}")
            false
        }
    }

    private suspend fun syncStatusPhotosInternal(bundle: ResolvedLangBundle, forceDownload: Boolean) {
        StatusPhotoRepository.syncManifestAndPhotos(
            context = context,
            remoteVersion = bundle.statusPhotosVersion,
            manifestFileName = bundle.statusPhotosFile.ifBlank { "status_photos_manifest.json" },
            downloadText = { fileName ->
                downloadFileTextWithFallback("${bundle.basePath}$fileName", bundle.statusPhotosVersion)
            },
            downloadBytes = { fileName ->
                downloadFileBytesWithFallback("${bundle.basePath}$fileName", bundle.statusPhotosVersion)
            },
            forceDownload = forceDownload,
            lang = bundle.lang
        )
        StatusTitleRepository.syncConfig(
            context = context,
            remoteVersion = bundle.statusTitlesVersion,
            fileName = bundle.statusTitlesFile.ifBlank { "status_titles.json" },
            downloadText = { fileName ->
                downloadFileTextWithFallback("${bundle.basePath}$fileName", bundle.statusTitlesVersion)
            },
            forceDownload = forceDownload,
            lang = bundle.lang
        )
    }

    private fun downloadContentWithFallback(relPath: String, version: Int): String {
        return if (relPath.endsWith(".enc")) {
            val encryptedBytes = downloadFileBytesWithFallback(relPath, version)
            CryptoManager.decrypt(encryptedBytes)
        } else {
            downloadFileTextWithFallback(relPath, version)
        }
    }

    private fun fetchLatestVersionData(): Pair<String, ByteArray?> {
        val timestamp = System.currentTimeMillis()
        if (IS_LOCAL_TEST_MODE) {
            val bytes = downloadBytes("$PRIMARY_VERSION_URL?nocache=$timestamp")
            return Pair(String(bytes, Charsets.UTF_8), bytes)
        }
        return try {
            val bytes = downloadBytes("$PRIMARY_VERSION_URL?nocache=$timestamp")
            Pair(String(bytes, Charsets.UTF_8), bytes)
        } catch (e: Exception) {
            Log.w(TAG, "Primary raw fetch failed (${e.message}), trying jsdelivr CDN...")
            try {
                val bytes = downloadBytes("$FALLBACK_VERSION_URL?nocache=$timestamp")
                Pair(String(bytes, Charsets.UTF_8), bytes)
            } catch (_: Exception) {
                val fastlyV2Url = AppSecurityConfig.DATA_VERSION_CHECK_URL.replace("/version.json", "/${DATA_API_PREFIX}version.json")
                val bytes = downloadBytes("${fastlyV2Url}$timestamp")
                Pair(String(bytes, Charsets.UTF_8), bytes)
            }
        }
    }

    private fun applyFeatureFlags(response: VersionResponse) {
        FeatureFlags.setStatusShareEnabled(context, response.enableStatusShare)
        FeatureFlags.setTodayMarqueeEnabled(context, response.enableTodayMarquee)
        FeatureFlags.setGoldSilverEnabled(context, response.enableGoldSilver)
        FeatureFlags.setEnglishLanguageEnabled(context, resolveEnglishEnabled(response))
        FeatureFlags.setHindiLanguageEnabled(context, resolveHindiEnabled(response))
        FeatureFlags.updateAdFlags(
            context = context,
            enableAds = response.enableAds,
            enableBannerAds = response.enableBannerAds,
            enableInterstitialAds = response.enableInterstitialAds,
            forceTestAds = response.forceTestAds,
            interstitialInterval = response.interstitialInterval,
            enableNativeAds = response.enableNativeAds,
            enableRewardedAds = response.enableRewardedAds
        )
    }

    private fun downloadBytes(urlString: String): ByteArray {
        if (!com.marathi.vedcalendar.BuildConfig.DEBUG && !urlString.startsWith("https://")) {
            throw IOException("Unsupported network protocol")
        }
        val url = URL(urlString)
        var connection: HttpURLConnection? = null
        return try {
            connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 20000
                requestMethod = "GET"
                doInput = true
                useCaches = false
                setRequestProperty("Connection", "close")
                setRequestProperty("User-Agent", "VedDindarshika-Android")
                setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
                setRequestProperty("Pragma", "no-cache")
            }
            connection.connect()

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP $responseCode")
            }

            connection.inputStream.use { input ->
                input.readBytes()
            }
        } finally {
            connection?.disconnect()
        }
    }

    private fun downloadText(urlString: String): String {
        return String(downloadBytes(urlString), Charsets.UTF_8)
    }

    private fun downloadFileBytesWithFallback(fileName: String, version: Int): ByteArray {
        val rawUrl = "$PRIMARY_RAW_BASE_URL$fileName?v=$version&nocache=${System.currentTimeMillis()}"
        if (IS_LOCAL_TEST_MODE) {
            return downloadBytes(rawUrl)
        }
        return try {
            downloadBytes(rawUrl)
        } catch (e: Exception) {
            Log.w(TAG, "Raw download failed for $fileName: ${e.message}, falling back to CDN")
            val cdnUrl = "$BASE_CDN_URL$fileName?v=$version"
            downloadBytes(cdnUrl)
        }
    }

    private fun downloadFileTextWithFallback(fileName: String, version: Int): String {
        val rawUrl = "$PRIMARY_RAW_BASE_URL$fileName?v=$version&nocache=${System.currentTimeMillis()}"
        if (IS_LOCAL_TEST_MODE) {
            return downloadText(rawUrl)
        }
        return try {
            downloadText(rawUrl)
        } catch (e: Exception) {
            Log.w(TAG, "Raw download failed for $fileName: ${e.message}, falling back to CDN")
            val cdnUrl = "$BASE_CDN_URL$fileName?v=$version"
            downloadText(cdnUrl)
        }
    }
}
