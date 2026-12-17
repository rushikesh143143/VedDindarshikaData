package com.marathi.vedcalendar.domain.model

import com.google.gson.annotations.SerializedName

/**
 * मराठी आकड्यांमध्ये रूपांतर करण्यासाठी एक्स्टेन्शन फंक्शन
 */
fun Int.toMarathiDigits(): String =
    com.marathi.vedcalendar.util.LanguageManager.formatDigits(this)

fun String.toMarathiDigits(): String =
    com.marathi.vedcalendar.util.LanguageManager.formatDigits(this)

/**
 * कालनिर्णय कॅलेंडरमधील प्रत्येक दिवसाचे मॉडेल (२८ नेमकी फील्ड्स)
 */
data class CalendarDay(
    @SerializedName("date")
    val date: String = "", // "YYYY-MM-DD" e.g. "2026-11-11"

    @SerializedName("day")
    val day: Int = 1, // 1..31

    @SerializedName("month")
    val month: Int = 1, // 1..12

    @SerializedName("year")
    val year: Int = 2026,

    @SerializedName("dayOfWeek")
    val dayOfWeek: String = "", // "रविवार", "सोमवार", ..., "शनिवार"

    @SerializedName("dayOfWeekIndex")
    val dayOfWeekIndex: Int = 1, // 1 = Sunday, 2 = Monday, ..., 7 = Saturday

    @SerializedName("isHoliday")
    val isHoliday: Boolean = false,

    @SerializedName("isShubhDiwas")
    val isShubhDiwas: Boolean = false,

    @SerializedName("marathiMonth")
    val marathiMonth: String? = "", // उदा. "कार्तिक", "पौष"

    @SerializedName("tithi")
    val tithi: String? = "", // उदा. "पौष शु. १३", "कार्तिक व. २"

    @SerializedName("nakshatra")
    val nakshatra: String? = "", // उदा. "अश्विनी", "भरणी"

    @SerializedName("yoga")
    val yoga: String? = "", // उदा. "विष्कंभ", "प्रीती"

    @SerializedName("karana")
    val karana: String? = "", // उदा. "बव", "बालव"

    @SerializedName("rashi")
    val rashi: String? = "", // उदा. "तूळ", "तूळ (१४.५९ नं. वृश्चिक)"

    @SerializedName("festival 1")
    val festival1: String? = "",

    @SerializedName("festival 2")
    val festival2: String? = "",

    @SerializedName("festival 3")
    val festival3: String? = "",

    @SerializedName("festival 4")
    val festival4: String? = "",

    @SerializedName("festival 5")
    val festival5: String? = "",

    @SerializedName("festival 6")
    val festival6: String? = "",

    @SerializedName("festival 7")
    val festival7: String? = "",

    @SerializedName("festival 8")
    val festival8: String? = "",

    @SerializedName("sunrise")
    val sunrise: String? = "०६:४५",

    @SerializedName("sunset")
    val sunset: String? = "१८:३०",

    @SerializedName("moonrise")
    val moonrise: String? = "",

    @SerializedName("isSankashti")
    val isSankashti: Boolean = false,

    @SerializedName("isEkadashi")
    val isEkadashi: Boolean = false,

    @SerializedName("isPurnima")
    val isPurnima: Boolean = false,

    @SerializedName("isPournima")
    val isPournima: Boolean = false,

    @SerializedName("isAmavasya")
    val isAmavasya: Boolean = false,

    @SerializedName("isShravan")
    val isShravan: Boolean = false,

    @SerializedName("shareableFestivals")
    val shareableFestivals: List<String>? = null
) {
    val dayMarathi: String
        get() = day.toMarathiDigits()

    val yearMarathi: String
        get() = year.toMarathiDigits()

    val isSunday: Boolean
        get() = dayOfWeekIndex == 1

    /**
     * संकष्टी चतुर्थी डिटेक्शन (केवळ JSON फ्लॅगवर आधारित)
     */
    val hasChaturthi: Boolean
        get() = isSankashti

    /**
     * एकादशी डिटेक्शन (केवळ JSON फ्लॅगवर आधारित)
     */
    val hasEkadashi: Boolean
        get() = isEkadashi

    /**
     * पौर्णिमा / पूर्णिमा डिटेक्शन (केवळ JSON फ्लॅगवर आधारित)
     */
    val hasPurnima: Boolean
        get() = isPurnima || isPournima

    /**
     * अमावस्या / अमावास्या डिटेक्शन (केवळ JSON फ्लॅगवर आधारित)
     */
    val hasAmavasya: Boolean
        get() = isAmavasya

    /**
     * श्रावण मास डिटेक्शन (JSON मधील isShravan फ्लॅग किंवा अधिकृत श्रावण तारखा)
     * २०२६: १३ ऑगस्ट २०२६ ते १० सप्टेंबर २०२६
     * २०२७: ३ ऑगस्ट २०२७ ते ३० ऑगस्ट २०२७
     */
    val isShravanDay: Boolean
        get() = isShravan || (date in "2026-08-13".."2026-09-10") || (date in "2027-08-03".."2027-08-30")

    /**
     * श्रावणी सोमवार डिटेक्शन (श्रावणातील सर्व सोमवार)
     */
    val isShravaniSomwar: Boolean
        get() = isShravanDay && dayOfWeekIndex == 2

    /**
     * सर्व उपलब्ध सण व उत्सवांची यादी (festival 1 ते festival 8 पैकी जे रिक्त नाहीत ते)
     */
    val safeFestivals: List<String>
        get() = listOfNotNull(
            festival1, festival2, festival3, festival4,
            festival5, festival6, festival7, festival8
        ).map { it.trim() }.filter { it.isNotEmpty() }

    /**
     * व्हॉट्सॲप स्टेटस / सण शुभेच्छा बॅनरसाठी डॅशबोर्डवरून निवडलेले सण
     * जर डॅशबोर्डवरून shareableFestivals सेट केले असतील तर तेच, अन्यथा सर्व उपलब्ध safeFestivals
     */
    val statusShareFestivals: List<String>
        get() = if (shareableFestivals != null) {
            shareableFestivals.map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            safeFestivals
        }

    /**
     * मेन कॅलेंडर सेलसाठी फक्त festival 1 आणि festival 2
     */
    val gridFestivals: List<String>
        get() = listOfNotNull(festival1, festival2).map { it.trim() }.filter { it.isNotEmpty() }

    val safeSunrise: String
        get() = if (!sunrise.isNullOrBlank()) sunrise else if (com.marathi.vedcalendar.util.LanguageManager.isEnglish()) "06:45" else "०६:४५"

    val safeSunset: String
        get() = if (!sunset.isNullOrBlank()) sunset else if (com.marathi.vedcalendar.util.LanguageManager.isEnglish()) "18:30" else "१८:३०"

    val safeShubhDivas: String
        get() = if (isShubhDiwas) {
            when (com.marathi.vedcalendar.util.LanguageManager.getCurrentLanguageOrDefault()) {
                com.marathi.vedcalendar.util.LanguageManager.LANG_ENGLISH -> "Auspicious Day"
                com.marathi.vedcalendar.util.LanguageManager.LANG_HINDI -> "शुभ दिन"
                else -> "शुभ दिवस"
            }
        } else ""

    val shubhDivas: String?
        get() = safeShubhDivas

    val specialNotes: String?
        get() = safeFestivals.joinToString(", ")

    val holidayReason: String?
        get() = safeFestivals.firstOrNull() ?: ""

    val gridDisplayText: String
        get() = gridFestivals.joinToString("\n")

    /**
     * हेडर: "पौष शु. १३" किंवा "१ तारीख"
     */
    val formattedPakshaTithiHeader: String
        get() = if (!tithi.isNullOrBlank()) {
            tithi
        } else if (com.marathi.vedcalendar.util.LanguageManager.isEnglish()) {
            "Day $dayMarathi"
        } else if (com.marathi.vedcalendar.util.LanguageManager.isHindi()) {
            "$dayMarathi तिथि"
        } else {
            "$dayMarathi तारीख"
        }

    val displayTithi: String
        get() = tithi ?: ""

    val displayNakshatra: String
        get() = nakshatra ?: ""

    val displayYoga: String
        get() = yoga ?: ""

    val displayKarana: String
        get() = karana ?: ""

    val displayRashtriya: String
        get() = (day + 9).coerceIn(1, 31).toMarathiDigits()

    val displayRashi: String
        get() {
            if (!rashi.isNullOrBlank()) return rashi
            val isEn = com.marathi.vedcalendar.util.LanguageManager.isEnglish()
            val isHi = com.marathi.vedcalendar.util.LanguageManager.isHindi()
            val nak = nakshatra?.trim() ?: ""
            return when {
                nak.contains("अश्विनी") || nak.contains("भरणी") || nak.contains("कृत्तिका") ||
                    nak.contains("Ashwini", true) || nak.contains("Bharani", true) || nak.contains("Krittika", true) -> if (isEn) "Aries" else "मेष"
                nak.contains("रोहिणी") || nak.contains("मृगशीर्ष") || nak.contains("मृग") ||
                    nak.contains("Rohini", true) || nak.contains("Mrig", true) -> if (isEn) "Taurus" else "वृषभ"
                nak.contains("आर्द्रा") || nak.contains("पुनर्वसु") ||
                    nak.contains("Ardra", true) || nak.contains("Punarvasu", true) -> if (isEn) "Gemini" else "मिथुन"
                nak.contains("पुष्य") || nak.contains("आश्लेषा") ||
                    nak.contains("Pushya", true) || nak.contains("Ashlesha", true) -> if (isEn) "Cancer" else "कर्क"
                nak.contains("मघा") || nak.contains("पूर्वा फाल्गुनी") || nak.contains("पू.फाल्गुनी") ||
                    nak.contains("Magha", true) || nak.contains("Purva Phalguni", true) -> if (isEn) "Leo" else "सिंह"
                nak.contains("उत्तरा फाल्गुनी") || nak.contains("उ.फाल्गुनी") || nak.contains("हस्त") ||
                    nak.contains("Uttara Phalguni", true) || nak.contains("Hasta", true) -> if (isEn) "Virgo" else "कन्या"
                nak.contains("चित्रा") || nak.contains("स्वाती") || nak.contains("स्वाति") || nak.contains("विशाखा") ||
                    nak.contains("Chitra", true) || nak.contains("Swati", true) || nak.contains("Vishakha", true) -> if (isEn) "Libra" else if (isHi) "तुला" else "तूळ"
                nak.contains("अनुराधा") || nak.contains("ज्येष्ठा") ||
                    nak.contains("Anuradha", true) || nak.contains("Jyeshtha", true) -> if (isEn) "Scorpio" else "वृश्चिक"
                nak.contains("मूळ") || nak.contains("पूर्वाषाढा") ||
                    nak.contains("Mula", true) || nak.contains("Purva Ashadha", true) -> if (isEn) "Sagittarius" else "धनु"
                nak.contains("उत्तराषाढा") || nak.contains("श्रवण") ||
                    nak.contains("Uttara Ashadha", true) || nak.contains("Shravana", true) -> if (isEn) "Capricorn" else "मकर"
                nak.contains("धनिष्ठा") || nak.contains("शततारका") ||
                    nak.contains("Dhanishta", true) || nak.contains("Shatabhisha", true) -> if (isEn) "Aquarius" else "कुंभ"
                nak.contains("पूर्वाभाद्रपदा") || nak.contains("पू.भाद्रपदा") || nak.contains("उत्तराभाद्रपदा") || nak.contains("उ.भाद्रपदा") || nak.contains("रेवती") ||
                    nak.contains("Bhadrapada", true) || nak.contains("Revati", true) -> if (isEn) "Pisces" else "मीन"
                else -> if (isEn) "Aries" else "मेष"
            }
        }

    val rashiSymbol: String
        get() {
            val r = displayRashi
            return when {
                r.startsWith("मेष") || r.startsWith("Mesh", true) || r.contains("Aries", true) || (r.contains("मेष") && !r.contains("नं.")) -> "♈"
                r.startsWith("वृषभ") || r.startsWith("Vrishabh", true) || r.startsWith("Vrushabh", true) || r.contains("Taurus", true) || (r.contains("वृषभ") && !r.contains("नं.")) -> "♉"
                r.startsWith("मिथुन") || r.startsWith("Mithun", true) || r.contains("Gemini", true) || (r.contains("मिथुन") && !r.contains("नं.")) -> "♊"
                r.startsWith("कर्क") || r.startsWith("Kark", true) || r.contains("Cancer", true) || (r.contains("कर्क") && !r.contains("नं.")) -> "♋"
                r.startsWith("सिंह") || r.startsWith("Simha", true) || r.contains("Leo", true) || (r.contains("सिंह") && !r.contains("नं.")) -> "♌"
                r.startsWith("कन्या") || r.startsWith("Kanya", true) || r.contains("Virgo", true) || (r.contains("कन्या") && !r.contains("नं.")) -> "♍"
                r.startsWith("तूळ") || r.startsWith("Tula", true) || r.contains("Libra", true) || (r.contains("तूळ") && !r.contains("नं.")) -> "♎"
                r.startsWith("वृश्चिक") || r.startsWith("Vrishchik", true) || r.startsWith("Vrushchik", true) || r.contains("Scorpio", true) || (r.contains("वृश्चिक") && !r.contains("नं.")) -> "♏"
                r.startsWith("धनू") || r.startsWith("धनु") || r.startsWith("Dhanu", true) || r.contains("Sagittarius", true) || ((r.contains("धनू") || r.contains("धनु")) && !r.contains("नं.")) -> "♐"
                r.startsWith("मकर") || r.startsWith("Makar", true) || r.contains("Capricorn", true) || (r.contains("मकर") && !r.contains("नं.")) -> "♑"
                r.startsWith("कुंभ") || r.startsWith("Kumbh", true) || r.contains("Aquarius", true) || (r.contains("कुंभ") && !r.contains("नं.")) -> "♒"
                r.startsWith("मीन") || r.startsWith("Meen", true) || r.contains("Pisces", true) || (r.contains("मीन") && !r.contains("नं.")) -> "♓"
                else -> "♈"
            }
        }

    private fun formatTimeRange(start: String, end: String): String {
        return when {
            com.marathi.vedcalendar.util.LanguageManager.isEnglish() -> "$start to $end"
            com.marathi.vedcalendar.util.LanguageManager.isHindi() -> "${start.toMarathiDigits()} से ${end.toMarathiDigits()}"
            else -> "${start.toMarathiDigits()} ते ${end.toMarathiDigits()}"
        }
    }

    val rahukaal: String
        get() = when (dayOfWeekIndex) {
            1 -> formatTimeRange("16:30", "18:00") // रविवार
            2 -> formatTimeRange("07:30", "09:00") // सोमवार
            3 -> formatTimeRange("15:00", "16:30") // मंगळवार
            4 -> formatTimeRange("12:00", "13:30") // बुधवार
            5 -> formatTimeRange("13:30", "15:00") // गुरुवार
            6 -> formatTimeRange("10:30", "12:00") // शुक्रवार
            7 -> formatTimeRange("09:00", "10:30") // शनिवार
            else -> formatTimeRange("12:00", "13:30")
        }

    val abhijitMuhurat: String
        get() = if (dayOfWeekIndex == 4) {
            when {
                com.marathi.vedcalendar.util.LanguageManager.isEnglish() -> "Avoid Abhijit on Wed"
                com.marathi.vedcalendar.util.LanguageManager.isHindi() -> "बुधवार को अभिजित वर्ज्य"
                else -> "बुधवारी अभिजित वर्ज्य"
            }
        } else {
            formatTimeRange("11:48", "12:36")
        }

    val amritKaal: String
        get() = when (dayOfWeekIndex) {
            1 -> formatTimeRange("09:15", "10:45")
            2 -> formatTimeRange("11:00", "12:30")
            3 -> formatTimeRange("08:45", "10:15")
            4 -> formatTimeRange("15:30", "17:00")
            5 -> formatTimeRange("06:30", "08:00")
            6 -> formatTimeRange("14:00", "15:30")
            7 -> formatTimeRange("16:00", "17:30")
            else -> formatTimeRange("09:00", "10:30")
        }

    val gulikaKaal: String
        get() = when (dayOfWeekIndex) {
            1 -> formatTimeRange("15:00", "16:30")
            2 -> formatTimeRange("13:30", "15:00")
            3 -> formatTimeRange("12:00", "13:30")
            4 -> formatTimeRange("10:30", "12:00")
            5 -> formatTimeRange("09:00", "10:30")
            6 -> formatTimeRange("07:30", "09:00")
            7 -> formatTimeRange("06:00", "07:30")
            else -> formatTimeRange("09:00", "10:30")
        }

    val suvichar: String
        get() = com.marathi.vedcalendar.data.datasource.DinvisheshProvider.getSuvichar(day, month)

    val dinvishesh: String
        get() = com.marathi.vedcalendar.data.datasource.DinvisheshProvider.getDinvishesh(day, month, safeFestivals)
}
