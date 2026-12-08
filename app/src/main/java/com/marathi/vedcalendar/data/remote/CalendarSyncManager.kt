package com.marathi.vedcalendar.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.marathi.vedcalendar.data.local.dao.CalendarDao
import com.marathi.vedcalendar.data.local.database.AppDatabase
import com.marathi.vedcalendar.data.local.entity.CalendarDayEntity
import com.marathi.vedcalendar.data.local.entity.RashiBhavishyaEntity
import com.marathi.vedcalendar.data.security.CryptoManager
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.util.FeatureFlags
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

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
    @SerializedName("force_test_ads") val forceTestAds: Boolean = false,
    @SerializedName("interstitial_interval") val interstitialInterval: Int = 3,
    @SerializedName("years") val years: Map<String, YearFilesConfig> = emptyMap()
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
        // थेट Raw GitHub व jsdelivr CDN (कोणतीही Rate Limit नाही)
        private val PRIMARY_VERSION_URL: String get() = "${PRIMARY_RAW_BASE_URL}version.json"
        private val FALLBACK_VERSION_URL: String get() = "${BASE_CDN_URL}version.json"
        private const val PREF_LOCAL_DATA_VERSION = "pref_local_data_version"
        private const val PREF_ACTIVE_YEARS = "pref_active_years"
        private const val PREF_EMPTY_CALENDAR_YEARS = "pref_empty_calendar_years"
        const val PREF_LOCAL_AARTI_VERSION = "pref_local_aarti_version"
        const val AARTI_DATA_FILE_NAME = "aarti_data_synced.json"

        @Volatile private var cachedVersionResponse: VersionResponse? = null
        @Volatile private var lastVersionFetchTime: Long = 0L
        private const val VERSION_CACHE_TTL_MS = 20_000L // 20 सेकंद इन-मेमरी कॅश (वारंवार network calls टाळण्यासाठी)
        private val syncMutex = kotlinx.coroutines.sync.Mutex()

        fun getSyncedActiveYears(context: Context): List<Int> {
            return try {
                val raw = context.getSharedPreferences("calendar_sync_prefs", Context.MODE_PRIVATE)
                    .getString(PREF_ACTIVE_YEARS, null) ?: return emptyList()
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
    }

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

    suspend fun hasNewDataVersion(): Boolean = withContext(Dispatchers.IO) {
        try {
            val netAvailable = isNetworkAvailable()
            Log.d(TAG, "hasNewDataVersion check: netAvailable = $netAvailable")
            if (!netAvailable) return@withContext false
            val versionResponse = getOrFetchVersionResponse()
            applyFeatureFlags(versionResponse)
            val localVersion = prefs.getInt(PREF_LOCAL_DATA_VERSION, 0)
            val remoteYears = versionResponse.activeYears.distinct().sorted()
            val missingTablesOrYears = isDatabaseEmpty(remoteYears)
            Log.d(TAG, "hasNewDataVersion: local=$localVersion, remote=${versionResponse.version}, missing=$missingTablesOrYears")
            versionResponse.version > localVersion || missingTablesOrYears
        } catch (e: Exception) {
            Log.e(TAG, "hasNewDataVersion error: ${e.message}", e)
            false
        }
    }

    private fun getSavedActiveYears(): List<Int>? {
        val raw = prefs.getString(PREF_ACTIVE_YEARS, null) ?: return null
        val parsed = raw.split(",").mapNotNull { it.trim().toIntOrNull() }
        return parsed.takeIf { it.isNotEmpty() }
    }

    private fun getSavedEmptyCalendarYears(): Set<Int> {
        val raw = prefs.getString(PREF_EMPTY_CALENDAR_YEARS, null) ?: return emptySet()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    suspend fun isDatabaseEmpty(expectedYears: List<Int>? = null): Boolean = withContext(Dispatchers.IO) {
        val dbYears = calendarDao.getAvailableYearsDirect()
        val emptyCalYears = getSavedEmptyCalendarYears()
        if (dbYears.isEmpty() && emptyCalYears.isEmpty()) return@withContext true

        val targetYears = expectedYears?.takeIf { it.isNotEmpty() }
            ?: getSavedActiveYears()
            ?: dbYears

        for (year in targetYears) {
            if (year !in emptyCalYears && calendarDao.getDayCountForYear(year) == 0) return@withContext true
            if (calendarDao.getRashiBhavishyaJson(year).isNullOrBlank()) return@withContext true
            if (calendarDao.getVivahMuhurtJson(year).isNullOrBlank()) return@withContext true
            if (calendarDao.getChaturthiJson(year).isNullOrBlank()) return@withContext true
            if (calendarDao.getEkadashiJson(year).isNullOrBlank()) return@withContext true
            if (calendarDao.getGovtHolidaysJson(year).isNullOrBlank()) return@withContext true
        }
        false
    }

    suspend fun syncData(
        forceDownload: Boolean = false,
        onProgress: (Float, String) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        syncMutex.lock()
        try {
            if (!isNetworkAvailable()) {
                throw IOException("इंटरनेट कनेक्शन उपलब्ध नाही. कृपया इंटरनेट चालू करा.")
            }

            onProgress(0.05f, "सर्व्हरवरून आवृत्ती तपासत आहे...")
            val versionResponse = getOrFetchVersionResponse(force = forceDownload)
            applyFeatureFlags(versionResponse)

            val localVersion = prefs.getInt(PREF_LOCAL_DATA_VERSION, 0)
            val activeYears = versionResponse.activeYears.distinct().sorted()
            val isDbEmpty = isDatabaseEmpty(activeYears)

            // If DB is populated and local version is already up-to-date, skip downloading
            if (!forceDownload && !isDbEmpty && localVersion >= versionResponse.version) {
                syncStatusPhotosInternal(versionResponse, forceDownload = false)
                Log.d(TAG, "Database is already up to date (version $localVersion). Skipping download.")
                onProgress(1.0f, "डेटा आधीपासून अद्ययावत आहे.")
                return@withContext Result.success(Unit)
            }

            Log.d(TAG, "syncData: STARTING SYNC local=$localVersion, remote=${versionResponse.version}")

            val totalSteps = (activeYears.size * 6).coerceAtLeast(1)
            var currentStep = 0
            val emptyCalYears = mutableSetOf<Int>()

            // 1. Download and save data for each active year
            for (year in activeYears) {
                val yearKey = year.toString()
                val config = versionResponse.years[yearKey]

                if (config != null) {
                    // Calendar days
                    val calFileName = config.calendarFile
                    if (calFileName.isNotBlank()) {
                        onProgress(
                            (0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f),
                            "$year दिनदर्शिका पंचांग डाऊनलोड होत आहे..."
                        )

                        try {
                            val calJson = if (calFileName.endsWith(".enc")) {
                                val encryptedBytes = downloadFileBytesWithFallback(calFileName, versionResponse.version)
                                CryptoManager.decrypt(encryptedBytes)
                            } else {
                                downloadFileTextWithFallback(calFileName, versionResponse.version)
                            }

                            if (calJson.isNotBlank()) {
                                val dayListType = object : TypeToken<List<CalendarDay>>() {}.type
                                val dayList: List<CalendarDay> = gson.fromJson<List<CalendarDay>>(calJson, dayListType).orEmpty()
                                val entities = dayList.map { CalendarDayEntity.fromDomainModel(it) }
                                if (entities.isNotEmpty()) {
                                    calendarDao.insertCalendarDays(entities)
                                } else {
                                    calendarDao.deleteDaysForYear(year)
                                    emptyCalYears.add(year)
                                }
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "calendar_data sync skipped for $year: ${e.message}")
                        }
                    }
                    currentStep++

                    // Vivah Muhurt (विवाह मुहूर्त स्वतंत्र फाईल)
                    val vivahFileName = config.vivahFile
                    if (!vivahFileName.isNullOrBlank()) {
                        onProgress(
                            0.05f + (currentStep.toFloat() / totalSteps) * 0.9f,
                            "$year विवाह मुहूर्त डाऊनलोड होत आहे..."
                        )
                        try {
                            val vivahJson = if (vivahFileName.endsWith(".enc")) {
                                val encryptedBytes = downloadFileBytesWithFallback(vivahFileName, versionResponse.version)
                                CryptoManager.decrypt(encryptedBytes)
                            } else {
                                downloadFileTextWithFallback(vivahFileName, versionResponse.version)
                            }
                            if (vivahJson.isNotBlank()) {
                                calendarDao.insertVivahMuhurt(
                                    com.marathi.vedcalendar.data.local.entity.VivahMuhurtEntity(
                                        year = year,
                                        jsonContent = vivahJson
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "vivah_muhurt sync skipped for $year: ${e.message}")
                        }
                    }
                    currentStep++

                    // Chaturthi (चतुर्थी स्वतंत्र फाईल)
                    val chaturthiFileName = config.chaturthiFile
                    if (!chaturthiFileName.isNullOrBlank()) {
                        onProgress(
                            0.05f + (currentStep.toFloat() / totalSteps) * 0.9f,
                            "$year चतुर्थी माहिती डाऊनलोड होत आहे..."
                        )
                        try {
                            val chaturthiJson = if (chaturthiFileName.endsWith(".enc")) {
                                val encryptedBytes = downloadFileBytesWithFallback(chaturthiFileName, versionResponse.version)
                                CryptoManager.decrypt(encryptedBytes)
                            } else {
                                downloadFileTextWithFallback(chaturthiFileName, versionResponse.version)
                            }
                            if (chaturthiJson.isNotBlank()) {
                                calendarDao.insertChaturthi(
                                    com.marathi.vedcalendar.data.local.entity.ChaturthiEntity(
                                        year = year,
                                        jsonContent = chaturthiJson
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "chaturthi sync skipped for $year: ${e.message}")
                        }
                    }
                    currentStep++

                    // Ekadashi (एकादशी स्वतंत्र फाईल)
                    val ekadashiFileName = config.ekadashiFile
                    if (!ekadashiFileName.isNullOrBlank()) {
                        onProgress(
                            0.05f + (currentStep.toFloat() / totalSteps) * 0.9f,
                            "$year एकादशी माहिती डाऊनलोड होत आहे..."
                        )
                        try {
                            val ekadashiJson = if (ekadashiFileName.endsWith(".enc")) {
                                val encryptedBytes = downloadFileBytesWithFallback(ekadashiFileName, versionResponse.version)
                                CryptoManager.decrypt(encryptedBytes)
                            } else {
                                downloadFileTextWithFallback(ekadashiFileName, versionResponse.version)
                            }
                            if (ekadashiJson.isNotBlank()) {
                                calendarDao.insertEkadashi(
                                    com.marathi.vedcalendar.data.local.entity.EkadashiEntity(
                                        year = year,
                                        jsonContent = ekadashiJson
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "ekadashi sync skipped for $year: ${e.message}")
                        }
                    }
                    currentStep++

                    // Govt Holidays (शासकीय सुट्ट्या स्वतंत्र फाईल)
                    val govtHolidaysFileName = config.govtHolidaysFile
                    if (!govtHolidaysFileName.isNullOrBlank()) {
                        onProgress(
                            0.05f + (currentStep.toFloat() / totalSteps) * 0.9f,
                            "$year शासकीय सुट्ट्या डाऊनलोड होत आहे..."
                        )
                        try {
                            val govtJson = if (govtHolidaysFileName.endsWith(".enc")) {
                                val encryptedBytes = downloadFileBytesWithFallback(govtHolidaysFileName, versionResponse.version)
                                CryptoManager.decrypt(encryptedBytes)
                            } else {
                                downloadFileTextWithFallback(govtHolidaysFileName, versionResponse.version)
                            }
                            if (govtJson.isNotBlank()) {
                                calendarDao.insertGovtHolidays(
                                    com.marathi.vedcalendar.data.local.entity.GovtHolidaysEntity(
                                        year = year,
                                        jsonContent = govtJson
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "govt_holidays sync skipped for $year: ${e.message}")
                        }
                    }
                    currentStep++

                    // Rashi Bhavishya
                    val rashiFileName = config.rashiFile
                    if (rashiFileName.isNotBlank()) {
                        onProgress(
                            (0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f),
                            "$year राशी भविष्य डाऊनलोड होत आहे..."
                        )
                        try {
                            val rashiJson = if (rashiFileName.endsWith(".enc")) {
                                val encryptedBytes = downloadFileBytesWithFallback(rashiFileName, versionResponse.version)
                                CryptoManager.decrypt(encryptedBytes)
                            } else {
                                downloadFileTextWithFallback(rashiFileName, versionResponse.version)
                            }
                            if (rashiJson.isNotBlank()) {
                                calendarDao.insertRashiBhavishya(RashiBhavishyaEntity(year = year, jsonContent = rashiJson))
                                com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource.updateRashiJson(year, rashiJson)
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "Optional rashi sync skipped for $year: ${e.message}")
                        }
                    }
                    currentStep++

                    // Panchang Table (मासिक पंचांग महातक्ता)
                    val panchangTableFileName = config.panchangTableFile
                    if (!panchangTableFileName.isNullOrBlank()) {
                        onProgress(
                            (0.05f + (currentStep.toFloat() / totalSteps) * 0.9f).coerceAtMost(0.95f),
                            "$year पंचांग तक्ता डाऊनलोड होत आहे..."
                        )
                        try {
                            val tableJson = if (panchangTableFileName.endsWith(".enc")) {
                                val encryptedBytes = downloadFileBytesWithFallback(panchangTableFileName, versionResponse.version)
                                CryptoManager.decrypt(encryptedBytes)
                            } else {
                                downloadFileTextWithFallback(panchangTableFileName, versionResponse.version)
                            }
                            if (tableJson.isNotBlank()) {
                                calendarDao.insertPanchangTable(com.marathi.vedcalendar.data.local.entity.PanchangTableEntity(year = year, jsonContent = tableJson))
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "Optional panchang_table sync skipped for $year: ${e.message}")
                        }
                    }
                    currentStep++
                }
            }

            // 2. Old year cleanup (delete local DB data for deleted/inactive years)
            if (activeYears.isNotEmpty()) {
                calendarDao.deleteDaysNotInYears(activeYears)
                calendarDao.deletePanchangExtrasNotInYears(activeYears)
                calendarDao.deleteVivahMuhurtNotInYears(activeYears)
                calendarDao.deleteChaturthiNotInYears(activeYears)
                calendarDao.deleteEkadashiNotInYears(activeYears)
                calendarDao.deleteGovtHolidaysNotInYears(activeYears)
                calendarDao.deleteRashiBhavishyaNotInYears(activeYears)
                calendarDao.deletePanchangTablesNotInYears(activeYears)
            }

            // 2.5 आरती संग्रह सिंक (Aarti Sync)
            val remoteAartiVersion = versionResponse.aartiVersion
            val localAartiVersion = prefs.getInt(PREF_LOCAL_AARTI_VERSION, 0)
            val aartiLocalFile = java.io.File(context.filesDir, AARTI_DATA_FILE_NAME)

            if (forceDownload || !aartiLocalFile.exists() || remoteAartiVersion > localAartiVersion) {
                try {
                    val aartiFileName = versionResponse.aartiFile.ifBlank { "aarti_data.enc" }
                    onProgress(0.95f, "आरती संग्रह डाऊनलोड होत आहे...")
                    val aartiJson = if (aartiFileName.endsWith(".enc")) {
                        val encryptedBytes = downloadFileBytesWithFallback(aartiFileName, versionResponse.version)
                        CryptoManager.decrypt(encryptedBytes)
                    } else {
                        downloadFileTextWithFallback(aartiFileName, versionResponse.version)
                    }
                    if (aartiJson.isNotBlank()) {
                        aartiLocalFile.writeText(aartiJson)
                        prefs.edit().putInt(PREF_LOCAL_AARTI_VERSION, remoteAartiVersion).apply()
                        Log.d(TAG, "Aarti data synced successfully! Version $remoteAartiVersion saved to ${aartiLocalFile.name}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to sync aarti data: ${e.message}", e)
                }
            }

            // 2.6 स्टेटस फोटो मॅनिफेस्ट व फोटो सिंक (हटवलेले फोटो कॅशमधून आपोआप डिलीट)
            syncStatusPhotosInternal(versionResponse, forceDownload = forceDownload)

            // 3. Save local version & active years
            prefs.edit()
                .putInt(PREF_LOCAL_DATA_VERSION, versionResponse.version)
                .putString(PREF_ACTIVE_YEARS, activeYears.joinToString(","))
                .putString(PREF_EMPTY_CALENDAR_YEARS, emptyCalYears.sorted().joinToString(","))
                .apply()

            // 4. Invalidate memory cache so UI immediately reflects updated data without restart
            try {
                com.marathi.vedcalendar.data.datasource.PanchangExtrasDataSource.clearCache()
                com.marathi.vedcalendar.data.datasource.RashiBhavishyaDataSource.clearCache()
                val app = context.applicationContext as? com.marathi.vedcalendar.MarathiCalendarApp
                app?.container?.localDataSource?.clearCache()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear in-memory cache: ${e.message}")
            }

            onProgress(1.0f, "पंचांग व राशी भविष्य डेटा यशस्वीरीत्या लोड झाला!")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed: ${e.message}", e)
            Result.failure(e)
        } finally {
            syncMutex.unlock()
        }
    }

    suspend fun clearIncompleteData() = withContext(Dispatchers.IO) {
        try {
            calendarDao.clearAllCalendarDays()
            calendarDao.clearAllVivahMuhurt()
            calendarDao.clearAllChaturthi()
            calendarDao.clearAllEkadashi()
            calendarDao.clearAllGovtHolidays()
            calendarDao.clearAllRashiBhavishya()
        } catch (e: Exception) {
            Log.e(TAG, "Clear incomplete data failed: ${e.message}", e)
        }
    }

    /**
     * ऑन-रेझ्युम किंवा मॅन्युअल रिफ्रेशवेळी फक्त रिमोट फिचर फ्लॅग्स तात्काळ तपासणे व अपडेट करणे
     */
    suspend fun syncFeatureFlagsOnly(): Boolean = withContext(Dispatchers.IO) {
        try {
            if (!isNetworkAvailable()) return@withContext false
            val versionResponse = getOrFetchVersionResponse()
            applyFeatureFlags(versionResponse)
            Log.d(TAG, "syncFeatureFlagsOnly success: ads=${versionResponse.enableAds}, banner=${versionResponse.enableBannerAds}, forceTest=${versionResponse.forceTestAds}")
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
            syncStatusPhotosInternal(versionResponse, forceDownload = force)
            true
        } catch (e: Exception) {
            Log.w(TAG, "syncStatusPhotosOnly error: ${e.message}")
            false
        }
    }

    private suspend fun syncStatusPhotosInternal(versionResponse: VersionResponse, forceDownload: Boolean) {
        StatusPhotoRepository.syncManifestAndPhotos(
            context = context,
            remoteVersion = versionResponse.statusPhotosVersion,
            manifestFileName = versionResponse.statusPhotosFile.ifBlank { "status_photos_manifest.json" },
            downloadText = { fileName -> downloadFileTextWithFallback(fileName, versionResponse.statusPhotosVersion) },
            downloadBytes = { fileName -> downloadFileBytesWithFallback(fileName, versionResponse.statusPhotosVersion) },
            forceDownload = forceDownload
        )
        StatusTitleRepository.syncConfig(
            context = context,
            remoteVersion = versionResponse.statusTitlesVersion,
            fileName = versionResponse.statusTitlesFile.ifBlank { "status_titles.json" },
            downloadText = { fileName -> downloadFileTextWithFallback(fileName, versionResponse.statusTitlesVersion) },
            forceDownload = forceDownload
        )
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
            } catch (ex: Exception) {
                Log.w(TAG, "CDN fetch failed (${ex.message}), trying fastly fallback...")
                val fastlyV2Url = AppSecurityConfig.DATA_VERSION_CHECK_URL.replace("/version.json", "/${DATA_API_PREFIX}version.json")
                val bytes = downloadBytes("${fastlyV2Url}$timestamp")
                Pair(String(bytes, Charsets.UTF_8), bytes)
            }
        }
    }

    internal fun parseVersionResponse(rawString: String, rawBytes: ByteArray? = null): VersionResponse {
        var text = rawString.trim().removePrefix("\uFEFF")

        // 1. यदि पाठ्य में सीधे { से शुरुआत नहीं हो रही है और rawBytes उपलब्ध हैं, तो कूटबद्धता (Decryption) जांचें
        if (rawBytes != null && rawBytes.isNotEmpty() && !text.startsWith("{")) {
            try {
                val decrypted = CryptoManager.decrypt(rawBytes)
                val cleanDecrypted = decrypted.trim().removePrefix("\uFEFF")
                if (cleanDecrypted.startsWith("{") || cleanDecrypted.startsWith("\"")) {
                    text = cleanDecrypted
                }
            } catch (_: Exception) {
                // Decryption not applicable, proceed with raw text
            }
        }

        // 2. JsonElement द्वारा पार्सिंग (डबल-एन्कोडेड JSON स्ट्रिंग किंवा प्रिमिटिव्ह स्ट्रिंग हाताळण्यासाठी)
        var element: JsonElement? = null
        try {
            element = gson.fromJson(text, JsonElement::class.java)
        } catch (_: Exception) {
            if (rawBytes != null && rawBytes.isNotEmpty()) {
                try {
                    val decrypted = CryptoManager.decrypt(rawBytes)
                    text = decrypted.trim().removePrefix("\uFEFF")
                    element = gson.fromJson(text, JsonElement::class.java)
                } catch (_: Exception) {
                    // Ignore
                }
            }
        }

        // 3. स्ट्रिंग प्रिमिटिव्हमध्ये वेढलेले स्ट्रिंग्स (e.g. "{\"version\": 96...}") unwrapping
        var depth = 0
        while (element != null && element.isJsonPrimitive && element.asJsonPrimitive.isString && depth < 3) {
            val unwrapped = element.asString.trim().removePrefix("\uFEFF")
            if (unwrapped.startsWith("{") || unwrapped.startsWith("\"")) {
                element = try {
                    gson.fromJson(unwrapped, JsonElement::class.java)
                } catch (_: Exception) {
                    break
                }
            } else {
                break
            }
            depth++
        }

        if (element != null && element.isJsonObject) {
            return gson.fromJson(element, VersionResponse::class.java)
        }

        if (element != null && element.isJsonPrimitive) {
            throw IOException("Expected JSON object for VersionResponse, but received primitive string: ${element.asString.take(100)}")
        }

        return gson.fromJson(text, VersionResponse::class.java)
    }

    private fun applyFeatureFlags(response: VersionResponse) {
        FeatureFlags.setStatusShareEnabled(context, response.enableStatusShare)
        FeatureFlags.setTodayMarqueeEnabled(context, response.enableTodayMarquee)
        FeatureFlags.setGoldSilverEnabled(context, response.enableGoldSilver)
        FeatureFlags.updateAdFlags(
            context = context,
            enableAds = response.enableAds,
            enableBannerAds = response.enableBannerAds,
            enableInterstitialAds = response.enableInterstitialAds,
            forceTestAds = response.forceTestAds,
            interstitialInterval = response.interstitialInterval,
            enableNativeAds = response.enableNativeAds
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
