package com.example.marathicalendar.domain.model

/**
 * एका संपूर्ण महिन्याचा कालनिर्णय फॉरमॅटमधील डेटा
 */
data class MonthCalendarData(
    val monthNumber: Int, // 1..12
    val year: Int, // 2026
    val monthNameMarathi: String, // "नोव्हेंबर"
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
        val DAY_NAMES = listOf("रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार")
        val DAY_SHORT_LABELS = listOf("र", "सो", "मं", "बु", "गु", "शु", "श")
    }
}
