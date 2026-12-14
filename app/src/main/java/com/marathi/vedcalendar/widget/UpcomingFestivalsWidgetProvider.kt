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
import com.marathi.vedcalendar.util.AppLaunchContract
import com.marathi.vedcalendar.util.UpcomingEventHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * डार्क रॉयल ब्लू "आगामी सण व उपवास" होम स्क्रीन विजेट (पुढील ३ महत्त्वाचे सण/एकादशी/संकष्टी).
 */
class UpcomingFestivalsWidgetProvider : AppWidgetProvider() {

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

    companion object {
        fun updateAllWidgets(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val thisWidget = ComponentName(context, UpcomingFestivalsWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
                for (appWidgetId in appWidgetIds) {
                    updateAppWidgetSync(context, appWidgetManager, appWidgetId)
                }
            }
        }

        private fun updateAppWidgetSync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val lCtx = com.marathi.vedcalendar.util.LanguageManager.wrapContext(context)
            val views = RemoteViews(lCtx.packageName, R.layout.widget_upcoming_festivals)
            val events = UpcomingEventHelper.findUpcomingSpecialDays(
                context = lCtx,
                maxCount = 3,
                includeStartDate = true
            )

            val rowIds = listOf(
                Triple(R.id.upcoming_row_1, R.id.upcoming_date_1, Pair(R.id.upcoming_title_1, R.id.upcoming_badge_1)),
                Triple(R.id.upcoming_row_2, R.id.upcoming_date_2, Pair(R.id.upcoming_title_2, R.id.upcoming_badge_2)),
                Triple(R.id.upcoming_row_3, R.id.upcoming_date_3, Pair(R.id.upcoming_title_3, R.id.upcoming_badge_3))
            )

            rowIds.forEachIndexed { index, (rowId, dateId, titleAndBadge) ->
                val (titleId, badgeId) = titleAndBadge
                val event = events.getOrNull(index)
                if (event != null) {
                    views.setViewVisibility(rowId, View.VISIBLE)
                    views.setTextViewText(dateId, event.shortDateLabel)
                    views.setTextViewText(titleId, event.title)
                    views.setTextViewText(badgeId, event.countdownLabel)

                    val badgeColor = when {
                        event.isToday || event.isTomorrow -> Color.parseColor("#FFD54F")
                        else -> Color.parseColor("#E2E8F0")
                    }
                    views.setTextColor(badgeId, badgeColor)

                    val rowIntent = Intent(context, MainActivity::class.java).apply {
                        action = AppLaunchContract.ACTION_OPEN_DATE
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(AppLaunchContract.EXTRA_SELECTED_DATE, event.date)
                    }
                    views.setOnClickPendingIntent(
                        rowId,
                        PendingIntent.getActivity(
                            context,
                            7000 + appWidgetId * 10 + index,
                            rowIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                    )
                } else {
                    views.setViewVisibility(rowId, View.GONE)
                }
            }

            // शोध बटण
            val searchIntent = Intent(context, MainActivity::class.java).apply {
                action = AppLaunchContract.ACTION_OPEN_SEARCH
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            views.setOnClickPendingIntent(
                R.id.upcoming_btn_search,
                PendingIntent.getActivity(
                    context,
                    8000 + appWidgetId,
                    searchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // हेडर/रूट टॅप केल्यास कॅलेंडर उघडणे
            val mainIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            views.setOnClickPendingIntent(
                R.id.upcoming_widget_root,
                PendingIntent.getActivity(
                    context,
                    9000 + appWidgetId,
                    mainIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
