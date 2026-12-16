package com.marathi.vedcalendar.domain.model

import com.marathi.vedcalendar.util.LanguageManager

/**
 * एका संपूर्ण महिन्याचा कालनिर्णय फॉरमॅटमधील डेटा
 */
data class MonthCalendarData(
    val monthNumber: Int, // 1..12
    val year: Int, // 2026
    val monthNameMarathi: String, // "नोव्हेंबर" / "November"
    val shakaSamvat: String, // "आश्विन / कार्तिक शके १९४८"
    val allDays: List<CalendarDay>,
    /**
     * ७ ओळी (Rows: रवि, सोम, मंगळ, बुध, गुरु, शुक्र, शनि)
     * आणि ५ ते ६ स्तंभ (Columns: आठवडे)
     * gridMatrix[rowIndex][colIndex]
     */
    val gridMatrix: List<List<CalendarDay?>>
) {
    val monthNumberMarathi: String
        get() = monthNumber.toMarathiDigits()

    val yearMarathi: String
        get() = year.toMarathiDigits()

    companion object {
        private val DAY_NAMES_MR = listOf("रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार")
        private val DAY_NAMES_EN = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        private val DAY_NAMES_HI = listOf("रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार")

        private val DAY_RIBBON_LABELS_EN = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
        private val DAY_SHORT_MR = listOf("र", "सो", "मं", "बु", "गु", "शु", "श")
        private val DAY_SHORT_EN = listOf("S", "M", "T", "W", "T", "F", "S")
        private val DAY_SHORT_HI = listOf("र", "सो", "मं", "बु", "गु", "शु", "श")

        val DAY_NAMES: List<String>
            get() = when (LanguageManager.getCurrentLanguageOrDefault()) {
                LanguageManager.LANG_ENGLISH -> DAY_NAMES_EN
                LanguageManager.LANG_HINDI -> DAY_NAMES_HI
                else -> DAY_NAMES_MR
            }

        val DAY_RIBBON_LABELS: List<String>
            get() = when (LanguageManager.getCurrentLanguageOrDefault()) {
                LanguageManager.LANG_ENGLISH -> DAY_RIBBON_LABELS_EN
                LanguageManager.LANG_HINDI -> DAY_NAMES_HI
                else -> DAY_NAMES_MR
            }

        val DAY_SHORT_LABELS: List<String>
            get() = when (LanguageManager.getCurrentLanguageOrDefault()) {
                LanguageManager.LANG_ENGLISH -> DAY_SHORT_EN
                LanguageManager.LANG_HINDI -> DAY_SHORT_HI
                else -> DAY_SHORT_MR
            }
    }
}
