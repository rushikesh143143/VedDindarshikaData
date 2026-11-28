package com.marathi.vedcalendar.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.marathi.vedcalendar.MainActivity
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.UserNoteDataSource
import kotlinx.coroutines.launch

class ReminderBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("ReminderReceiver", "onReceive triggered with action: ${intent.action}")
        when (intent.action) {
            ReminderNotificationManager.ACTION_REMINDER -> {
                val title = intent.getStringExtra(ReminderNotificationManager.EXTRA_TITLE) ?: context.getString(R.string.notif_reminder_default_title)
                val desc = intent.getStringExtra(ReminderNotificationManager.EXTRA_DESC) ?: ""
                val date = intent.getStringExtra(ReminderNotificationManager.EXTRA_DATE) ?: ""
                val noteId = intent.getStringExtra(ReminderNotificationManager.EXTRA_ID) ?: ""

                android.util.Log.d("ReminderReceiver", "Showing notification for $title ($date)")
                showNotification(context, noteId, title, desc, date)
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                android.util.Log.d("ReminderReceiver", "BOOT_COMPLETED received, rescheduling alarms")
                // फोन रीस्टार्ट झाल्यावर भविष्यातील सर्व रिमाइंडर्स बॅकग्राउंड थ्रेडवर पुन्हा शेड्युल करणे
                val pendingResult = goAsync()
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try {
                        val ds = UserNoteDataSource(context)
                        val manager = ReminderNotificationManager(context)
                        val allNotes = ds.getAllNotes()
                        allNotes.forEach { note ->
                            manager.scheduleReminder(note)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun showNotification(
        context: Context,
        noteId: String,
        title: String,
        desc: String,
        date: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = context.getString(R.string.reminder_channel_name)
            val channelDesc = context.getString(R.string.reminder_channel_desc)
            val channel = NotificationChannel(
                ReminderNotificationManager.CHANNEL_ID,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelDesc
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("selected_date", date)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            noteId.hashCode(),
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val contentText = if (desc.isNotBlank()) desc else context.getString(R.string.notif_reminder_default_content, date)

        val notification = NotificationCompat.Builder(context, ReminderNotificationManager.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notif_reminder_title_prefix, title))
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        notificationManager.notify(noteId.hashCode(), notification)
    }
}
