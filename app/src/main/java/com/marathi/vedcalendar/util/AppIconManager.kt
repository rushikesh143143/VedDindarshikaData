package com.marathi.vedcalendar.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.marathi.vedcalendar.R

/**
 * युझरने निवडलेल्या भाषेनुसार (English vs मराठी) अ‍ॅपचा लाँचर आयकॉन,
 * स्टेटस कार्ड आयकॉन आणि नोटिफिकेशन Large Icon सुरक्षितपणे स्विच करणारे मॅनेजर.
 */
object AppIconManager {
    private const val TAG = "AppIconManager"
    const val ALIAS_MARATHI = "com.marathi.vedcalendar.MainActivityMr"
    const val ALIAS_ENGLISH = "com.marathi.vedcalendar.MainActivityEn"

    enum class AliasTarget(val className: String) {
        MARATHI(ALIAS_MARATHI),
        ENGLISH(ALIAS_ENGLISH)
    }

    internal fun targetAliasForLanguage(isEnglish: Boolean): AliasTarget =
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

    fun getStatusCardLogoRes(isEnglish: Boolean): Int =
        if (isEnglish) R.drawable.ic_app_logo_en else R.mipmap.ic_launcher_round

    fun getStatusCardLogoFallbackRes(isEnglish: Boolean): Int =
        if (isEnglish) R.drawable.ic_app_logo_en else R.mipmap.ic_launcher

    fun loadNotificationLargeIcon(context: Context, isEnglish: Boolean): Bitmap? {
        if (!isEnglish) return null
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_app_logo_en, opts)
            val targetPx = 192
            var sample = 1
            while (opts.outWidth / (sample * 2) >= targetPx && opts.outHeight / (sample * 2) >= targetPx) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.ic_app_logo_en, decodeOpts)
                ?: return null
            if (raw.width == targetPx && raw.height == targetPx) {
                raw
            } else {
                val scaled = Bitmap.createScaledBitmap(raw, targetPx, targetPx, true)
                if (scaled !== raw) raw.recycle()
                scaled
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load English notification large icon", e)
            null
        }
    }

    fun syncLauncherIcon(context: Context, isEnglish: Boolean) {
        try {
            val appContext = context.applicationContext ?: context
            val pm = appContext.packageManager ?: return
            val pkg = appContext.packageName
            val target = targetAliasForLanguage(isEnglish)
            val other = if (target == AliasTarget.ENGLISH) AliasTarget.MARATHI else AliasTarget.ENGLISH

            val targetComp = ComponentName(pkg, target.className)
            val otherComp = ComponentName(pkg, other.className)

            val targetState = pm.getComponentEnabledSetting(targetComp)
            val otherState = pm.getComponentEnabledSetting(otherComp)
            val targetIsDefaultEnabled = (target == AliasTarget.MARATHI)

            if (!shouldSwitchAlias(targetState, otherState, targetIsDefaultEnabled)) {
                return
            }

            // आधी नवीन alias Enable करून मगच जुना alias Disable करा जेणेकरून लाँचर आयकॉन गहाळ होणार नाही
            pm.setComponentEnabledSetting(
                targetComp,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            pm.setComponentEnabledSetting(
                otherComp,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            Log.d(TAG, "Launcher icon switched to ${target.className} (isEnglish=$isEnglish)")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to switch launcher icon (isEnglish=$isEnglish)", e)
        }
    }
}
