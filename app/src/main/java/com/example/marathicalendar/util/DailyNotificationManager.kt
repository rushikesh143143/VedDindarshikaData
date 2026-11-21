package com.example.marathicalendar.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.marathicalendar.R
import java.util.Calendar

class DailyNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "ved_calendar_daily_alerts"
        const val ACTION_DAILY_ALERT = "com.example.marathicalendar.ACTION_DAILY_ALERT"
        const val EXTRA_SLOT = "extra_notification_slot"

        const val SLOT_5AM = 1 // ०५:०० AM - पंचांग व सण
        const val SLOT_6AM = 2 // ०६:०० AM - आजचा सुविचार
        const val SLOT_7AM = 3 // ०७:०० AM - आजचे सण व मुहूर्त
        const val SLOT_9AM = 4 // ०९:०० AM - दिवस व दिनविशेष

        private const val REQUEST_CODE = 8888
    }

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    init {
        createNotificationChannel()
    }

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_daily_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_daily_desc)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * पुढील योग्य स्लॉट शोधून बॅटरी सेव्हिंग पद्धतीने अलार्म शेड्युल करणे (Zero Battery Drain)
     */
    fun scheduleNextDailyNotification() {
        val now = Calendar.getInstance()
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(Calendar.MINUTE)
        val currentTimeInMinutes = currentHour * 60 + currentMinute

        val targetCal = Calendar.getInstance().apply {
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val targetSlot: Int
        when {
            currentTimeInMinutes < 5 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 5)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_5AM
            }
            currentTimeInMinutes < 6 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 6)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_6AM
            }
            currentTimeInMinutes < 7 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 7)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_7AM
            }
            currentTimeInMinutes < 9 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 9)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_9AM
            }
            else -> {
                // आजचे सर्व स्लॉट संपले असल्यास उद्या सकाळी ५ वाजता
                targetCal.add(Calendar.DAY_OF_YEAR, 1)
                targetCal.set(Calendar.HOUR_OF_DAY, 5)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_5AM
            }
        }

        val intent = Intent(context, DailyNotificationReceiver::class.java).apply {
            action = ACTION_DAILY_ALERT
            putExtra(EXTRA_SLOT, targetSlot)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager?.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetCal.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager?.set(
                    AlarmManager.RTC_WAKEUP,
                    targetCal.timeInMillis,
                    pendingIntent
                )
            }
            Log.d("DailyNotification", "Scheduled next slot $targetSlot at ${targetCal.time}")
        } catch (e: Exception) {
            Log.e("DailyNotification", "Error scheduling daily notification", e)
        }
    }
}
