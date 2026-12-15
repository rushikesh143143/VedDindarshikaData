package com.marathi.vedcalendar.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.marathi.vedcalendar.util.EventHonorificEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class StatusPhotoItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("date") val date: String = "",
    @SerializedName("event") val event: String = "",
    @SerializedName("file_name") val fileName: String = "",
    @SerializedName("repeat_yearly") val repeatYearly: Boolean = false,
    @SerializedName("updated_at") val updatedAt: String = ""
)

data class StatusPhotosManifest(
    @SerializedName("version") val version: Int = 1,
    @SerializedName("last_updated") val lastUpdated: String = "",
    @SerializedName("items") val items: List<StatusPhotoItem> = emptyList()
)

object StatusPhotoRepository {

    private const val TAG = "StatusPhotoRepository"
    private const val CACHE_DIR_NAME = "status_photos_cache"
    private const val MANIFEST_FILE_NAME = "status_photos_manifest.json"
    private const val PREF_LOCAL_STATUS_PHOTOS_VERSION = "pref_local_status_photos_version"
    private val gson = Gson()

    private fun activeLang(context: Context): String =
        com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)

    private fun prefKeyForLang(lang: String): String =
        if (lang == com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI) {
            PREF_LOCAL_STATUS_PHOTOS_VERSION
        } else {
            "${PREF_LOCAL_STATUS_PHOTOS_VERSION}_$lang"
        }

    fun getCacheDir(context: Context, lang: String = activeLang(context)): File {
        val dirName = if (lang == com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI) {
            CACHE_DIR_NAME
        } else {
            "${CACHE_DIR_NAME}_$lang"
        }
        val dir = File(context.filesDir, dirName)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private val thumbnailCache = java.util.Collections.synchronizedMap(
        object : LinkedHashMap<String, Bitmap>(32, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean = size > 48
        }
    )

    internal fun findMatchingItem(
        items: List<StatusPhotoItem>,
        date: String,
        eventName: String
    ): StatusPhotoItem? {
        if (items.isEmpty() || eventName.isBlank()) return null
        val rawNorm = normalizeEventName(eventName)
        val cleanNorm = normalizeEventName(EventHonorificEngine.cleanFestivalNameForBanner(eventName))

        // १. प्रथम अचूक (date + event) तपासा
        val exactMatch = items.firstOrNull { item ->
            item.date.trim() == date.trim() && isSameEvent(item.event, rawNorm, cleanNorm)
        }
        if (exactMatch != null) return exactMatch

        // २. न मिळाल्यास पर्याय २ (repeat_yearly == true) नुसार त्याच इव्हेंटचा फोटो शोधा
        return items.firstOrNull { item ->
            item.repeatYearly && isSameEvent(item.event, rawNorm, cleanNorm)
        }
    }

    /**
     * सुट्टीच्या यादीसाठी (Holiday List) स्मार्ट फोटो मॅचिंग:
     * १. अचूक तारीख + नाव
     * २. repeat_yearly + नाव / कंसातील व स्लॅशसह रूपे
     * ३. समान महिना-दिवस (MM-DD) + नाव
     * ४. डॅशबोर्डवर उपलब्ध असलेल्या संबंधित सणाचा / महापुरुषाचा फोटो
     */
    internal fun findMatchingHolidayItem(
        items: List<StatusPhotoItem>,
        date: String,
        holidayName: String
    ): StatusPhotoItem? {
        if (items.isEmpty() || holidayName.isBlank()) return null

        // १. प्रथम विद्यमान स्टँडर्ड मॅच तपासा
        findMatchingItem(items, date, holidayName)?.let { return it }

        val targetVariants = holidayEventVariants(holidayName)
        if (targetVariants.isEmpty()) return null

        val normDate = date.trim()
        val targetMonthDay = extractMonthDay(normDate)

        // २. अचूक तारीख + सुट्टीचे रूप (उदा. "दसरा (विजयादशमी)" <-> "दसरा", "श्री गणेश चतुर्थी" <-> "गणेश चतुर्थी")
        if (normDate.isNotEmpty()) {
            items.firstOrNull { item ->
                item.date.trim() == normDate && sharesHolidayVariant(item.event, targetVariants)
            }?.let { return it }
        }

        // ३. दरवर्षी पुनरावृत्ती (repeat_yearly) + सुट्टीचे रूप
        items.firstOrNull { item ->
            item.repeatYearly && sharesHolidayVariant(item.event, targetVariants)
        }?.let { return it }

        // ४. त्याच तारखेचा (MM-DD) फोटो इतर वर्षांतील असला तरी (उदा. २ ऑक्टोबर, १४ एप्रिल, १९ फेब्रुवारी)
        if (targetMonthDay != null) {
            items.filter { item ->
                extractMonthDay(item.date.trim()) == targetMonthDay && sharesHolidayVariant(item.event, targetVariants)
            }.maxByOrNull { it.date }?.let { return it }
        }

        // ५. हलत्या सणांसाठी (गणेश चतुर्थी, दसरा, दिवाळी इ.) नावावरून उपलब्ध स्टेटस फोटो
        return items.filter { item ->
            sharesHolidayVariant(item.event, targetVariants)
        }.maxByOrNull { it.date }
    }

    private fun extractMonthDay(isoDate: String): String? {
        val parts = isoDate.split("-")
        return if (parts.size == 3 && parts[1].length == 2 && parts[2].length == 2) {
            "${parts[1]}-${parts[2]}"
        } else {
            null
        }
    }

    private fun sharesHolidayVariant(candidate: String, targetVariants: Set<String>): Boolean {
        val candVariants = holidayEventVariants(candidate)
        return candVariants.any { it in targetVariants }
    }

    internal fun holidayEventVariants(name: String): Set<String> {
        val variants = LinkedHashSet<String>()
        fun addNormalized(raw: String) {
            val n = normalizeEventName(raw)
            if (n.isNotEmpty()) {
                variants.add(n)
                val noPrefix = n
                    .removePrefix("श्री ")
                    .removePrefix("भारतरत्न ")
                    .trim()
                if (noPrefix.isNotEmpty()) variants.add(noPrefix)
            }
        }

        addNormalized(name)
        addNormalized(EventHonorificEngine.cleanFestivalNameForBanner(name))

        // "/" ने विभागलेले भाग (उदा. "दिवाळी पाडवा / बलिप्रतिपदा")
        val slashParts = name.split("/")
        for (part in slashParts) {
            val trimmedPart = part.trim()
            if (trimmedPart.isEmpty()) continue
            addNormalized(trimmedPart)

            // कंसाबाहेरील मुख्य नाव (उदा. "दसरा (विजयादशमी)" -> "दसरा", "लक्ष्मीपूजन (दिवाळी)" -> "लक्ष्मीपूजन")
            val beforeParen = trimmedPart.substringBefore("(").trim()
            if (beforeParen.isNotEmpty()) {
                addNormalized(beforeParen)
            }

            // कंसातील पर्यायी नाव (उदा. "विजयादशमी", "दिवाळी", "होळी", "नाताळ")
            val parenRegex = Regex("\\(([^)]+)\\)")
            for (match in parenRegex.findAll(trimmedPart)) {
                val inner = match.groupValues.getOrNull(1)?.trim().orEmpty()
                if (inner.length >= 3) {
                    addNormalized(inner)
                }
            }
        }
        return variants
    }

    private fun isSameEvent(candidate: String, rawNorm: String, cleanNorm: String): Boolean {
        val candRaw = normalizeEventName(candidate)
        val candClean = normalizeEventName(EventHonorificEngine.cleanFestivalNameForBanner(candidate))
        return candRaw == rawNorm || candRaw == cleanNorm || candClean == rawNorm || candClean == cleanNorm
    }

    private fun normalizeEventName(value: String): String {
        return value.trim().replace(Regex("\\s+"), " ").lowercase()
    }

    private fun safeLogD(msg: String) {
        try { Log.d(TAG, msg) } catch (_: Throwable) {}
    }

    private fun safeLogW(msg: String) {
        try { Log.w(TAG, msg) } catch (_: Throwable) {}
    }

    internal fun pruneDeletedCachedPhotos(cacheDir: File, validFileNames: Set<String>) {
        if (!cacheDir.exists()) return
        val normalizedValid = validFileNames.map { it.trim().replace('\\', '/').trimStart('/') }.toSet()
        for (file in cacheDir.walkTopDown()) {
            if (!file.isFile) continue
            val relPath = file.relativeTo(cacheDir).path.replace('\\', '/')
            if (relPath == MANIFEST_FILE_NAME) continue
            if (relPath !in normalizedValid) {
                val deleted = file.delete()
                safeLogD("Pruned deleted status photo '$relPath': $deleted")
            }
        }
        cacheDir.walkBottomUp().forEach { dir ->
            if (dir.isDirectory && dir != cacheDir && (dir.listFiles()?.isEmpty() == true)) {
                dir.delete()
            }
        }
    }

    private fun parseManifestJson(jsonString: String): StatusPhotosManifest {
        val text = jsonString.trim().removePrefix("\uFEFF")
        var element: com.google.gson.JsonElement? = try {
            gson.fromJson(text, com.google.gson.JsonElement::class.java)
        } catch (_: Exception) {
            null
        }

        var depth = 0
        while (element != null && element.isJsonPrimitive && element.asJsonPrimitive.isString && depth < 3) {
            val unwrapped = element.asString.trim().removePrefix("\uFEFF")
            if (unwrapped.startsWith("{") || unwrapped.startsWith("\"")) {
                element = try {
                    gson.fromJson(unwrapped, com.google.gson.JsonElement::class.java)
                } catch (_: Exception) {
                    break
                }
            } else {
                break
            }
            depth++
        }

        if (element != null && element.isJsonObject) {
            return gson.fromJson(element, StatusPhotosManifest::class.java) ?: StatusPhotosManifest()
        }
        return gson.fromJson(text, StatusPhotosManifest::class.java) ?: StatusPhotosManifest()
    }

    fun readLocalManifest(context: Context): StatusPhotosManifest? {
        return try {
            val manifestFile = File(getCacheDir(context), MANIFEST_FILE_NAME)
            if (!manifestFile.exists()) return null
            parseManifestJson(manifestFile.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read local status photos manifest: ${e.message}")
            null
        }
    }

    suspend fun getPortraitForEvent(
        context: Context,
        date: String,
        eventName: String
    ): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val manifest = readLocalManifest(context) ?: return@withContext null
            val item = findMatchingItem(manifest.items, date, eventName) ?: return@withContext null
            val photoFile = File(getCacheDir(context), item.fileName)
            decodePortraitFile(photoFile, maxDim = 1080)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to decode portrait for $date / $eventName: ${e.message}")
            null
        }
    }

    suspend fun getPortraitForHoliday(
        context: Context,
        date: String,
        holidayName: String,
        maxDim: Int = 256
    ): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val manifest = readLocalManifest(context) ?: return@withContext null
            val item = findMatchingHolidayItem(manifest.items, date, holidayName) ?: return@withContext null
            val cacheKey = "${activeLang(context)}|${item.fileName}|$maxDim"
            thumbnailCache[cacheKey]?.takeIf { !it.isRecycled }?.let { return@withContext it }

            val photoFile = File(getCacheDir(context), item.fileName)
            val decoded = decodePortraitFile(photoFile, maxDim = maxDim)
            if (decoded != null) {
                thumbnailCache[cacheKey] = decoded
            }
            decoded
        } catch (e: Exception) {
            Log.w(TAG, "Failed to decode holiday portrait for $date / $holidayName: ${e.message}")
            null
        }
    }

    private fun decodePortraitFile(photoFile: File, maxDim: Int): Bitmap? {
        if (!photoFile.exists() || photoFile.length() <= 0L) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(photoFile.absolutePath, bounds)
        var sampleSize = 1
        if (bounds.outWidth > maxDim || bounds.outHeight > maxDim) {
            val halfW = bounds.outWidth / 2
            val halfH = bounds.outHeight / 2
            while ((halfW / sampleSize) >= maxDim && (halfH / sampleSize) >= maxDim) {
                sampleSize *= 2
            }
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeFile(photoFile.absolutePath, opts)
    }

    suspend fun syncManifestAndPhotos(
        context: Context,
        remoteVersion: Int,
        manifestFileName: String,
        downloadText: (String) -> String,
        downloadBytes: (String) -> ByteArray,
        forceDownload: Boolean = false,
        lang: String = activeLang(context)
    ) = withContext(Dispatchers.IO) {
        try {
            val prefs = context.getSharedPreferences("calendar_sync_prefs", Context.MODE_PRIVATE)
            val prefKey = prefKeyForLang(lang)
            val localVersion = prefs.getInt(prefKey, 0)
            val cacheDir = getCacheDir(context, lang)
            val manifestFile = File(cacheDir, MANIFEST_FILE_NAME)

            val manifestJson = if (forceDownload || !manifestFile.exists() || remoteVersion > localVersion) {
                downloadText(manifestFileName.ifBlank { MANIFEST_FILE_NAME })
            } else {
                manifestFile.readText(Charsets.UTF_8)
            }

            if (manifestJson.isBlank()) return@withContext

            val manifest = parseManifestJson(manifestJson)

            // सर्व्हर मॅनिफेस्ट जतन करा
            manifestFile.writeText(manifestJson, Charsets.UTF_8)

            // सर्व्हरवर नसलेले सर्व जुने फोटो लोकल कॅशमधून त्वरित डिलीट करा
            val validFiles = manifest.items
                .map { it.fileName.trim().replace('\\', '/').trimStart('/') }
                .filter { it.isNotBlank() }
                .toSet()
            pruneDeletedCachedPhotos(cacheDir, validFiles)

            // नवीन किंवा मिसिंग फोटो डाउनलोड करा
            for (item in manifest.items) {
                val fileName = item.fileName.trim().replace('\\', '/').trimStart('/')
                if (fileName.isBlank()) continue
                val targetFile = File(cacheDir, fileName)
                if (forceDownload || !targetFile.exists() || targetFile.length() <= 0L || remoteVersion > localVersion) {
                    try {
                        val bytes = downloadBytes(fileName)
                        if (bytes.isNotEmpty()) {
                            targetFile.parentFile?.mkdirs()
                            val tmpFile = File(cacheDir, "$fileName.tmp")
                            tmpFile.parentFile?.mkdirs()
                            tmpFile.writeBytes(bytes)
                            if (targetFile.exists()) targetFile.delete()
                            tmpFile.renameTo(targetFile)
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to download status photo $fileName: ${e.message}")
                    }
                }
            }

            thumbnailCache.clear()
            prefs.edit().putInt(prefKey, remoteVersion).apply()
            safeLogD("Status photos synced ($lang): version=$remoteVersion, items=${manifest.items.size}")
        } catch (e: Exception) {
            safeLogW("Status photo manifest sync skipped: ${e.message}")
        }
    }
}
