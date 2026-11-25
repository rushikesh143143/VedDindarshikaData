package com.marathi.vedcalendar.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.marathi.vedcalendar.data.local.dao.CalendarDao
import com.marathi.vedcalendar.data.local.database.AppDatabase
import com.marathi.vedcalendar.data.local.entity.CalendarDayEntity
import com.marathi.vedcalendar.data.local.entity.PanchangExtrasEntity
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
    @SerializedName("enable_status_share") val enableStatusShare: Boolean = false,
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
    @SerializedName("rashi_file") val rashiFile: String = "",
    @SerializedName("panchang_table_file") val panchangTableFile: String? = ""
)

sealed class SyncResult {
    object Success : SyncResult()
    data class Progress(val percentage: Float, val statusMessage: String) : SyncResult()
    data class Error(val exception: Throwable, val message: String) : SyncResult()
}

class CalendarSyncManager(private val context: Context) {

    private val calendarDao: CalendarDao = AppDatabase.getInstance(context).calendarDao()
    private val gson = Gson()

    private val prefs = context.getSharedPreferences("calendar_sync_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val TAG = "CalendarSyncManager"
        private const val GITHUB_API_VERSION_URL = "https://api.github.com/repos/rushikesh143143/VedDindarshikaData/contents/version.json"
        private const val PRIMARY_RAW_BASE_URL = "https://raw.githubusercontent.com/rushikesh143143/VedDindarshikaData/main/"
        private const val BASE_CDN_URL = "https://cdn.jsdelivr.net/gh/rushikesh143143/VedDindarshikaData@main/"
        // थेट GitHub वरून तात्काळ (No-cache) रिमोट कॉन्फिग मिळवण्यासाठी
        private const val PRIMARY_VERSION_URL = "${PRIMARY_RAW_BASE_URL}version.json"
        private const val FALLBACK_VERSION_URL = "${BASE_CDN_URL}version.json"
        private const val PREF_LOCAL_DATA_VERSION = "pref_local_data_version"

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

    suspend fun hasNewDataVersion(): Boolean = withContext(Dispatchers.IO) {
        try {
            val netAvailable = isNetworkAvailable()
            Log.d(TAG, "hasNewDataVersion check: netAvailable = $netAvailable")
            if (!netAvailable) return@withContext false
            val versionJsonString = fetchLatestVersionJson()
            Log.d(TAG, "hasNewDataVersion check: versionJson = $versionJsonString")
            val versionResponse = gson.fromJson(versionJsonString, VersionResponse::class.java)
            applyFeatureFlags(versionResponse)
            val localVersion = prefs.getInt(PREF_LOCAL_DATA_VERSION, 0)
            Log.d(TAG, "hasNewDataVersion: local=$localVersion, remote=${versionResponse.version}")
            versionResponse.version > localVersion
        } catch (e: Exception) {
            Log.e(TAG, "hasNewDataVersion error: ${e.message}", e)
            false
        }
    }

    suspend fun isDatabaseEmpty(): Boolean = withContext(Dispatchers.IO) {
        val count2026 = calendarDao.getDayCountForYear(2026)
        val count2027 = calendarDao.getDayCountForYear(2027)
        val rashi2026 = calendarDao.getRashiBhavishyaJson(2026)
        val rashi2027 = calendarDao.getRashiBhavishyaJson(2027)
        count2026 == 0 || count2027 == 0 || rashi2026.isNullOrBlank() || rashi2027.isNullOrBlank()
    }

    suspend fun syncData(
        forceDownload: Boolean = false,
        onProgress: (Float, String) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (!isNetworkAvailable()) {
                throw IOException("इंटरनेट कनेक्शन उपलब्ध नाही. कृपया इंटरनेट चालू करा.")
            }

            onProgress(0.05f, "सर्व्हरवरून आवृत्ती तपासत आहे...")
            val versionJsonString = fetchLatestVersionJson()
            val versionResponse = gson.fromJson(versionJsonString, VersionResponse::class.java)
            applyFeatureFlags(versionResponse)

            val localVersion = prefs.getInt(PREF_LOCAL_DATA_VERSION, 0)
            val isDbEmpty = isDatabaseEmpty()

            // If DB is populated and local version is already up-to-date, skip downloading
            if (!forceDownload && !isDbEmpty && localVersion >= versionResponse.version) {
                Log.d(TAG, "Database is already up to date (version $localVersion). Skipping download.")
                onProgress(1.0f, "डेटा आधीपासून अद्ययावत आहे.")
                return@withContext Result.success(Unit)
            }

            Log.d(TAG, "syncData: STARTING SYNC local=$localVersion, remote=${versionResponse.version}")

            val activeYears = versionResponse.activeYears
            val totalSteps = activeYears.size * 3
            var currentStep = 0

            // 1. Download and save data for each active year
            for (year in activeYears) {
                val yearKey = year.toString()
                val config = versionResponse.years[yearKey]

                if (config != null) {
                    // Calendar days
                    val calFileName = config.calendarFile
                    onProgress(
                        0.05f + (currentStep.toFloat() / totalSteps) * 0.9f,
                        "$year दिनदर्शिका पंचांग डाऊनलोड होत आहे..."
                    )

                    val calJson = if (calFileName.endsWith(".enc")) {
                        val encryptedBytes = downloadFileBytesWithFallback(calFileName, versionResponse.version)
                        CryptoManager.decrypt(encryptedBytes)
                    } else {
                        downloadFileTextWithFallback(calFileName, versionResponse.version)
                    }

                    val dayListType = object : TypeToken<List<CalendarDay>>() {}.type
                    val dayList: List<CalendarDay> = gson.fromJson(calJson, dayListType)
                    val entities = dayList.map { CalendarDayEntity.fromDomainModel(it) }

                    calendarDao.insertCalendarDays(entities)
                    currentStep++

                    // Panchang extras
                    val extrasFileName = config.extrasFile
                    onProgress(
                        0.05f + (currentStep.toFloat() / totalSteps) * 0.9f,
                        "$year सण व मुहूर्त डाऊनलोड होत आहे..."
                    )

                    val extrasJson = if (extrasFileName.endsWith(".enc")) {
                        val encryptedBytes = downloadFileBytesWithFallback(extrasFileName, versionResponse.version)
                        CryptoManager.decrypt(encryptedBytes)
                    } else {
                        downloadFileTextWithFallback(extrasFileName, versionResponse.version)
                    }

                    calendarDao.insertPanchangExtras(PanchangExtrasEntity(year = year, jsonContent = extrasJson))
                    currentStep++

                    // Rashi Bhavishya
                    val rashiFileName = config.rashiFile
                    if (rashiFileName.isNotBlank()) {
                        onProgress(
                            0.05f + (currentStep.toFloat() / totalSteps) * 0.9f,
                            "$year राशी भविष्य डाऊनलोड होत आहे..."
                        )

                        val rashiJson = if (rashiFileName.endsWith(".enc")) {
                            val encryptedBytes = downloadFileBytesWithFallback(rashiFileName, versionResponse.version)
                            CryptoManager.decrypt(encryptedBytes)
                        } else {
                            downloadFileTextWithFallback(rashiFileName, versionResponse.version)
                        }

                        calendarDao.insertRashiBhavishya(RashiBhavishyaEntity(year = year, jsonContent = rashiJson))
                        currentStep++
                    }

                    // Panchang Table (मासिक पंचांग महातक्ता)
                    val panchangTableFileName = config.panchangTableFile
                    if (!panchangTableFileName.isNullOrBlank()) {
                        onProgress(
                            0.05f + (currentStep.toFloat() / totalSteps) * 0.9f,
                            "$year पंचांग तक्ता डाऊनलोड होत आहे..."
                        )

                        val tableJson = if (panchangTableFileName.endsWith(".enc")) {
                            val encryptedBytes = downloadFileBytesWithFallback(panchangTableFileName, versionResponse.version)
                            CryptoManager.decrypt(encryptedBytes)
                        } else {
                            downloadFileTextWithFallback(panchangTableFileName, versionResponse.version)
                        }

                        calendarDao.insertPanchangTable(com.marathi.vedcalendar.data.local.entity.PanchangTableEntity(year = year, jsonContent = tableJson))
                        currentStep++
                    }
                }
            }

            // 2. Old year cleanup
            calendarDao.deleteDaysNotInYears(activeYears)
            calendarDao.deletePanchangExtrasNotInYears(activeYears)
            calendarDao.deleteRashiBhavishyaNotInYears(activeYears)
            calendarDao.deletePanchangTablesNotInYears(activeYears)

            // 3. Save local version
            prefs.edit().putInt(PREF_LOCAL_DATA_VERSION, versionResponse.version).apply()

            // 4. Invalidate memory cache so UI immediately reflects updated data without restart
            try {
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
        }
    }

    suspend fun clearIncompleteData() = withContext(Dispatchers.IO) {
        try {
            calendarDao.clearAllCalendarDays()
            calendarDao.clearAllPanchangExtras()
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
            val versionJsonString = fetchLatestVersionJson()
            val versionResponse = gson.fromJson(versionJsonString, VersionResponse::class.java)
            applyFeatureFlags(versionResponse)
            Log.d(TAG, "syncFeatureFlagsOnly success: ads=${versionResponse.enableAds}, banner=${versionResponse.enableBannerAds}, forceTest=${versionResponse.forceTestAds}")
            true
        } catch (e: Exception) {
            Log.w(TAG, "syncFeatureFlagsOnly error: ${e.message}")
            false
        }
    }

    private fun fetchLatestVersionJson(): String {
        return try {
            downloadGitHubApiText(GITHUB_API_VERSION_URL)
        } catch (e: Exception) {
            Log.w(TAG, "GitHub API fetch failed (${e.message}), trying raw URL...")
            try {
                downloadText("$PRIMARY_VERSION_URL?nocache=${System.currentTimeMillis()}")
            } catch (ex: Exception) {
                Log.w(TAG, "Primary raw fetch failed (${ex.message}), trying fallback...")
                downloadText("$FALLBACK_VERSION_URL?nocache=${System.currentTimeMillis()}")
            }
        }
    }

    private fun downloadGitHubApiText(urlString: String): String {
        val url = URL(urlString)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 10000
            requestMethod = "GET"
            doInput = true
            useCaches = false
            setRequestProperty("Connection", "close")
            setRequestProperty("User-Agent", "VedDindarshika-Android")
            setRequestProperty("Accept", "application/vnd.github.raw+json")
            setRequestProperty("Cache-Control", "no-cache")
        }
        connection.connect()
        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
            throw RuntimeException("HTTP ${connection.responseCode} on $urlString")
        }
        connection.inputStream.use { input ->
            return String(input.readBytes(), Charsets.UTF_8)
        }
    }

    private fun applyFeatureFlags(response: VersionResponse) {
        FeatureFlags.setStatusShareEnabled(context, response.enableStatusShare)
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
        val url = URL(urlString)
        val connection = (url.openConnection() as HttpURLConnection).apply {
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

        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
            throw RuntimeException("HTTP ${connection.responseCode} on $urlString")
        }

        connection.inputStream.use { input ->
            return input.readBytes()
        }
    }

    private fun downloadText(urlString: String): String {
        return String(downloadBytes(urlString), Charsets.UTF_8)
    }

    private fun downloadFileBytesWithFallback(fileName: String, version: Int): ByteArray {
        val rawUrl = "$PRIMARY_RAW_BASE_URL$fileName?v=$version&nocache=${System.currentTimeMillis()}"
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
        return try {
            downloadText(rawUrl)
        } catch (e: Exception) {
            Log.w(TAG, "Raw download failed for $fileName: ${e.message}, falling back to CDN")
            val cdnUrl = "$BASE_CDN_URL$fileName?v=$version"
            downloadText(cdnUrl)
        }
    }
}
