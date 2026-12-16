package com.marathi.vedcalendar.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.marathi.vedcalendar.R

/**
 * युझरने निवडलेल्या भाषेनुसार (English vs मराठी vs हिन्दी) अ‍ॅपचा लाँचर आयकॉन,
 * स्टेटस कार्ड आयकॉन आणि नोटिफिकेशन Large Icon सुरक्षितपणे स्विच करणारे मॅनेजर.
 */
object AppIconManager {
    private const val TAG = "AppIconManager"
    const val ALIAS_MARATHI = "com.marathi.vedcalendar.MainActivityMr"
    const val ALIAS_ENGLISH = "com.marathi.vedcalendar.MainActivityEn"
    const val ALIAS_HINDI = "com.marathi.vedcalendar.MainActivityHi"

    enum class AliasTarget(val className: String) {
        MARATHI(ALIAS_MARATHI),
        ENGLISH(ALIAS_ENGLISH),
        HINDI(ALIAS_HINDI)
    }

    fun targetAliasForLanguage(langCode: String): AliasTarget =
        when (LanguageManager.normalizeLang(langCode)) {
            LanguageManager.LANG_ENGLISH -> AliasTarget.ENGLISH
            LanguageManager.LANG_HINDI -> AliasTarget.HINDI
            else -> AliasTarget.MARATHI
        }

    fun targetAliasForLanguage(isEnglish: Boolean): AliasTarget =
        if (isEnglish) AliasTarget.ENGLISH else AliasTarget.MARATHI

    internal fun shouldSwitchAlias(
        targetState: Int,
        otherState: Int,
        targetIsDefaultEnabled: Boolean
    ): Boolean {
        val targetActive = targetState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
            (targetIsDefaultEnabled && targetState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        val otherIsDisabled = if (targetIsDefaultEnabled) {
            otherState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                otherState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
        } else {
            otherState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        return !(targetActive && otherIsDisabled)
    }

    fun getStatusCardLogoRes(langCode: String = LanguageManager.getCurrentLanguageOrDefault()): Int =
        when (LanguageManager.normalizeLang(langCode)) {
            LanguageManager.LANG_ENGLISH -> R.drawable.ic_app_logo_en
            LanguageManager.LANG_HINDI -> R.drawable.ic_app_logo_hi
            else -> R.mipmap.ic_launcher_round
        }

    fun getStatusCardLogoRes(isEnglish: Boolean): Int =
        if (isEnglish) R.drawable.ic_app_logo_en else R.mipmap.ic_launcher_round

    fun getStatusCardLogoFallbackRes(langCode: String = LanguageManager.getCurrentLanguageOrDefault()): Int =
        when (LanguageManager.normalizeLang(langCode)) {
            LanguageManager.LANG_ENGLISH -> R.drawable.ic_app_logo_en
            LanguageManager.LANG_HINDI -> R.drawable.ic_app_logo_hi
            else -> R.mipmap.ic_launcher
        }

    fun getStatusCardLogoFallbackRes(isEnglish: Boolean): Int =
        if (isEnglish) R.drawable.ic_app_logo_en else R.mipmap.ic_launcher

    fun loadNotificationLargeIcon(context: Context, langCode: String): Bitmap? {
        val normalized = LanguageManager.normalizeLang(langCode)
        if (normalized == LanguageManager.LANG_MARATHI) return null
        val logoRes = if (normalized == LanguageManager.LANG_ENGLISH) R.drawable.ic_app_logo_en else R.drawable.ic_app_logo_hi
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, logoRes, opts)
            val targetPx = 192
            var sample = 1
            while (opts.outWidth / (sample * 2) >= targetPx && opts.outHeight / (sample * 2) >= targetPx) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val raw = BitmapFactory.decodeResource(context.resources, logoRes, decodeOpts)
                ?: return null
            if (raw.width == targetPx && raw.height == targetPx) {
                raw
            } else {
                val scaled = Bitmap.createScaledBitmap(raw, targetPx, targetPx, true)
                if (scaled !== raw) raw.recycle()
                scaled
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load notification large icon (lang=$langCode)", e)
            null
        }
    }

    fun loadNotificationLargeIcon(context: Context, isEnglish: Boolean): Bitmap? =
        loadNotificationLargeIcon(context, if (isEnglish) LanguageManager.LANG_ENGLISH else LanguageManager.LANG_MARATHI)

    fun syncLauncherIcon(context: Context, langCode: String) {
        try {
            val appContext = context.applicationContext ?: context
            val pm = appContext.packageManager ?: return
            val pkg = appContext.packageName
            val target = targetAliasForLanguage(langCode)
            val others = AliasTarget.entries.filter { it != target }

            val targetComp = ComponentName(pkg, target.className)

            // आधी नवीन alias Enable करा
            pm.setComponentEnabledSetting(
                targetComp,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )

            // मग इतर aliases Disable करा
            for (other in others) {
                val otherComp = ComponentName(pkg, other.className)
                pm.setComponentEnabledSetting(
                    otherComp,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
            Log.d(TAG, "Launcher icon switched to ${target.className} (lang=$langCode)")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to switch launcher icon (lang=$langCode)", e)
        }
    }

    fun syncLauncherIcon(context: Context, isEnglish: Boolean) {
        val lang = if (isEnglish) LanguageManager.LANG_ENGLISH else LanguageManager.LANG_MARATHI
        syncLauncherIcon(context, lang)
    }
}
