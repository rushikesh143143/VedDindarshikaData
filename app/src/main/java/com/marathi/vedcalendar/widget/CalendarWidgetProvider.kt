package com.marathi.vedcalendar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.marathi.vedcalendar.MainActivity
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, CalendarWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                val views = RemoteViews(context.packageName, R.layout.widget_calendar_today)
                val now = Calendar.getInstance()
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val todayStr = sdf.format(now.time)

                val dataSource = CalendarLocalDataSource(context)
                val day = dataSource.getDayDetail(todayStr)

            if (day != null) {
                val monthName = CalendarLocalDataSource.marathiMonthNames[day.month] ?: ""
                views.setTextViewText(R.id.widget_day_number, day.dayMarathi)
                views.setTextViewText(R.id.widget_weekday, day.dayOfWeek)
                views.setTextViewText(R.id.widget_month_year, "$monthName ${day.yearMarathi}")
                views.setTextViewText(R.id.widget_tithi, day.tithi ?: "")

                val fest = if (day.safeFestivals.isNotEmpty()) {
                    day.safeFestivals.joinToString(" • ")
                } else if (day.isShubhDiwas) {
                    context.getString(R.string.widget_shubh_divas)
                } else {
                    context.getString(R.string.widget_default_greeting)
                }
                views.setTextViewText(R.id.widget_festival, fest)

                if (day.isSunday || day.isHoliday) {
                    views.setTextColor(R.id.widget_weekday, Color.parseColor("#EF4444"))
                } else {
                    views.setTextColor(R.id.widget_weekday, Color.WHITE)
                }
            }

            // विजेटवर टॅप केल्यावर ॲप उघडणे
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("selected_date", todayStr)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
