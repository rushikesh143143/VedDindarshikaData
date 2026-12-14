package com.marathi.vedcalendar.data.remote

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import com.marathi.vedcalendar.util.EventHonorificEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class StatusTitlesConfig(
    @SerializedName("version") val version: Int = 1,
    @SerializedName("last_updated") val lastUpdated: String = "",
    @SerializedName("master_titles") val masterTitles: List<String> = emptyList(),
    @SerializedName("event_titles") val eventTitles: Map<String, List<String>> = emptyMap()
)

object StatusTitleRepository {

    private const val TAG = "StatusTitleRepository"
    private const val CONFIG_FILE_NAME = "status_titles.json"
    private const val PREF_LOCAL_STATUS_TITLES_VERSION = "pref_local_status_titles_version"
    private val gson = Gson()

    val DEFAULT_MASTER_TITLES = listOf(
        "॥ श्री गणेशाय नमः ॥",
        "॥ पावन स्मृतीस शतशः प्रणाम ॥",
        "॥ विनम्र अभिवादन ॥",
        "॥ भावपूर्ण श्रद्धांजली ॥",
        "॥ जय हिंद • वंदे मातरम् ॥",
        "॥ जय जय महाराष्ट्र माझा ॥",
        "॥ जय भवानी • जय शिवाजी ॥",
        "॥ गणपती बाप्पा मोरया ॥",
        "॥ जय श्री राम ॥",
        "॥ जय श्री कृष्ण ॥",
        "॥ जय हरी विठ्ठल ॥",
        "॥ श्री गुरुदेव दत्त ॥",
        "॥ उदो बोला उदो अंबेचा ॥",
        "॥ शुभ दीपावली ॥",
        "॥ नूतन वर्षाभिनंदन ॥",
        "॥ हर हर महादेव ॥",
        "॥ नमो बुद्धाय ॥",
        "॥ सत्यमेव जयते ॥"
    )

    private fun normalizeEventKey(value: String): String {
        return value.trim().replace(Regex("\\s+"), " ").lowercase()
    }

    private fun safeLogD(msg: String) {
        try { Log.d(TAG, msg) } catch (_: Throwable) {}
    }

    private fun safeLogW(msg: String) {
        try { Log.w(TAG, msg) } catch (_: Throwable) {}
    }

    internal fun parseConfigJson(jsonString: String): StatusTitlesConfig {
        val text = jsonString.trim().removePrefix("\uFEFF")
        var element: JsonElement? = try {
            gson.fromJson(text, JsonElement::class.java)
        } catch (_: Exception) {
            null
        }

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
            return gson.fromJson(element, StatusTitlesConfig::class.java) ?: StatusTitlesConfig()
        }
        return gson.fromJson(text, StatusTitlesConfig::class.java) ?: StatusTitlesConfig()
    }

    internal fun resolveTitlesForEvent(
        config: StatusTitlesConfig?,
        eventName: String,
        fallbackDefault: String
    ): List<String> {
        if (config != null && eventName.isNotBlank() && config.eventTitles.isNotEmpty()) {
            val rawNorm = normalizeEventKey(eventName)
            val cleanNorm = normalizeEventKey(EventHonorificEngine.cleanFestivalNameForBanner(eventName))

            val matchedEntry = config.eventTitles.entries.firstOrNull { (k, _) ->
                normalizeEventKey(k) == rawNorm
            } ?: config.eventTitles.entries.firstOrNull { (k, _) ->
                val kClean = normalizeEventKey(EventHonorificEngine.cleanFestivalNameForBanner(k))
                val kRaw = normalizeEventKey(k)
                kRaw == cleanNorm || kClean == rawNorm || kClean == cleanNorm
            }

            if (matchedEntry != null) {
                return matchedEntry.value.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            }
        }
        return listOf(fallbackDefault.trim()).filter { it.isNotEmpty() }
    }

    private fun activeLang(context: Context): String =
        com.marathi.vedcalendar.util.LanguageManager.getSelectedLanguage(context)

    private fun configFileNameForLang(lang: String): String =
        if (lang == com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI) {
            CONFIG_FILE_NAME
        } else {
            "status_titles_$lang.json"
        }

    private fun prefKeyForLang(lang: String): String =
        if (lang == com.marathi.vedcalendar.util.LanguageManager.LANG_MARATHI) {
            PREF_LOCAL_STATUS_TITLES_VERSION
        } else {
            "${PREF_LOCAL_STATUS_TITLES_VERSION}_$lang"
        }

    fun readLocalConfig(context: Context, lang: String = activeLang(context)): StatusTitlesConfig? {
        return try {
            val file = File(context.filesDir, configFileNameForLang(lang))
            if (!file.exists()) return null
            parseConfigJson(file.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            safeLogW("Failed to read local status_titles.json: ${e.message}")
            null
        }
    }

    suspend fun syncConfig(
        context: Context,
        remoteVersion: Int,
        fileName: String,
        downloadText: (String) -> String,
        forceDownload: Boolean = false,
        lang: String = activeLang(context)
    ) = withContext(Dispatchers.IO) {
        try {
            val prefs = context.getSharedPreferences("calendar_sync_prefs", Context.MODE_PRIVATE)
            val prefKey = prefKeyForLang(lang)
            val localVersion = prefs.getInt(prefKey, 0)
            val targetFile = File(context.filesDir, configFileNameForLang(lang))

            if (!forceDownload && targetFile.exists() && remoteVersion <= localVersion) {
                return@withContext
            }

            val rawJson = downloadText(fileName.ifBlank { CONFIG_FILE_NAME })
            if (rawJson.isBlank()) return@withContext

            parseConfigJson(rawJson)
            targetFile.writeText(rawJson, Charsets.UTF_8)
            prefs.edit().putInt(prefKey, remoteVersion).apply()
            safeLogD("Status titles synced ($lang): version=$remoteVersion")
        } catch (e: Exception) {
            safeLogW("Status titles sync skipped: ${e.message}")
        }
    }
}
