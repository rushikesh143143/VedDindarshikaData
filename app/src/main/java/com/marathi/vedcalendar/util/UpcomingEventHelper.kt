package com.marathi.vedcalendar.util

import android.content.Context
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class UpcomingSpecialEvent(
    val date: String,
    val title: String,
    val shortDateLabel: String,
    val countdownLabel: String,
    val shortBadgeLabel: String,
    val daysUntil: Int,
    val isToday: Boolean,
    val isTomorrow: Boolean
)

/**
 * आगामी सण, एकादशी, संकष्टी, पौर्णिमा व अमावास्या शोधणारे शेअर्ड हेल्पर
 * (विजेट आणि डायनॅमिक App Shortcuts दोन्हींसाठी वापरले जाते).
 */
object UpcomingEventHelper {

    private val shortMonthsMr = mapOf(
        1 to "जाने", 2 to "फेब्रु", 3 to "मार्च", 4 to "एप्रिल",
        5 to "मे", 6 to "जून", 7 to "जुलै", 8 to "ऑग",
        9 to "सप्टें", 10 to "ऑक्टो", 11 to "नोव्हें", 12 to "डिसें"
    )

    private val shortMonthsEn = mapOf(
        1 to "Jan", 2 to "Feb", 3 to "Mar", 4 to "Apr",
        5 to "May", 6 to "Jun", 7 to "Jul", 8 to "Aug",
        9 to "Sep", 10 to "Oct", 11 to "Nov", 12 to "Dec"
    )

    private val shortWeekdaysMr = mapOf(
        1 to "रवि", 2 to "सोम", 3 to "मंगळ", 4 to "बुध",
        5 to "गुरु", 6 to "शुक्र", 7 to "शनि"
    )

    private val shortWeekdaysEn = mapOf(
        1 to "Sun", 2 to "Mon", 3 to "Tue", 4 to "Wed",
        5 to "Thu", 6 to "Fri", 7 to "Sat"
    )

    fun findUpcomingSpecialDays(
        context: Context,
        fromDateStr: String? = null,
        maxCount: Int = 3,
        includeStartDate: Boolean = true
    ): List<UpcomingSpecialEvent> {
        val isEn = LanguageManager.isEnglish(context)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val baseCal = Calendar.getInstance().apply {
            if (!fromDateStr.isNullOrBlank()) {
                try {
                    time = sdf.parse(fromDateStr) ?: time
                } catch (_: Exception) {
                }
            }
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val baseDate = sdf.format(baseCal.time)

        val dataSource = CalendarLocalDataSource(context)
        val allDays = dataSource.getAllDays()
            .asSequence()
            .filter { if (includeStartDate) it.date >= baseDate else it.date > baseDate }
            .sortedBy { it.date }
            .toList()

        val results = mutableListOf<UpcomingSpecialEvent>()
        for (day in allDays) {
            val title = extractPrimarySpecialTitle(day, isEn) ?: continue
            val daysUntil = computeDaysDiff(baseCal, day.date, sdf) ?: continue
            if (daysUntil < 0) continue

            val countdown = when (daysUntil) {
                0 -> if (isEn) "Today" else "आज"
                1 -> if (isEn) "Tomorrow" else "उद्या"
                else -> if (isEn) "In ${daysUntil}d" else "${daysUntil.toMarathiDigits()} दिवसांत"
            }

            val shortBadgeName = when {
                day.isSankashti -> if (isEn) "Sankashti" else "संकष्टी"
                day.isEkadashi -> if (isEn) "Ekadashi" else "एकादशी"
                day.hasPurnima -> if (isEn) "Purnima" else "पौर्णिमा"
                day.hasAmavasya -> if (isEn) "Amavasya" else "अमावास्या"
                else -> title.split("•", "(", "/").firstOrNull()?.trim().orEmpty().take(12)
            }
            val shortBadge = when (daysUntil) {
                0 -> "🔔 $shortBadgeName: ${if (isEn) "Today" else "आज"}"
                1 -> "🔔 $shortBadgeName: ${if (isEn) "Tomorrow" else "उद्या"}"
                else -> "🔔 $shortBadgeName: ${daysUntil.toMarathiDigits()} ${if (isEn) "d" else "दि."}"
            }

            val monthShort = (if (isEn) shortMonthsEn else shortMonthsMr)[day.month] ?: ""
            val weekShort = (if (isEn) shortWeekdaysEn else shortWeekdaysMr)[day.dayOfWeekIndex] ?: ""
            val shortDateLabel = "${day.dayMarathi} $monthShort • $weekShort"

            results.add(
                UpcomingSpecialEvent(
                    date = day.date,
                    title = title,
                    shortDateLabel = shortDateLabel,
                    countdownLabel = countdown,
                    shortBadgeLabel = shortBadge,
                    daysUntil = daysUntil,
                    isToday = daysUntil == 0,
                    isTomorrow = daysUntil == 1
                )
            )
            if (results.size >= maxCount) break
        }
        return results
    }

    private fun extractPrimarySpecialTitle(day: CalendarDay, isEn: Boolean): String? {
        val fests = day.safeFestivals
        if (fests.isNotEmpty()) {
            return fests.first()
        }
        return when {
            day.isSankashti -> if (isEn) "Sankashti Chaturthi" else "संकष्टी चतुर्थी"
            day.isEkadashi -> if (isEn) "Ekadashi" else "एकादशी व्रत"
            day.hasPurnima -> if (isEn) "Purnima" else "पौर्णिमा"
            day.hasAmavasya -> if (isEn) "Amavasya" else "अमावास्या"
            day.isHoliday -> if (isEn) "Public Holiday" else "सार्वजनिक सुट्टी"
            else -> null
        }
    }

    private fun computeDaysDiff(baseCal: Calendar, targetDateStr: String, sdf: SimpleDateFormat): Int? {
        return try {
            val targetDate = sdf.parse(targetDateStr) ?: return null
            val targetCal = Calendar.getInstance().apply {
                time = targetDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffMs = targetCal.timeInMillis - baseCal.timeInMillis
            TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
        } catch (_: Exception) {
            null
        }
    }
}
