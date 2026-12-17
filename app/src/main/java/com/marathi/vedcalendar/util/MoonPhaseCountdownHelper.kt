package com.marathi.vedcalendar.util

import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * पौर्णिमा व अमावास्या किती दिवस बाकी आहेत हे मोजण्यासाठी उपयुक्त हेल्पर.
 * प्रथम Room DB मधील अचूक तारखा वापरतो (क्षय/वृद्धी तिथींमुळे अचूकता टिकते),
 * आणि डेटा उपलब्ध नसल्यास तिथीवरून सुरक्षित गणना करतो.
 */
object MoonPhaseCountdownHelper {

    fun formatCountdown(
        day: CalendarDay,
        nextPurnimaDate: String?,
        nextAmavasyaDate: String?,
        isEnglish: Boolean = LanguageManager.isEnglish(),
        isHindi: Boolean = LanguageManager.isHindi()
    ): String {
        val tithiText = day.tithi?.trim() ?: ""
        val isTodayPurnima = day.hasPurnima ||
            tithiText.contains("पौर्णिमा") ||
            tithiText.contains("पूर्णिमा") ||
            tithiText.contains("purnima", true) ||
            tithiText.contains("full moon", true)
        if (isTodayPurnima) return when {
            isEnglish -> "Full Moon Today"
            isHindi -> "आज पूर्णिमा"
            else -> "आज पौर्णिमा"
        }

        val isTodayAmavasya = day.hasAmavasya ||
            tithiText.contains("अमावास्या") ||
            tithiText.contains("अमावस्या") ||
            tithiText.contains("amavasya", true) ||
            tithiText.contains("new moon", true)
        if (isTodayAmavasya) return when {
            isEnglish -> "New Moon Today"
            isHindi -> "आज अमावस्या"
            else -> "आज अमावास्या"
        }

        val pDiff = daysBetween(day.date, nextPurnimaDate)
        val aDiff = daysBetween(day.date, nextAmavasyaDate)

        if (pDiff != null && pDiff > 0 && (aDiff == null || aDiff <= 0 || pDiff <= aDiff)) {
            return when {
                isEnglish -> "Full Moon in $pDiff ${if (pDiff == 1) "day" else "days"}"
                isHindi -> "पूर्णिमा ${pDiff.toMarathiDigits()} दिन शेष"
                else -> "पौर्णिमा ${pDiff.toMarathiDigits()} दिवस बाकी"
            }
        }
        if (aDiff != null && aDiff > 0) {
            return when {
                isEnglish -> "New Moon in $aDiff ${if (aDiff == 1) "day" else "days"}"
                isHindi -> "अमावस्या ${aDiff.toMarathiDigits()} दिन शेष"
                else -> "अमावास्या ${aDiff.toMarathiDigits()} दिवस बाकी"
            }
        }

        return estimateFromTithi(tithiText, isEnglish, isHindi)
    }

    internal fun daysBetween(startDateStr: String, endDateStr: String?): Int? {
        if (startDateStr.isBlank() || endDateStr.isNullOrBlank()) return null
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val start = sdf.parse(startDateStr) ?: return null
            val end = sdf.parse(endDateStr) ?: return null
            val diffMs = end.time - start.time
            val days = (diffMs.toDouble() / TimeUnit.DAYS.toMillis(1)).roundToInt()
            if (days >= 0) days else null
        } catch (_: Exception) {
            null
        }
    }

    private fun estimateFromTithi(tithiText: String, isEnglish: Boolean = false, isHindi: Boolean = false): String {
        val isKrishna = tithiText.contains("व.") ||
            tithiText.contains("कृ.") ||
            tithiText.contains("कृष्ण") ||
            tithiText.contains("वद्य") ||
            tithiText.contains("krishna", true) ||
            tithiText.contains("vadya", true)
        val tithiNum = parseTithiNumber(tithiText)
        val remaining = (15 - tithiNum).coerceIn(1, 14)
        return if (isKrishna) {
            when {
                isEnglish -> "New Moon in $remaining ${if (remaining == 1) "day" else "days"}"
                isHindi -> "अमावस्या ${remaining.toMarathiDigits()} दिन शेष"
                else -> "अमावास्या ${remaining.toMarathiDigits()} दिवस बाकी"
            }
        } else {
            when {
                isEnglish -> "Full Moon in $remaining ${if (remaining == 1) "day" else "days"}"
                isHindi -> "पूर्णिमा ${remaining.toMarathiDigits()} दिन शेष"
                else -> "पौर्णिमा ${remaining.toMarathiDigits()} दिवस बाकी"
            }
        }
    }

    private fun parseTithiNumber(tithiText: String): Int {
        return when {
            tithiText.contains("चतुर्दशी") || tithiText.contains("chaturdashi", true) || tithiText.contains("१४") || tithiText.contains("14") -> 14
            tithiText.contains("त्रयोदशी") || tithiText.contains("trayodashi", true) || tithiText.contains("१३") || tithiText.contains("13") -> 13
            tithiText.contains("द्वादशी") || tithiText.contains("dwadashi", true) || tithiText.contains("१२") || tithiText.contains("12") -> 12
            tithiText.contains("एकादशी") || tithiText.contains("ekadashi", true) || tithiText.contains("११") || tithiText.contains("11") -> 11
            tithiText.contains("दशमी") || tithiText.contains("dashami", true) || tithiText.contains("१०") || tithiText.contains("10") -> 10
            tithiText.contains("नवमी") || tithiText.contains("navami", true) || tithiText.contains("९") || tithiText.contains("9") -> 9
            tithiText.contains("अष्टमी") || tithiText.contains("ashtami", true) || tithiText.contains("८") || tithiText.contains("8") -> 8
            tithiText.contains("सप्तमी") || tithiText.contains("saptami", true) || tithiText.contains("७") || tithiText.contains("7") -> 7
            tithiText.contains("षष्ठी") || tithiText.contains("shashthi", true) || tithiText.contains("६") || tithiText.contains("6") -> 6
            tithiText.contains("पंचमी") || tithiText.contains("panchami", true) || tithiText.contains("५") || tithiText.contains("5") -> 5
            tithiText.contains("चतुर्थी") || tithiText.contains("chaturthi", true) || tithiText.contains("४") || tithiText.contains("4") -> 4
            tithiText.contains("तृतीया") || tithiText.contains("tritiya", true) || tithiText.contains("३") || tithiText.contains("3") -> 3
            tithiText.contains("द्वितीया") || tithiText.contains("dwitiya", true) || tithiText.contains("२") || tithiText.contains("2") -> 2
            tithiText.contains("प्रतिपदा") || tithiText.contains("pratipada", true) || tithiText.contains("१") || tithiText.contains("1") -> 1
            else -> 7
        }
    }
}
