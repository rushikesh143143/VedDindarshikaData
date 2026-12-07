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
import com.marathi.vedcalendar.data.datasource.DinvisheshProvider
import com.marathi.vedcalendar.domain.model.CalendarDay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class BuiltDailyNotification(
    val title: String,
    val summaryText: String,
    val expandedText: String,
    val targetDateForClick: String
)

object DailyNotificationContentBuilder {

    fun formatDisplayDate(dateStr: String): String {
        val parts = dateStr.split("-")
        return if (parts.size == 3) {
            "${parts[2]}-${parts[1]}-${parts[0]}"
        } else {
            dateStr
        }
    }

    fun build(
        slot: Int,
        todayDay: CalendarDay,
        tomorrowDay: CalendarDay?,
        todayStr: String = todayDay.date,
        tomorrowStr: String = tomorrowDay?.date ?: ""
    ): BuiltDailyNotification? {
        val formattedDate = formatDisplayDate(todayStr)

        return when (slot) {
            DailyNotificationManager.SLOT_7AM -> {
                val suvichar = todayDay.suvichar.takeIf { it.isNotBlank() }
                    ?: "आपला आजचा दिवस आनंदाचा, आरोग्याचा आणि भरभराटीचा जावो!"
                val body = if (todayDay.suvichar.isNotBlank()) "\"$suvichar\"" else suvichar
                BuiltDailyNotification(
                    title = "🌸 शुभ प्रभात! आजचा सुविचार",
                    summaryText = body,
                    expandedText = body,
                    targetDateForClick = todayStr
                )
            }

            DailyNotificationManager.SLOT_8AM -> {
                // सकाळी ०८:०० AM - आजचे सण व उत्सव (८ पैकी किमान १ तरी इव्हेंट असेल तरच)
                val events = todayDay.safeFestivals
                if (events.isEmpty()) return null

                val summary = if (events.size == 1) {
                    events.first()
                } else {
                    "${events.first()} व आणखी ${events.size - 1} उत्सव"
                }
                val expanded = events.joinToString("\n") { "• $it" }
                BuiltDailyNotification(
                    title = "🎉 आजचे सण व उत्सव • $formattedDate",
                    summaryText = summary,
                    expandedText = expanded,
                    targetDateForClick = todayStr
                )
            }

            DailyNotificationManager.SLOT_9AM -> {
                // सकाळी ०९:०० AM - आजचे पंचांग (ज्याची व्हॅल्यू ब्लँक आहे ते दिसणार नाही)
                val clickPrompt = "डिटेलमध्ये आजचे पंचांग बघायचे असेल तर या नोटिफिकेशनवर क्लिक करा."
                val panchangLines = buildList {
                    todayDay.tithi?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🕉️ तिथी: $it") }
                    todayDay.nakshatra?.trim()?.takeIf { it.isNotEmpty() }?.let { add("✨ नक्षत्र: $it") }
                    todayDay.yoga?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🧘 योग: $it") }
                    todayDay.karana?.trim()?.takeIf { it.isNotEmpty() }?.let { add("⚡ करण: $it") }
                    todayDay.rashi?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌙 चंद्ररास: $it") }
                    todayDay.sunrise?.trim()?.takeIf { it.isNotEmpty() }?.let { add("☀️ सूर्योदय: $it") }
                    todayDay.sunset?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌇 सूर्यास्त: $it") }
                    todayDay.moonrise?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌔 चंद्रोदय: $it") }
                }

                val expanded = if (panchangLines.isNotEmpty()) {
                    "$clickPrompt\n\n${panchangLines.joinToString("\n")}"
                } else {
                    clickPrompt
                }

                BuiltDailyNotification(
                    title = "📅 आजचे पंचांग $formattedDate",
                    summaryText = clickPrompt,
                    expandedText = expanded,
                    targetDateForClick = todayStr
                )
            }

            DailyNotificationManager.SLOT_4PM -> {
                if (tomorrowDay == null) return null
                val isSankashti = tomorrowDay.hasChaturthi || tomorrowDay.safeFestivals.any { it.contains("संकष्टी") || it.contains("चतुर्थी") }
                val isEkadashi = tomorrowDay.hasEkadashi || tomorrowDay.safeFestivals.any { it.contains("एकादशी") }
                if (!isSankashti && !isEkadashi) return null

                val title: String
                val body: String
                if (isSankashti) {
                    val moonTime = tomorrowDay.safeFestivals.firstOrNull { it.contains("चंद्रोदय") } ?: ""
                    title = "🌺 उद्या संकष्टी चतुर्थी आहे!"
                    body = if (moonTime.isNotBlank()) {
                        "उद्या संकष्टी चतुर्थी आहे. चंद्रोदय वेळ: $moonTime. सविस्तर माहितीसाठी टॅप करा."
                    } else {
                        "उद्या संकष्टी चतुर्थी आहे. चंद्रोदय व पंचांग वेळ पाहण्यासाठी येथे टॅप करा."
                    }
                } else {
                    val ekadashiName = tomorrowDay.safeFestivals.firstOrNull { it.contains("एकादशी") } ?: "पवित्र एकादशी"
                    title = "🚩 उद्या एकादशी आहे! ($ekadashiName)"
                    body = "उद्या $ekadashiName आहे. उपवास, तिथी व शुभ वेळेची माहिती पाहण्यासाठी टॅप करा."
                }
                BuiltDailyNotification(
                    title = title,
                    summaryText = body,
                    expandedText = body,
                    targetDateForClick = tomorrowStr.ifBlank { tomorrowDay.date }
                )
            }

            DailyNotificationManager.SLOT_6PM -> {
                // सायंकाळी ०६:०० PM - शुभ संध्याकाळ व आजचा सुविचार
                val suvichar = todayDay.suvichar.takeIf { it.isNotBlank() }
                    ?: "सकारात्मक विचारांनी संध्याकाळ प्रसन्न आणि आनंददायी बनवा!"
                val body = "\"$suvichar\""
                BuiltDailyNotification(
                    title = "🌆 शुभ संध्याकाळ!",
                    summaryText = body,
                    expandedText = "✨ आजचा सुविचार:\n$body",
                    targetDateForClick = todayStr
                )
            }

            DailyNotificationManager.SLOT_9PM -> {
                if (tomorrowDay == null) return null
                val isSankashti = tomorrowDay.hasChaturthi || tomorrowDay.safeFestivals.any { it.contains("संकष्टी") || it.contains("चतुर्थी") }
                val isEkadashi = tomorrowDay.hasEkadashi || tomorrowDay.safeFestivals.any { it.contains("एकादशी") }
                if (!isSankashti && !isEkadashi) return null

                val title: String
                val body: String
                if (isSankashti) {
                    val moonTime = tomorrowDay.safeFestivals.firstOrNull { it.contains("चंद्रोदय") }
                    title = "🌺 उद्याच्या संकष्टी चतुर्थीचे स्मरण"
                    body = if (!moonTime.isNullOrBlank()) {
                        "उद्या संकष्टी चतुर्थी असून चंद्रोदय $moonTime वाजता होईल."
                    } else {
                        "उद्या संकष्टी चतुर्थी आहे. बाप्पाच्या पूजेची व चंद्रोदयाची तयारी ठेवा."
                    }
                } else {
                    val ekadashiName = tomorrowDay.safeFestivals.firstOrNull { it.contains("एकादशी") } ?: "एकादशी"
                    title = "🚩 उद्याच्या एकादशीचे स्मरण"
                    body = "उद्या $ekadashiName आहे. सर्व भाविकांना मंगलमय शुभेच्छा!"
                }
                BuiltDailyNotification(
                    title = title,
                    summaryText = body,
                    expandedText = body,
                    targetDateForClick = tomorrowStr.ifBlank { tomorrowDay.date }
                )
            }

            DailyNotificationManager.SLOT_10PM -> {
                // रात्री १०:०० PM - शुभ रात्री व दररोज वेगळा शुभ संदेश
                val msg = DinvisheshProvider.getGoodNightMessage(todayDay.day, todayDay.month)
                BuiltDailyNotification(
                    title = "🌙 शुभ रात्री!",
                    summaryText = msg,
                    expandedText = msg,
                    targetDateForClick = todayStr
                )
            }

            else -> null
        }
    }
}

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
                manager.scheduleNextDailyNotification(justFiredSlot = slot)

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

        val built = DailyNotificationContentBuilder.build(
            slot = slot,
            todayDay = todayDay,
            tomorrowDay = tomorrowDay,
            todayStr = todayStr,
            tomorrowStr = tomorrowStr
        ) ?: run {
            Log.d("DailyNotification", "Notification skipped for slot $slot on $todayStr")
            return
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("selected_date", built.targetDateForClick)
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
            .setContentTitle(built.title)
            .setContentText(built.summaryText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(built.expandedText))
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
