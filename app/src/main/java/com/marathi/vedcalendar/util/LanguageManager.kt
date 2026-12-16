package com.marathi.vedcalendar.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * ॲपची भाषा व्यवस्थापन (English / मराठी / हिन्दी) आणि अंकांचे स्थानिक स्वरूप (0-9 / ०-९)
 */
object LanguageManager {
    const val LANG_MARATHI = "mr"
    const val LANG_ENGLISH = "en"
    const val LANG_HINDI = "hi"

    private const val PREF_NAME = "ved_language_prefs"
    private const val KEY_SELECTED_LANG = "selected_language"
    private const val KEY_LANGUAGE_CHOSEN = "is_language_chosen"

    @Volatile
    private var cachedLang: String? = null

    var currentLangState by mutableStateOf(LANG_ENGLISH)
        private set

    var resourceSyncTick by mutableIntStateOf(0)
        private set

    fun normalizeLang(langCode: String?): String =
        when (langCode) {
            LANG_ENGLISH -> LANG_ENGLISH
            LANG_HINDI -> LANG_HINDI
            else -> LANG_MARATHI
        }

    fun init(context: Context) {
        val effective = getEffectiveUiLanguage(context)
        cachedLang = effective
        currentLangState = effective
        applyLocaleToProcess(effective)
        applyLanguageToContextResources(context, effective)
    }

    fun getSelectedLanguage(context: Context): String {
        cachedLang?.let { return it }
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val stored = prefs.getString(KEY_SELECTED_LANG, null)
        val resolved = if (stored != null) {
            normalizeLang(stored)
        } else if (hasChosenLanguage(context)) {
            LANG_MARATHI
        } else {
            LANG_ENGLISH
        }
        cachedLang = resolved
        currentLangState = resolved
        return resolved
    }

    fun getEffectiveUiLanguage(context: Context): String {
        return if (hasChosenLanguage(context)) {
            getSelectedLanguage(context)
        } else {
            LANG_ENGLISH
        }
    }

    fun getCurrentLanguageOrDefault(): String = cachedLang ?: LANG_MARATHI

    fun isEnglish(context: Context? = null): Boolean {
        val lang = if (context != null) getSelectedLanguage(context) else getCurrentLanguageOrDefault()
        return lang == LANG_ENGLISH
    }

    fun isHindi(context: Context? = null): Boolean {
        val lang = if (context != null) getSelectedLanguage(context) else getCurrentLanguageOrDefault()
        return lang == LANG_HINDI
    }

    fun useDevanagariDigits(): Boolean = getCurrentLanguageOrDefault() != LANG_ENGLISH

    fun zeroDigitChar(): Char = if (useDevanagariDigits()) '०' else '0'

    fun setSelectedLanguage(context: Context, langCode: String, markChosen: Boolean = true) {
        val normalized = normalizeLang(langCode)
        cachedLang = normalized
        currentLangState = normalized
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().apply {
            putString(KEY_SELECTED_LANG, normalized)
            if (markChosen) putBoolean(KEY_LANGUAGE_CHOSEN, true)
            apply()
        }
        applyLocaleToProcess(normalized)
        applyLanguageToContextResources(context, normalized)
    }

    @Suppress("DEPRECATION")
    fun applyLanguageToContextResources(context: Context, langCode: String) {
        val normalized = normalizeLang(langCode)
        val locale = getLocale(normalized)
        Locale.setDefault(locale)
        fun updateRes(res: Resources?) {
            res ?: return
            val config = Configuration(res.configuration)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                config.setLocale(locale)
                config.setLocales(android.os.LocaleList(locale))
            } else {
                config.locale = locale
            }
            res.updateConfiguration(config, res.displayMetrics)
        }
        try {
            updateRes(context.resources)
            context.applicationContext?.let { appCtx ->
                if (appCtx !== context) updateRes(appCtx.resources)
            }
            context.findActivity()?.let { act ->
                if (act !== context) updateRes(act.resources)
            }
        } catch (_: Exception) {
            // Safe no-op in JVM unit tests without full Android Resources
        }
    }

    /**
     * WebView / AdView पहिल्यांदा सुरू होताना Android चे Resources / Locale बदलू शकतात;
     * तसे झाल्यास तात्काळ निवडलेली भाषा पुन्हा लागू करून Compose ला रिफ्रेश सिग्नल देते.
     */
    fun ensureResourcesMatchLanguage(context: Context) {
        val targetLang = currentLangState
        val targetLanguageTag = getLocale(targetLang).language
        val currentLocale = try {
            val locales = context.resources.configuration.locales
            if (!locales.isEmpty) locales[0]?.language else null
        } catch (_: Exception) {
            null
        }
        val appLocale = try {
            val locales = context.applicationContext?.resources?.configuration?.locales
            if (locales != null && !locales.isEmpty) locales[0]?.language else null
        } catch (_: Exception) {
            null
        }
        val defaultLocale = Locale.getDefault().language
        applyLocaleToProcess(targetLang)
        applyLanguageToContextResources(context, targetLang)
        if (currentLocale != targetLanguageTag || appLocale != targetLanguageTag || defaultLocale != targetLanguageTag) {
            resourceSyncTick++
        }
    }

    fun hasChosenLanguage(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_LANGUAGE_CHOSEN, false)) return true

        // विद्यमान अपडेट करणाऱ्या युझरकडे आधीच मराठी डेटा असल्यास त्यांना पुन्हा डायलॉग न दाखवता मराठी निश्चित करणे
        val syncPrefs = context.getSharedPreferences("calendar_sync_prefs", Context.MODE_PRIVATE)
        val existingVersion = syncPrefs.getInt("pref_local_data_version", 0)
        if (existingVersion > 0) {
            setSelectedLanguage(context, LANG_MARATHI, markChosen = true)
            return true
        }
        return false
    }

    fun getLocale(langCode: String): Locale {
        return when (langCode) {
            LANG_ENGLISH -> Locale.forLanguageTag("en-US")
            LANG_HINDI -> Locale.forLanguageTag("hi-IN")
            else -> Locale.forLanguageTag("mr-IN")
        }
    }

    fun applyLocaleToProcess(langCode: String) {
        Locale.setDefault(getLocale(langCode))
    }

    fun createLocalizedConfig(base: Context, langCode: String): Configuration {
        val locale = getLocale(normalizeLang(langCode))
        val config = Configuration(base.resources.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
            config.setLocales(android.os.LocaleList(locale))
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
        }
        return config
    }

    @Suppress("DEPRECATION")
    fun wrapContextForLang(base: Context, langCode: String): Context {
        val normalized = normalizeLang(langCode)
        val locale = getLocale(normalized)
        Locale.setDefault(locale)
        val configSource = base.applicationContext ?: base
        val config = createLocalizedConfig(configSource, normalized)
        val localized = configSource.createConfigurationContext(config)
        try {
            val currentLang = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                localized.resources.configuration.locales.let { if (!it.isEmpty) it[0]?.language else null }
            } else {
                localized.resources.configuration.locale?.language
            }
            if (currentLang != locale.language) {
                localized.resources.updateConfiguration(config, localized.resources.displayMetrics)
            }
        } catch (_: Exception) {}
        return localized
    }

    fun wrapActivityContextForLang(base: Context, langCode: String): Context {
        val localizedConfigContext = wrapContextForLang(base, langCode)
        return LocalizedContextWrapper(base, localizedConfigContext)
    }

    fun wrapContext(base: Context): Context {
        val lang = getEffectiveUiLanguage(base)
        return wrapContextForLang(base, lang)
    }

    fun formatDigits(input: String): String {
        val devanagari = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
        return if (useDevanagariDigits()) {
            input.map { ch -> if (ch in '0'..'9') devanagari[ch - '0'] else ch }.joinToString("")
        } else {
            input.map { ch ->
                val idx = devanagari.indexOf(ch)
                if (idx >= 0) ('0' + idx) else ch
            }.joinToString("")
        }
    }

    fun formatDigits(number: Int): String = formatDigits(number.toString())

    internal fun resetForTest() {
        cachedLang = null
        currentLangState = LANG_ENGLISH
    }
}

private class LocalizedContextWrapper(
    base: Context,
    private val localizedBase: Context
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedBase.resources
    override fun getAssets(): AssetManager = localizedBase.assets
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun ProvideLocalizedContext(
    langCode: String = LanguageManager.currentLangState,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val syncTick = LanguageManager.resourceSyncTick
    val localizedContext = remember(baseContext, langCode, syncTick) {
        LanguageManager.wrapActivityContextForLang(baseContext, langCode)
    }
    val localizedConfig = remember(localizedContext, langCode, syncTick) {
        LanguageManager.createLocalizedConfig(localizedContext, langCode)
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig,
        androidx.compose.ui.platform.LocalResources provides localizedContext.resources,
        content = content
    )
}

