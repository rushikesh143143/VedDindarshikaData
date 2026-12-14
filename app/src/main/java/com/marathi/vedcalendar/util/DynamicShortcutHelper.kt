package com.marathi.vedcalendar.util

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.marathi.vedcalendar.MainActivity
import com.marathi.vedcalendar.R

/**
 * ॲप आयकॉनवर Long-Press केल्यावर दिसणारे Dynamic App Shortcut अपडेट करणारे हेल्पर:
 * ३ Static Shortcuts (आजचे पंचांग, सण व AI शोध, नोंदी व अलर्ट) + १ Dynamic Shortcut
 * (पुढील सण / एकादशी / संकष्टी अलर्ट, किंवा आगामी सण नसल्यास राशी व आरती)
 * जेणेकरून सर्व लाँचर्समधील ४ स्लॉट्समध्ये सर्व पर्याय अचूक दिसतील.
 */
object DynamicShortcutHelper {

    private const val ID_UPCOMING_EVENT = "dynamic_upcoming_event"
    private const val ID_RASHI_AARTI = "dynamic_rashi_aarti"

    fun updateDynamicShortcuts(context: Context) {
        try {
            val lCtx = LanguageManager.wrapContext(context)
            val upcoming = UpcomingEventHelper
                .findUpcomingSpecialDays(context = lCtx, maxCount = 1, includeStartDate = true)
                .firstOrNull { it.daysUntil <= 21 }

            val dynamicShortcut = if (upcoming != null) {
                val baseName = upcoming.title
                    .split("•", "(", "/")
                    .firstOrNull()
                    ?.trim()
                    .orEmpty()
                    .take(18)
                    .ifBlank { lCtx.getString(R.string.shortcut_upcoming_default) }

                val shortLabel = when {
                    upcoming.isToday -> "$baseName (${lCtx.getString(R.string.search_chip_today)})"
                    upcoming.isTomorrow -> "$baseName (${lCtx.getString(R.string.search_chip_tomorrow)})"
                    else -> "$baseName (${upcoming.countdownLabel})"
                }.take(26)

                val longLabel = "${upcoming.title} • ${upcoming.shortDateLabel}"

                val intent = Intent(lCtx, MainActivity::class.java).apply {
                    action = AppLaunchContract.ACTION_OPEN_DATE
                    putExtra(AppLaunchContract.EXTRA_SELECTED_DATE, upcoming.date)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }

                ShortcutInfoCompat.Builder(lCtx, ID_UPCOMING_EVENT)
                    .setShortLabel(shortLabel)
                    .setLongLabel(longLabel)
                    .setIcon(IconCompat.createWithResource(lCtx, R.drawable.ic_shortcut_festival))
                    .setIntent(intent)
                    .setRank(0)
                    .build()
            } else {
                val rashiIntent = Intent(lCtx, MainActivity::class.java).apply {
                    action = AppLaunchContract.ACTION_OPEN_BACKPAGE
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }

                ShortcutInfoCompat.Builder(lCtx, ID_RASHI_AARTI)
                    .setShortLabel(lCtx.getString(R.string.shortcut_rashi_short))
                    .setLongLabel(lCtx.getString(R.string.shortcut_rashi_long))
                    .setIcon(IconCompat.createWithResource(lCtx, R.drawable.ic_shortcut_rashi))
                    .setIntent(rashiIntent)
                    .setRank(0)
                    .build()
            }

            ShortcutManagerCompat.setDynamicShortcuts(lCtx, listOf(dynamicShortcut))
        } catch (_: Exception) {
            // लाँचर शॉर्टकट्स सपोर्ट करत नसल्यास सुरक्षितपणे दुर्लक्ष करा
        }
    }
}
