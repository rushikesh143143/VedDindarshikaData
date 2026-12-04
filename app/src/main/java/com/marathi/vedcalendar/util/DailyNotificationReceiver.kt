package com.marathi.vedcalendar.util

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
import com.marathi.vedcalendar.MainActivity
import com.marathi.vedcalendar.R
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DailyNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != DailyNotificationManager.ACTION_DAILY_ALERT) {
            return
        }
        Log.d("DailyNotification", "onReceive triggered for daily alert")

        val pendingResult = goAsync()
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val manager = DailyNotificationManager(context)
                val slot = intent.getIntExtra(DailyNotificationManager.EXTRA_SLOT, DailyNotificationManager.SLOT_7AM)
                showDailyNotification(context, slot)

                // पुढील स्लॉट तात्काळ शेड्युल करणे
                manager.scheduleNextDailyNotification()

                // नवीन दिवसाप्रमाणे विजेट्स व डायनॅमिक शॉर्टकट्स रिफ्रेश करणे
                com.marathi.vedcalendar.widget.CalendarWidgetProvider.updateAllWidgets(context)
                com.marathi.vedcalendar.widget.UpcomingFestivalsWidgetProvider.updateAllWidgets(context)
                DynamicShortcutHelper.updateDynamicShortcuts(context)
            } finally {
                pendingResult.finish()
            }
        }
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

        val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowStr = sdf.format(tomorrowCal.time)

        val dataSource = CalendarLocalDataSource(context)
        val todayDay = dataSource.getDayDetail(todayStr) ?: return
        val tomorrowDay = dataSource.getDayDetail(tomorrowStr)

        val title: String
        val content: String
        var targetDateForClick: String = todayStr

        when (slot) {
            DailyNotificationManager.SLOT_7AM -> {
                // सकाळी ०७:०० AM - शुभ प्रभात व आजचा सुविचार
                title = "🌸 शुभ प्रभात! आजचा सुविचार"
                content = if (!todayDay.suvichar.isNullOrBlank()) {
                    "\"${todayDay.suvichar}\""
                } else {
                    "आपला आजचा दिवस आनंदाचा, आरोग्याचा आणि भरभराटीचा जावो!"
                }
            }

            DailyNotificationManager.SLOT_9AM -> {
                // सकाळी ०९:०० AM - आजचे पंचांग (तिथी, नक्षत्र, योग, करण, चंद्रराशी)
                val tithi = todayDay.tithi.takeIf { !it.isNullOrBlank() } ?: "—"
                val nakshatra = todayDay.nakshatra.takeIf { !it.isNullOrBlank() } ?: "—"
                val yoga = todayDay.yoga.takeIf { !it.isNullOrBlank() } ?: "—"
                val karana = todayDay.karana.takeIf { !it.isNullOrBlank() } ?: "—"
                val rashi = todayDay.rashi.takeIf { !it.isNullOrBlank() } ?: "—"

                title = "📅 आजचे पंचांग • ${todayDay.dayMarathi} ${CalendarLocalDataSource.marathiMonthNames[todayDay.month] ?: ""}"
                content = "🕉️ तिथी: $tithi\n✨ नक्षत्र: $nakshatra | 🧘 योग: $yoga\n⚡ करण: $karana | 🌙 चंद्रराशी: $rashi"
            }

            DailyNotificationManager.SLOT_4PM -> {
                // दुपारी ०४:०० PM - उद्याच्या सणाचा पहिला अलार्म (केवळ संकष्टी किंवा एकादशी असेल तरच)
                if (tomorrowDay == null) return
                val isSankashti = tomorrowDay.hasChaturthi || tomorrowDay.safeFestivals.any { it.contains("संकष्टी") || it.contains("चतुर्थी") }
                val isEkadashi = tomorrowDay.hasEkadashi || tomorrowDay.safeFestivals.any { it.contains("एकादशी") }

                if (!isSankashti && !isEkadashi) {
                    Log.d("DailyNotification", "Tomorrow has neither Sankashti nor Ekadashi, skipping 4PM notif")
                    return
                }

                targetDateForClick = tomorrowStr
                if (isSankashti) {
                    val moonTime = tomorrowDay.safeFestivals.firstOrNull { it.contains("चंद्रोदय") } ?: ""
                    title = "🌺 उद्या संकष्टी चतुर्थी आहे!"
                    content = if (moonTime.isNotBlank()) {
                        "उद्या संकष्टी चतुर्थी आहे. चंद्रोदय वेळ: $moonTime. सविस्तर माहितीसाठी टॅप करा."
                    } else {
                        "उद्या संकष्टी चतुर्थी आहे. चंद्रोदय व पंचांग वेळ पाहण्यासाठी येथे टॅप करा."
                    }
                } else {
                    val ekadashiName = tomorrowDay.safeFestivals.firstOrNull { it.contains("एकादशी") } ?: "पवित्र एकादशी"
                    title = "🚩 उद्या एकादशी आहे! ($ekadashiName)"
                    content = "उद्या $ekadashiName आहे. उपवास, तिथी व शुभ वेळेची माहिती पाहण्यासाठी टॅप करा."
                }
            }

            DailyNotificationManager.SLOT_9PM -> {
                // रात्री ०९:०० PM - उद्याच्या सणाचा दुसरा स्मरण अलार्म
                if (tomorrowDay == null) return
                val isSankashti = tomorrowDay.hasChaturthi || tomorrowDay.safeFestivals.any { it.contains("संकष्टी") || it.contains("चतुर्थी") }
                val isEkadashi = tomorrowDay.hasEkadashi || tomorrowDay.safeFestivals.any { it.contains("एकादशी") }

                if (!isSankashti && !isEkadashi) {
                    Log.d("DailyNotification", "Tomorrow has neither Sankashti nor Ekadashi, skipping 9PM notif")
                    return
                }

                targetDateForClick = tomorrowStr
                if (isSankashti) {
                    val moonTime = tomorrowDay.safeFestivals.firstOrNull { it.contains("चंद्रोदय") }
                    title = "🌺 उद्याच्या संकष्टी चतुर्थीचे स्मरण"
                    content = if (!moonTime.isNullOrBlank()) {
                        "उद्या संकष्टी चतुर्थी असून चंद्रोदय $moonTime वाजता होईल."
                    } else {
                        "उद्या संकष्टी चतुर्थी आहे. बाप्पाच्या पूजेची व चंद्रोदयाची तयारी ठेवा."
                    }
                } else {
                    val ekadashiName = tomorrowDay.safeFestivals.firstOrNull { it.contains("एकादशी") } ?: "एकादशी"
                    title = "🚩 उद्याच्या एकादशीचे स्मरण"
                    content = "उद्या $ekadashiName आहे. सर्व भाविकांना मंगलमय शुभेच्छा!"
                }
            }

            else -> return
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("selected_date", targetDateForClick)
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
