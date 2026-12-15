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
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import java.util.Calendar
import java.util.Locale

data class BuiltDailyNotification(
    val title: String,
    val summaryText: String,
    val expandedText: String,
    val targetDateForClick: String
)

object DailyNotificationContentBuilder {

    private fun getMonthName(month: Int, isEnglish: Boolean): String {
        return com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource.let {
            if (isEnglish) it.englishMonthNames[month] ?: "" else it.marathiMonthNames[month] ?: ""
        }
    }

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
        tomorrowStr: String = tomorrowDay?.date ?: "",
        isEnglish: Boolean = LanguageManager.isEnglish()
    ): BuiltDailyNotification? {
        return when (slot) {
            DailyNotificationManager.SLOT_7AM -> {
                val suvichar = todayDay.suvichar.takeIf { it.isNotBlank() }
                    ?: if (isEnglish) {
                        "Positive thoughts and honest effort are the true keys to success!"
                    } else {
                        "सकारात्मक विचार आणि प्रामाणिक प्रयत्न हेच यशाची गुरुकिल्ली आहेत!"
                    }
                val warText = todayDay.dayOfWeek.ifBlank { if (isEnglish) "Auspicious Day" else "शुभ दिवस" }
                val monthName = getMonthName(todayDay.month, isEnglish)
                val dateText = "${todayDay.day.toMarathiDigits()} $monthName ${todayDay.year.toMarathiDigits()}"

                val line1 = if (isEnglish) {
                    "📅 Today: $warText | Date: $dateText"
                } else {
                    "📅 आजचा वार: $warText | दिनांक: $dateText"
                }
                val line2 = "✨ \"$suvichar\""
                val fullText = "$line1\n$line2"

                BuiltDailyNotification(
                    title = if (isEnglish) {
                        "🌸 Good Morning! Have a Wonderful Day"
                    } else {
                        "🌸 शुभ प्रभात! आजचा दिवस मंगलमय जावो 🚩"
                    },
                    summaryText = line1,
                    expandedText = fullText,
                    targetDateForClick = todayStr
                )
            }

            DailyNotificationManager.SLOT_8AM -> {
                val events = todayDay.safeFestivals
                if (events.isEmpty()) return null

                val monthName = getMonthName(todayDay.month, isEnglish)
                val dateText = "${todayDay.day.toMarathiDigits()} $monthName ${todayDay.year.toMarathiDigits()}"

                val summary = if (events.size == 1) {
                    events.first()
                } else if (isEnglish) {
                    "${events.first()} & ${events.size - 1} more"
                } else {
                    "${events.first()} व आणखी ${events.size - 1} उत्सव"
                }
                val expanded = events.joinToString("\n") { "• $it" }
                BuiltDailyNotification(
                    title = if (isEnglish) {
                        "🎉 Today's Festivals & Events • $dateText"
                    } else {
                        "🎉 आजचे सण व उत्सव • $dateText"
                    },
                    summaryText = summary,
                    expandedText = expanded,
                    targetDateForClick = todayStr
                )
            }

            DailyNotificationManager.SLOT_9AM -> {
                val monthName = getMonthName(todayDay.month, isEnglish)
                val dateText = "${todayDay.day.toMarathiDigits()} $monthName ${todayDay.year.toMarathiDigits()}"
                val clickPrompt = if (isEnglish) {
                    "Tap this notification to view today's complete Panchang & details."
                } else {
                    "डिटेलमध्ये आजचे पंचांग बघायचे असेल तर या नोटिफिकेशनवर क्लिक करा."
                }
                val panchangLines = buildList {
                    if (isEnglish) {
                        todayDay.tithi?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🕉️ Tithi: $it") }
                        todayDay.nakshatra?.trim()?.takeIf { it.isNotEmpty() }?.let { add("✨ Nakshatra: $it") }
                        todayDay.yoga?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🧘 Yoga: $it") }
                        todayDay.karana?.trim()?.takeIf { it.isNotEmpty() }?.let { add("⚡ Karana: $it") }
                        todayDay.rashi?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌙 Moon Rashi: $it") }
                        todayDay.sunrise?.trim()?.takeIf { it.isNotEmpty() }?.let { add("☀️ Sunrise: $it") }
                        todayDay.sunset?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌇 Sunset: $it") }
                        todayDay.moonrise?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌔 Moonrise: $it") }
                    } else {
                        todayDay.tithi?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🕉️ तिथी: $it") }
                        todayDay.nakshatra?.trim()?.takeIf { it.isNotEmpty() }?.let { add("✨ नक्षत्र: $it") }
                        todayDay.yoga?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🧘 योग: $it") }
                        todayDay.karana?.trim()?.takeIf { it.isNotEmpty() }?.let { add("⚡ करण: $it") }
                        todayDay.rashi?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌙 चंद्ररास: $it") }
                        todayDay.sunrise?.trim()?.takeIf { it.isNotEmpty() }?.let { add("☀️ सूर्योदय: $it") }
                        todayDay.sunset?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌇 सूर्यास्त: $it") }
                        todayDay.moonrise?.trim()?.takeIf { it.isNotEmpty() }?.let { add("🌔 चंद्रोदय: $it") }
                    }
                }

                val expanded = if (panchangLines.isNotEmpty()) {
                    "$clickPrompt\n\n${panchangLines.joinToString("\n")}"
                } else {
                    clickPrompt
                }

                BuiltDailyNotification(
                    title = if (isEnglish) {
                        "📅 Today's Panchang • $dateText"
                    } else {
                        "📅 आजचे पंचांग • $dateText"
                    },
                    summaryText = clickPrompt,
                    expandedText = expanded,
                    targetDateForClick = todayStr
                )
            }

            DailyNotificationManager.SLOT_4PM -> {
                if (tomorrowDay == null) return null
                val chaturthiName = tomorrowDay.safeFestivals.firstOrNull {
                    it.contains("चतुर्थी") || it.contains("संकष्ट") || it.contains("अंगारकी") || it.contains("विनायकी") ||
                        it.contains("Chaturthi", true) || it.contains("Sankashti", true)
                } ?: if (tomorrowDay.hasChaturthi) {
                    if (isEnglish) "Sankashti Chaturthi" else "संकष्टी चतुर्थी"
                } else null

                val ekadashiName = tomorrowDay.safeFestivals.firstOrNull {
                    it.contains("एकादशी") || it.contains("Ekadashi", true)
                } ?: if (tomorrowDay.hasEkadashi) {
                    if (isEnglish) "Ekadashi" else "एकादशी"
                } else null

                if (chaturthiName == null && ekadashiName == null) return null

                val title: String
                val body: String
                if (chaturthiName != null) {
                    val isSankashti = tomorrowDay.hasChaturthi || chaturthiName.contains("संकष्ट") ||
                        chaturthiName.contains("अंगारकी") || chaturthiName.contains("Sankashti", true)
                    title = if (isEnglish) "🌺 Tomorrow is $chaturthiName!" else "🌺 उद्या $chaturthiName आहे!"
                    body = if (isSankashti) {
                        val moonTime = tomorrowDay.safeFestivals.firstOrNull { it.contains("चंद्रोदय") || it.contains("Moonrise", true) } ?: ""
                        if (moonTime.isNotBlank()) {
                            if (isEnglish) "🌙 Moonrise: $moonTime | Prepare for Ganesha Puja." else "🌙 चंद्रोदय वेळ: $moonTime | बाप्पाच्या पूजेची तयारी ठेवा."
                        } else {
                            if (isEnglish) "🌙 Tap to view Moonrise timing & Panchang details." else "🌙 चंद्रोदय वेळ पाहण्यासाठी व पंचांग माहितीसाठी येथे टॅप करा."
                        }
                    } else {
                        if (isEnglish) "🌸 Tap to view auspicious Ganesha Puja timings & Panchang." else "🌸 श्री गणेश पूजनाचा शुभ मुहूर्त व पंचांग पाहण्यासाठी टॅप करा."
                    }
                } else {
                    title = if (isEnglish) "🚩 Tomorrow is $ekadashiName!" else "🚩 उद्या $ekadashiName आहे!"
                    body = if (isEnglish) "🙏 Tap to view fasting Tithi, Parana time & auspicious Muhurat." else "🙏 उपवास तिथी, पारणा वेळ व शुभ मुहूर्त पाहण्यासाठी टॅप करा."
                }

                BuiltDailyNotification(
                    title = title,
                    summaryText = body,
                    expandedText = body,
                    targetDateForClick = tomorrowStr.ifBlank { tomorrowDay.date }
                )
            }

            DailyNotificationManager.SLOT_9PM -> {
                if (tomorrowDay == null) return null
                val chaturthiName = tomorrowDay.safeFestivals.firstOrNull {
                    it.contains("चतुर्थी") || it.contains("संकष्ट") || it.contains("अंगारकी") || it.contains("विनायकी") ||
                        it.contains("Chaturthi", true) || it.contains("Sankashti", true)
                } ?: if (tomorrowDay.hasChaturthi) {
                    if (isEnglish) "Sankashti Chaturthi" else "संकष्टी चतुर्थी"
                } else null

                val ekadashiName = tomorrowDay.safeFestivals.firstOrNull {
                    it.contains("एकादशी") || it.contains("Ekadashi", true)
                } ?: if (tomorrowDay.hasEkadashi) {
                    if (isEnglish) "Ekadashi" else "एकादशी"
                } else null

                if (chaturthiName == null && ekadashiName == null) return null

                val title: String
                val body: String
                if (chaturthiName != null) {
                    val isSankashti = tomorrowDay.hasChaturthi || chaturthiName.contains("संकष्ट") ||
                        chaturthiName.contains("अंगारकी") || chaturthiName.contains("Sankashti", true)
                    title = if (isEnglish) "🌺 Reminder: Tomorrow's $chaturthiName" else "🌺 उद्याच्या $chaturthiName चे स्मरण"
                    body = if (isSankashti) {
                        val moonTime = tomorrowDay.safeFestivals.firstOrNull { it.contains("चंद्रोदय") || it.contains("Moonrise", true) } ?: ""
                        if (moonTime.isNotBlank()) {
                            if (isEnglish) "🌙 Moonrise: $moonTime | Prepare for Ganesha Puja." else "🌙 चंद्रोदय वेळ: $moonTime | बाप्पाच्या पूजेची तयारी ठेवा."
                        } else {
                            if (isEnglish) "🌙 Prepare for Puja & Moonrise. Tap for detailed timings." else "🌙 बाप्पाच्या पूजेची व चंद्रोदयाची तयारी ठेवा. सविस्तर वेळेसाठी टॅप करा."
                        }
                    } else {
                        if (isEnglish) "🌸 Tap to view auspicious Ganesha Puja timings & Panchang." else "🌸 श्री गणेश पूजनाचा शुभ मुहूर्त व पंचांग पाहण्यासाठी टॅप करा."
                    }
                } else {
                    title = if (isEnglish) "🚩 Reminder: Tomorrow's $ekadashiName" else "🚩 उद्याच्या $ekadashiName चे स्मरण"
                    body = if (isEnglish) "🙏 Tap to view fasting Tithi, Parana time & auspicious Muhurat." else "🙏 उपवास तिथी, पारणा वेळ व शुभ मुहूर्त पाहण्यासाठी टॅप करा."
                }

                BuiltDailyNotification(
                    title = title,
                    summaryText = body,
                    expandedText = body,
                    targetDateForClick = tomorrowStr.ifBlank { tomorrowDay.date }
                )
            }

            DailyNotificationManager.SLOT_10PM -> {
                val defaultQuote = if (isEnglish) {
                    "No matter how today went, tomorrow brings a fresh morning full of hope. Have a peaceful sleep!"
                } else {
                    "आजचा दिवस कसाही गेला असो, उद्याची नवीन सकाळ नवीन आशा घेऊन येईल. शांत झोप घ्या!"
                }
                val customMsg = DinvisheshProvider.getGoodNightMessage(todayDay.day, todayDay.month)
                val nightQuote = if (customMsg.isNotBlank() &&
                    customMsg != "शुभ रात्री! गोड स्वप्ने पाहा." &&
                    customMsg != "Good Night! Sweet dreams."
                ) {
                    customMsg
                } else {
                    defaultQuote
                }

                val title = if (isEnglish) "🌙 Good Night!" else "🌙 शुभ रात्री!"
                val line3 = "✨ \"$nightQuote\""

                if (tomorrowDay != null) {
                    val tomorrowWar = tomorrowDay.dayOfWeek.ifBlank { if (isEnglish) "Auspicious Day" else "शुभ दिवस" }
                    val tomorrowMonthName = getMonthName(tomorrowDay.month, isEnglish)
                    val tomorrowDateText = "${tomorrowDay.day.toMarathiDigits()} $tomorrowMonthName ${tomorrowDay.year.toMarathiDigits()}"
                    val line1 = if (isEnglish) {
                        "📅 Tomorrow: $tomorrowWar | Date: $tomorrowDateText"
                    } else {
                        "📅 उद्या: $tomorrowWar | दिनांक: $tomorrowDateText"
                    }

                    val tomorrowEvents = tomorrowDay.safeFestivals
                    val line2 = if (tomorrowEvents.isNotEmpty()) {
                        if (isEnglish) "🎉 Festivals: ${tomorrowEvents.joinToString(", ")}" else "🎉 सण: ${tomorrowEvents.joinToString(", ")}"
                    } else null

                    val fullText = if (line2 != null) "$line1\n$line2\n$line3" else "$line1\n$line3"

                    BuiltDailyNotification(
                        title = title,
                        summaryText = line1,
                        expandedText = fullText,
                        targetDateForClick = tomorrowStr.ifBlank { tomorrowDay.date }
                    )
                } else {
                    BuiltDailyNotification(
                        title = title,
                        summaryText = line3,
                        expandedText = line3,
                        targetDateForClick = todayStr
                    )
                }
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

        val lCtx = LanguageManager.wrapContext(context)
        val isEnglish = LanguageManager.isEnglish(lCtx)
        val built = DailyNotificationContentBuilder.build(
            slot = slot,
            todayDay = todayDay,
            tomorrowDay = tomorrowDay,
            todayStr = todayStr,
            tomorrowStr = tomorrowStr,
            isEnglish = isEnglish
        ) ?: run {
            Log.d("DailyNotification", "Notification skipped for slot $slot on $todayStr")
            return
        }

        val contentIntent = Intent(lCtx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("selected_date", built.targetDateForClick)
        }

        val pendingIntent = PendingIntent.getActivity(
            lCtx,
            slot * 100,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationManager = lCtx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannelExists(lCtx, notificationManager)

        val notification = NotificationCompat.Builder(lCtx, DailyNotificationManager.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .apply {
                AppIconManager.loadNotificationLargeIcon(lCtx, isEnglish)?.let { setLargeIcon(it) }
            }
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
