package com.marathi.vedcalendar.util

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.marathi.vedcalendar.MainActivity
import com.marathi.vedcalendar.R
import java.util.Calendar

class DailyNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "ved_calendar_daily_alerts"
        const val ACTION_DAILY_ALERT = "com.marathi.vedcalendar.ACTION_DAILY_ALERT"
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
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Android 14+ (HyperOS/OneUI), जुन्या Android OS आणि सर्व उपकरणांसाठी
     * अचूक व विश्वासार्ह अलार्म शेड्युल करणे (All OS Compatible)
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

        val showIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = targetCal.timeInMillis

        try {
            when {
                // १. जर सिस्टीमकडे Exact Alarm शेड्यूल करण्याची परवानगी असेल तर AlarmClock वापरणे (Android 14, HyperOS व Doze mode मध्ये १००% अचूक वाजतो)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (alarmManager?.canScheduleExactAlarms() == true) {
                        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showIntent)
                        alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                        Log.d("DailyNotification", "Scheduled using setAlarmClock (Exact): Slot $targetSlot at ${targetCal.time}")
                    } else {
                        // Fallback: जर परमिशन नसेल तर setAndAllowWhileIdle
                        alarmManager?.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                        )
                        Log.d("DailyNotification", "Scheduled using setAndAllowWhileIdle (Idle fallback): Slot $targetSlot at ${targetCal.time}")
                    }
                }
                // २. Android 6 ते 11 (Marshmallow to Android 11) - setAlarmClock सर्वोच्च प्राधान्याने चालतो
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                    val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showIntent)
                    alarmManager?.setAlarmClock(alarmClockInfo, pendingIntent)
                    Log.d("DailyNotification", "Scheduled using setAlarmClock (M+): Slot $targetSlot at ${targetCal.time}")
                }
                // ३. जुने Android (Lollipop किंवा त्याखालील)
                else -> {
                    alarmManager?.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                    Log.d("DailyNotification", "Scheduled using legacy set: Slot $targetSlot at ${targetCal.time}")
                }
            }
        } catch (e: Exception) {
            Log.e("DailyNotification", "Error scheduling daily notification: ${e.message}", e)
            // अंतिम सेफगार्ड (Last resort safe fallback)
            try {
                alarmManager?.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } catch (ignored: Exception) {}
        }
    }
}
