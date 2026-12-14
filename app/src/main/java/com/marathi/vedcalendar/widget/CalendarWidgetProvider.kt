package com.marathi.vedcalendar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import com.marathi.vedcalendar.MainActivity
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.util.AppLaunchContract
import com.marathi.vedcalendar.util.UpcomingEventHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action != ACTION_PREV_DAY && action != ACTION_NEXT_DAY && action != ACTION_RESET_TODAY) {
            return
        }

        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val deltaDays = when (action) {
                    ACTION_PREV_DAY -> -1
                    ACTION_NEXT_DAY -> 1
                    else -> 0
                }
                if (action == ACTION_RESET_TODAY) {
                    clearSavedWidgetDate(context, appWidgetId)
                } else {
                    shiftWidgetDate(context, appWidgetId, deltaDays)
                }
                val manager = AppWidgetManager.getInstance(context)
                updateAppWidgetSync(context, manager, appWidgetId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                for (appWidgetId in appWidgetIds) {
                    updateAppWidgetSync(context, appWidgetManager, appWidgetId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        for (id in appWidgetIds) {
            prefs.remove(KEY_DATE_PREFIX + id)
            prefs.remove(KEY_TIME_PREFIX + id)
        }
        prefs.apply()
    }

    companion object {
        private const val ACTION_PREV_DAY = "com.marathi.vedcalendar.widget.ACTION_PREV_DAY"
        private const val ACTION_NEXT_DAY = "com.marathi.vedcalendar.widget.ACTION_NEXT_DAY"
        private const val ACTION_RESET_TODAY = "com.marathi.vedcalendar.widget.ACTION_RESET_TODAY"

        private const val PREFS_NAME = "ved_widget_prefs"
        private const val KEY_DATE_PREFIX = "widget_date_"
        private const val KEY_TIME_PREFIX = "widget_time_"
        private const val BROWSE_EXPIRY_MS = 12L * 60L * 60L * 1000L

        fun updateAllWidgets(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val thisWidget = ComponentName(context, CalendarWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
                for (appWidgetId in appWidgetIds) {
                    updateAppWidgetSync(context, appWidgetManager, appWidgetId)
                }
            }
        }

        private fun getActiveDateStr(context: Context, appWidgetId: Int, todayStr: String): String {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedDate = prefs.getString(KEY_DATE_PREFIX + appWidgetId, null)
            val savedAt = prefs.getLong(KEY_TIME_PREFIX + appWidgetId, 0L)
            if (savedDate.isNullOrBlank() || System.currentTimeMillis() - savedAt > BROWSE_EXPIRY_MS) {
                return todayStr
            }
            return savedDate
        }

        private fun shiftWidgetDate(context: Context, appWidgetId: Int, deltaDays: Int) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val todayStr = sdf.format(Calendar.getInstance().time)
            val currentStr = getActiveDateStr(context, appWidgetId, todayStr)
            val cal = Calendar.getInstance()
            try {
                cal.time = sdf.parse(currentStr) ?: cal.time
            } catch (_: Exception) {
            }
            cal.add(Calendar.DAY_OF_YEAR, deltaDays)
            val shiftedDate = sdf.format(cal.time)

            // डेटा उपलब्ध असल्यासच तारीख बदलणे
            val dataSource = CalendarLocalDataSource(context)
            if (dataSource.getDayDetail(shiftedDate) == null) {
                return
            }

            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_DATE_PREFIX + appWidgetId, shiftedDate)
                .putLong(KEY_TIME_PREFIX + appWidgetId, System.currentTimeMillis())
                .apply()
        }

        private fun clearSavedWidgetDate(context: Context, appWidgetId: Int) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_DATE_PREFIX + appWidgetId)
                .remove(KEY_TIME_PREFIX + appWidgetId)
                .apply()
        }

        private fun updateAppWidgetSync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val lCtx = com.marathi.vedcalendar.util.LanguageManager.wrapContext(context)
            val views = RemoteViews(lCtx.packageName, R.layout.widget_calendar_today)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val todayStr = sdf.format(Calendar.getInstance().time)
            val displayDateStr = getActiveDateStr(lCtx, appWidgetId, todayStr)
            val isViewingToday = displayDateStr == todayStr

            val dataSource = CalendarLocalDataSource(lCtx)
            val day = dataSource.getDayDetail(displayDateStr) ?: dataSource.getDayDetail(todayStr)
            val resolvedDateStr = day?.date ?: todayStr

            if (day != null) {
                val monthName = CalendarLocalDataSource.getMonthName(day.month)
                views.setTextViewText(R.id.widget_day_number, day.dayMarathi)
                views.setTextViewText(R.id.widget_weekday, day.dayOfWeek)
                views.setTextViewText(R.id.widget_month_year, "$monthName ${day.yearMarathi}")
                views.setTextViewText(
                    R.id.widget_tithi,
                    day.tithi?.takeIf { it.isNotBlank() } ?: "$monthName ${day.dayMarathi}"
                )

                val nakshatraText = day.displayNakshatra.ifBlank { "—" }
                val rashiShort = day.displayRashi.substringBefore("(").trim().ifBlank { "—" }
                views.setTextViewText(
                    R.id.widget_nakshatra,
                    "🌟 ${lCtx.getString(R.string.detail_nakshatra)}: $nakshatraText"
                )
                views.setTextViewText(
                    R.id.widget_rashi,
                    "${day.rashiSymbol} ${lCtx.getString(R.string.detail_rashi)}: $rashiShort"
                )
                views.setTextViewText(R.id.widget_sun_times, "🌅 ${day.safeSunrise} • 🌇 ${day.safeSunset}")
                views.setTextViewText(
                    R.id.widget_rahukaal,
                    "⏳ ${lCtx.getString(R.string.widget_rahukaal_prefix)}: ${day.rahukaal}"
                )

                val fest = if (day.safeFestivals.isNotEmpty()) {
                    "🎉 ${day.safeFestivals.joinToString(" • ")}"
                } else if (day.isShubhDiwas) {
                    lCtx.getString(R.string.widget_shubh_divas)
                } else {
                    lCtx.getString(R.string.widget_default_greeting)
                }
                views.setTextViewText(R.id.widget_festival, fest)

                if (day.isSunday || day.isHoliday) {
                    views.setTextColor(R.id.widget_weekday, Color.parseColor("#FCA5A5"))
                } else {
                    views.setTextColor(R.id.widget_weekday, Color.WHITE)
                }
            }

            views.setTextViewText(
                R.id.widget_btn_today,
                if (isViewingToday) lCtx.getString(R.string.widget_today_btn) else "↩ ${lCtx.getString(R.string.widget_today_btn)}"
            )

            // पुढचा सण / उपवास काउंटडाऊन बॅज
            val nextSpecial = UpcomingEventHelper
                .findUpcomingSpecialDays(
                    context = lCtx,
                    fromDateStr = resolvedDateStr,
                    maxCount = 1,
                    includeStartDate = false
                )
                .firstOrNull()

            if (nextSpecial != null) {
                views.setViewVisibility(R.id.widget_upcoming_badge, View.VISIBLE)
                views.setTextViewText(R.id.widget_upcoming_badge, nextSpecial.shortBadgeLabel)
            } else {
                views.setViewVisibility(R.id.widget_upcoming_badge, View.GONE)
            }

            // मुख्य विजेटवर टॅप केल्यास त्या तारखेचा तपशील उघडणे
            val openDayIntent = Intent(context, MainActivity::class.java).apply {
                action = AppLaunchContract.ACTION_OPEN_DATE
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AppLaunchContract.EXTRA_SELECTED_DATE, resolvedDateStr)
            }
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(
                    context,
                    1000 + appWidgetId,
                    openDayIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // मागील दिवस (◀)
            views.setOnClickPendingIntent(
                R.id.widget_btn_prev,
                createWidgetActionPendingIntent(context, ACTION_PREV_DAY, appWidgetId, 2000 + appWidgetId)
            )

            // आज (Today Reset)
            views.setOnClickPendingIntent(
                R.id.widget_btn_today,
                createWidgetActionPendingIntent(context, ACTION_RESET_TODAY, appWidgetId, 4000 + appWidgetId)
            )

            // पुढील दिवस (▶)
            views.setOnClickPendingIntent(
                R.id.widget_btn_next,
                createWidgetActionPendingIntent(context, ACTION_NEXT_DAY, appWidgetId, 3000 + appWidgetId)
            )

            // सर्च बटण (🔍)
            val searchIntent = Intent(context, MainActivity::class.java).apply {
                action = AppLaunchContract.ACTION_OPEN_SEARCH
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            views.setOnClickPendingIntent(
                R.id.widget_btn_search,
                PendingIntent.getActivity(
                    context,
                    5000 + appWidgetId,
                    searchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // नोंदी व रिमाइंडर बटण (+)
            val notesIntent = Intent(context, MainActivity::class.java).apply {
                action = AppLaunchContract.ACTION_OPEN_NOTES
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            views.setOnClickPendingIntent(
                R.id.widget_btn_notes,
                PendingIntent.getActivity(
                    context,
                    6000 + appWidgetId,
                    notesIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun createWidgetActionPendingIntent(
            context: Context,
            action: String,
            appWidgetId: Int,
            requestCode: Int
        ): PendingIntent {
            val intent = Intent(context, CalendarWidgetProvider::class.java).apply {
                this.action = action
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
