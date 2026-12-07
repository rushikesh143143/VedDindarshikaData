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

        const val SLOT_7AM = 1   // ०७:०० AM - शुभ सकाळ व आजचा सुविचार
        const val SLOT_8AM = 5   // ०८:०० AM - आजचे सण व उत्सव (केवळ इव्हेंट्स असल्यासच)
        const val SLOT_9AM = 2   // ०९:०० AM - आजचे सविस्तर पंचांग
        const val SLOT_4PM = 3   // ०४:०० PM - उद्याच्या सणाचा पहिला अलार्म (संकष्टी / एकादशी)
        const val SLOT_6PM = 6   // ०६:०० PM - शुभ संध्याकाळ व आजचा सुविचार
        const val SLOT_9PM = 4   // ०९:०० PM - उद्याच्या सणाचा दुसरा अलार्म (चंद्रोदय वेळ / स्मरण)
        const val SLOT_10PM = 7  // १०:०० PM - शुभ रात्री व दररोज वेगळा शुभ संदेश

        private const val REQUEST_CODE_BASE = 8800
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
     * Android 14+ (HyperOS/OneUI), सर्व Android OS साठी अचूक अलार्म शेड्युल करणे
     * स्लॉट्स: ०७:०० AM, ०८:०० AM, ०९:०० AM, ०४:०० PM (१६:००), ०६:०० PM (१८:००), ०९:०० PM (२१:००), १०:०० PM (२२:००)
     */
    fun scheduleNextDailyNotification(justFiredSlot: Int? = null) {
        val now = Calendar.getInstance()
        if (justFiredSlot != null) {
            // अलार्म काही सेकंद आधी वाजला तरी तोच स्लॉट पुन्हा शेड्युल होऊ नये म्हणून २ मिनिटांचा बफर
            now.add(Calendar.MINUTE, 2)
        }
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(Calendar.MINUTE)
        val currentTimeInMinutes = currentHour * 60 + currentMinute

        val targetCal = (now.clone() as Calendar).apply {
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val targetSlot: Int
        when {
            currentTimeInMinutes < 7 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 7)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_7AM
            }
            currentTimeInMinutes < 8 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 8)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_8AM
            }
            currentTimeInMinutes < 9 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 9)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_9AM
            }
            currentTimeInMinutes < 16 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 16)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_4PM
            }
            currentTimeInMinutes < 18 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 18)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_6PM
            }
            currentTimeInMinutes < 21 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 21)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_9PM
            }
            currentTimeInMinutes < 22 * 60 -> {
                targetCal.set(Calendar.HOUR_OF_DAY, 22)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_10PM
            }
            else -> {
                // आजचे सर्व स्लॉट्स संपले असल्यास उद्या सकाळी ७:०० वाजता
                targetCal.add(Calendar.DAY_OF_YEAR, 1)
                targetCal.set(Calendar.HOUR_OF_DAY, 7)
                targetCal.set(Calendar.MINUTE, 0)
                targetSlot = SLOT_7AM
            }
        }

        val intent = Intent(context, DailyNotificationReceiver::class.java).apply {
            action = ACTION_DAILY_ALERT
            putExtra(EXTRA_SLOT, targetSlot)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_BASE + targetSlot,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_BASE + targetSlot,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = targetCal.timeInMillis

        try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (alarmManager?.canScheduleExactAlarms() == true) {
                        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showIntent)
                        alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                        Log.d("DailyNotification", "Scheduled Exact: Slot $targetSlot at ${targetCal.time}")
                    } else {
                        alarmManager?.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                        )
                        Log.d("DailyNotification", "Scheduled Idle fallback: Slot $targetSlot at ${targetCal.time}")
                    }
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                    val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showIntent)
                    alarmManager?.setAlarmClock(alarmClockInfo, pendingIntent)
                    Log.d("DailyNotification", "Scheduled M+: Slot $targetSlot at ${targetCal.time}")
                }
                else -> {
                    alarmManager?.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                    Log.d("DailyNotification", "Scheduled legacy: Slot $targetSlot at ${targetCal.time}")
                }
            }
        } catch (e: Exception) {
            Log.e("DailyNotification", "Error scheduling daily notification: ${e.message}", e)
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
