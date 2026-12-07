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
        nextAmavasyaDate: String?
    ): String {
        val tithiText = day.tithi?.trim() ?: ""
        val isTodayPurnima = day.hasPurnima || tithiText.contains("पौर्णिमा") || tithiText.contains("पूर्णिमा")
        if (isTodayPurnima) return "आज पौर्णिमा"

        val isTodayAmavasya = day.hasAmavasya || tithiText.contains("अमावास्या") || tithiText.contains("अमावस्या")
        if (isTodayAmavasya) return "आज अमावास्या"

        val pDiff = daysBetween(day.date, nextPurnimaDate)
        val aDiff = daysBetween(day.date, nextAmavasyaDate)

        if (pDiff != null && pDiff > 0 && (aDiff == null || aDiff <= 0 || pDiff <= aDiff)) {
            return "पौर्णिमा ${pDiff.toMarathiDigits()} दिवस बाकी"
        }
        if (aDiff != null && aDiff > 0) {
            return "अमावास्या ${aDiff.toMarathiDigits()} दिवस बाकी"
        }

        return estimateFromTithi(tithiText)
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

    private fun estimateFromTithi(tithiText: String): String {
        val isKrishna = tithiText.contains("व.") || tithiText.contains("कृ.") || tithiText.contains("कृष्ण") || tithiText.contains("वद्य")
        val tithiNum = parseTithiNumber(tithiText)
        val remaining = (15 - tithiNum).coerceIn(1, 14)
        return if (isKrishna) {
            "अमावास्या ${remaining.toMarathiDigits()} दिवस बाकी"
        } else {
            "पौर्णिमा ${remaining.toMarathiDigits()} दिवस बाकी"
        }
    }

    private fun parseTithiNumber(tithiText: String): Int {
        return when {
            tithiText.contains("चतुर्दशी") || tithiText.contains("१४") || tithiText.contains("14") -> 14
            tithiText.contains("त्रयोदशी") || tithiText.contains("१३") || tithiText.contains("13") -> 13
            tithiText.contains("द्वादशी") || tithiText.contains("१२") || tithiText.contains("12") -> 12
            tithiText.contains("एकादशी") || tithiText.contains("११") || tithiText.contains("11") -> 11
            tithiText.contains("दशमी") || tithiText.contains("१०") || tithiText.contains("10") -> 10
            tithiText.contains("नवमी") || tithiText.contains("९") || tithiText.contains("9") -> 9
            tithiText.contains("अष्टमी") || tithiText.contains("८") || tithiText.contains("8") -> 8
            tithiText.contains("सप्तमी") || tithiText.contains("७") || tithiText.contains("7") -> 7
            tithiText.contains("षष्ठी") || tithiText.contains("६") || tithiText.contains("6") -> 6
            tithiText.contains("पंचमी") || tithiText.contains("५") || tithiText.contains("5") -> 5
            tithiText.contains("चतुर्थी") || tithiText.contains("४") || tithiText.contains("4") -> 4
            tithiText.contains("तृतीया") || tithiText.contains("३") || tithiText.contains("3") -> 3
            tithiText.contains("द्वितीया") || tithiText.contains("२") || tithiText.contains("2") -> 2
            tithiText.contains("प्रतिपदा") || tithiText.contains("१") || tithiText.contains("1") -> 1
            else -> 7
        }
    }
}
