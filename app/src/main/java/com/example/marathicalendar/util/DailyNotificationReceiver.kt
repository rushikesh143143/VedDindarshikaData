package com.example.marathicalendar.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.marathicalendar.MainActivity
import com.example.marathicalendar.R
import com.example.marathicalendar.data.datasource.CalendarLocalDataSource
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DailyNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("DailyNotification", "onReceive triggered with action: $action")

        val manager = DailyNotificationManager(context)

        if (action == DailyNotificationManager.ACTION_DAILY_ALERT) {
            val slot = intent.getIntExtra(DailyNotificationManager.EXTRA_SLOT, DailyNotificationManager.SLOT_5AM)
            showDailyNotification(context, slot)
        }

        // पुढील स्लॉट लगेच शेड्युल करणे (Zero Battery Drain)
        manager.scheduleNextDailyNotification()
    }

    private fun showDailyNotification(context: Context, slot: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val now = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayStr = sdf.format(now.time)

        val dataSource = CalendarLocalDataSource(context)
        val day = dataSource.getDayDetail(todayStr) ?: return
        val monthName = CalendarLocalDataSource.marathiMonthNames[day.month] ?: ""

        val title: String
        val content: String

        when (slot) {
            DailyNotificationManager.SLOT_5AM -> {
                // ५:०० AM - सकाळचे पंचांग व सण
                title = context.getString(R.string.notif_morning_greeting)
                content = if (day.safeFestivals.isNotEmpty()) {
                    "आज ${day.dayMarathi} $monthName • ${day.tithi ?: ""} (${day.dayOfWeek}). सण: ${day.safeFestivals.joinToString(", ")}"
                } else {
                    "आज ${day.dayMarathi} $monthName • ${day.tithi ?: ""} (${day.dayOfWeek}). सूर्योदय: ${day.safeSunrise}"
                }
            }
            DailyNotificationManager.SLOT_6AM -> {
                // ६:०० AM - फक्त आजचा सुविचार
                title = context.getString(R.string.notif_suvichar_title)
                content = "\"${day.suvichar}\""
            }
            DailyNotificationManager.SLOT_7AM -> {
                // ७:०० AM - आजचे सण व शुभ मुहूर्त
                title = context.getString(R.string.notif_fest_muhurat_title)
                content = if (day.safeFestivals.isNotEmpty()) {
                    "सण: ${day.safeFestivals.joinToString(", ")} | शुभ वेळ (अमृत): ${day.amritKaal}"
                } else {
                    "आजची शुभ वेळ (अमृत): ${day.amritKaal} | राहुकाळ: ${day.rahukaal}"
                }
            }
            DailyNotificationManager.SLOT_9AM -> {
                // ९:०० AM - आजचा दिवस व दिनविशेष
                title = context.getString(R.string.notif_dinvishesh_title)
                content = day.dinvishesh
            }
            else -> {
                title = context.getString(R.string.notif_default_title)
                content = "आजची तिथी: ${day.tithi ?: ""} (${day.dayOfWeek})"
            }
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("selected_date", todayStr)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            slot * 100,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannelExists(context, notificationManager)

        val notification = NotificationCompat.Builder(context, DailyNotificationManager.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(slot * 1000, notification)
    }

    private fun ensureChannelExists(context: Context, nm: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                DailyNotificationManager.CHANNEL_ID,
                context.getString(R.string.notif_channel_daily_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_daily_desc)
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }
    }
}
