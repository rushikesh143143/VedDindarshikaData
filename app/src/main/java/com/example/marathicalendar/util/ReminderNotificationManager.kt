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
import com.example.marathicalendar.domain.model.UserNote
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "ved_calendar_reminders"
        const val ACTION_REMINDER = "com.example.marathicalendar.ACTION_REMINDER"
        const val EXTRA_ID = "extra_note_id"
        const val EXTRA_TITLE = "extra_note_title"
        const val EXTRA_DESC = "extra_note_desc"
        const val EXTRA_DATE = "extra_note_date"
    }

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelName = context.getString(R.string.reminder_channel_name)
            val channelDesc = context.getString(R.string.reminder_channel_desc)

            val channel = NotificationChannel(
                CHANNEL_ID,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelDesc
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(note: UserNote) {
        val triggerMillis = parseTriggerMillis(note.date, note.time) ?: return
        if (triggerMillis <= System.currentTimeMillis()) {
            Log.d("ReminderManager", "Skipping past reminder: ${note.title} at $triggerMillis")
            return
        }

        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_ID, note.id)
            putExtra(EXTRA_TITLE, note.title)
            putExtra(EXTRA_DESC, note.note)
            putExtra(EXTRA_DATE, note.date)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            note.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showIntent = PendingIntent.getActivity(
            context,
            note.id.hashCode(),
            Intent(context, com.example.marathicalendar.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("selected_date", note.date)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager?.canScheduleExactAlarms() == true) {
                    val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerMillis, showIntent)
                    alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                } else {
                    alarmManager?.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                }
            } else {
                val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerMillis, showIntent)
                alarmManager?.setAlarmClock(alarmClockInfo, pendingIntent)
            }
            Log.d("ReminderManager", "Successfully scheduled reminder: ${note.title} at $triggerMillis")
        } catch (e: Exception) {
            Log.e("ReminderManager", "Failed to schedule alarm", e)
        }
    }

    fun cancelReminder(noteId: String) {
        try {
            val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
                action = ACTION_REMINDER
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                noteId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager?.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d("ReminderManager", "Cancelled reminder alarm for: $noteId")
        } catch (e: Exception) {
            Log.e("ReminderManager", "Failed to cancel alarm", e)
        }
    }

    private fun parseTriggerMillis(dateStr: String, timeStr: String): Long? {
        return try {
            val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdfDate.parse(dateStr) ?: return null
            val cal = Calendar.getInstance().apply {
                time = date
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (timeStr.isNotBlank()) {
                val cleanTime = timeStr.trim().uppercase()
                val isPm = cleanTime.contains("PM")
                val isAm = cleanTime.contains("AM")
                val timeDigits = cleanTime.replace("AM", "").replace("PM", "").trim()
                val parts = timeDigits.split(":")
                if (parts.size >= 2) {
                    var hour = parts[0].trim().toIntOrNull() ?: 9
                    val minute = parts[1].trim().toIntOrNull() ?: 0
                    if (isPm && hour < 12) hour += 12
                    if (isAm && hour == 12) hour = 0
                    cal.set(Calendar.HOUR_OF_DAY, hour)
                    cal.set(Calendar.MINUTE, minute)
                } else {
                    cal.set(Calendar.HOUR_OF_DAY, 9)
                    cal.set(Calendar.MINUTE, 0)
                }
            } else {
                cal.set(Calendar.HOUR_OF_DAY, 9)
                cal.set(Calendar.MINUTE, 0)
            }

            cal.timeInMillis
        } catch (e: Exception) {
            Log.e("ReminderManager", "Date parse error for $dateStr $timeStr", e)
            null
        }
    }
}
