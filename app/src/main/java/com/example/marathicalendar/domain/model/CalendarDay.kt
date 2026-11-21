package com.example.marathicalendar.domain.model

import com.google.gson.annotations.SerializedName

/**
 * मराठी आकड्यांमध्ये रूपांतर करण्यासाठी एक्स्टेन्शन फंक्शन
 */
fun Int.toMarathiDigits(): String {
    val marathiDigits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
    return this.toString().map { char ->
        if (char in '0'..'9') marathiDigits[char - '0'] else char
    }.joinToString("")
}

fun String.toMarathiDigits(): String {
    val marathiDigits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
    return this.map { char ->
        if (char in '0'..'9') marathiDigits[char - '0'] else char
    }.joinToString("")
}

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

    @SerializedName("isChaturthi")
    val isChaturthi: Boolean = false,

    @SerializedName("isEkadashi")
    val isEkadashi: Boolean = false,

    @SerializedName("isPurnima")
    val isPurnima: Boolean = false,

    @SerializedName("isPournima")
    val isPournima: Boolean = false,

    @SerializedName("isAmavasya")
    val isAmavasya: Boolean = false
) {
    val dayMarathi: String
        get() = day.toMarathiDigits()

    val yearMarathi: String
        get() = year.toMarathiDigits()

    val isSunday: Boolean
        get() = dayOfWeekIndex == 1

    /**
     * चतुर्थी / संकष्टी डिटेक्शन (JSON फ्लॅग्स किंवा तिथी/सण)
     */
    val hasChaturthi: Boolean
        get() = isSankashti || isChaturthi ||
            (tithi?.contains(" ४") == true) ||
            (tithi?.contains("चतुर्थी") == true) ||
            (festival1?.contains("चतुर्थी") == true) ||
            (festival2?.contains("चतुर्थी") == true)

    /**
     * एकादशी डिटेक्शन (JSON फ्लॅग किंवा तिथी/सण)
     */
    val hasEkadashi: Boolean
        get() = isEkadashi ||
            (tithi?.contains(" ११") == true) ||
            (tithi?.contains("एकादशी") == true) ||
            (festival1?.contains("एकादशी") == true) ||
            (festival2?.contains("एकादशी") == true)

    /**
     * पौर्णिमा / पूर्णिमा डिटेक्शन (JSON फ्लॅग किंवा तिथी/सण)
     */
    val hasPurnima: Boolean
        get() = isPurnima || isPournima ||
            (tithi?.contains("पौर्णिमा") == true) ||
            (tithi?.contains("पूर्णिमा") == true) ||
            (festival1?.contains("पौर्णिमा") == true) ||
            (festival1?.contains("पूर्णिमा") == true) ||
            (festival2?.contains("पौर्णिमा") == true) ||
            (festival2?.contains("पूर्णिमा") == true)

    /**
     * अमावस्या / अमावास्या डिटेक्शन (JSON फ्लॅग किंवा तिथी/सण)
     */
    val hasAmavasya: Boolean
        get() = isAmavasya ||
            (tithi?.contains("अमावास्या") == true) ||
            (tithi?.contains("अमावस्या") == true) ||
            (festival1?.contains("अमावास्या") == true) ||
            (festival1?.contains("अमावस्या") == true) ||
            (festival2?.contains("अमावास्या") == true) ||
            (festival2?.contains("अमावस्या") == true)

    /**
     * सर्व उपलब्ध सण व उत्सवांची यादी (festival 1 ते festival 8 पैकी जे रिक्त नाहीत ते)
     */
    val safeFestivals: List<String>
        get() = listOfNotNull(
            festival1, festival2, festival3, festival4,
            festival5, festival6, festival7, festival8
        ).map { it.trim() }.filter { it.isNotEmpty() }

    /**
     * मेन कॅलेंडर सेलसाठी फक्त festival 1 आणि festival 2
     */
    val gridFestivals: List<String>
        get() = listOfNotNull(festival1, festival2).map { it.trim() }.filter { it.isNotEmpty() }

    val safeSunrise: String
        get() = if (!sunrise.isNullOrBlank()) sunrise else "०६:४५"

    val safeSunset: String
        get() = if (!sunset.isNullOrBlank()) sunset else "१८:३०"

    val safeShubhDivas: String
        get() = if (isShubhDiwas) "शुभ दिवस" else ""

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
        get() = if (!tithi.isNullOrBlank()) tithi else "$dayMarathi तारीख"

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
            val nak = nakshatra?.trim() ?: ""
            return when {
                nak.contains("अश्विनी") || nak.contains("भरणी") || nak.contains("कृत्तिका") -> "मेष"
                nak.contains("रोहिणी") || nak.contains("मृगशीर्ष") -> "वृषभ"
                nak.contains("आर्द्रा") || nak.contains("पुनर्वसु") -> "मिथुन"
                nak.contains("पुष्य") || nak.contains("आश्लेषा") -> "कर्क"
                nak.contains("मघा") || nak.contains("पूर्वा फाल्गुनी") -> "सिंह"
                nak.contains("उत्तरा फाल्गुनी") || nak.contains("हस्त") -> "कन्या"
                nak.contains("चित्रा") || nak.contains("स्वाती") || nak.contains("विशाखा") -> "तूळ"
                nak.contains("अनुराधा") || nak.contains("ज्येष्ठा") -> "वृश्चिक"
                nak.contains("मूळ") || nak.contains("पूर्वाषाढा") -> "धनु"
                nak.contains("उत्तराषाढा") || nak.contains("श्रवण") -> "मकर"
                nak.contains("धनिष्ठा") || nak.contains("शततारका") -> "कुंभ"
                nak.contains("पूर्वाभाद्रपदा") || nak.contains("उत्तराभाद्रपदा") || nak.contains("रेवती") -> "मीन"
                else -> "मेष"
            }
        }

    val rashiSymbol: String
        get() = when (displayRashi) {
            "मेष" -> "♈"
            "वृषभ" -> "♉"
            "मिथुन" -> "♊"
            "कर्क" -> "♋"
            "सिंह" -> "♌"
            "कन्या" -> "♍"
            "तूळ" -> "♎"
            "वृश्चिक" -> "♏"
            "धनु" -> "♐"
            "मकर" -> "♑"
            "कुंभ" -> "♒"
            "मीन" -> "♓"
            else -> "♈"
        }

    val rahukaal: String
        get() = when (dayOfWeekIndex) {
            1 -> "१६:३० ते १८:००" // रविवार
            2 -> "०७:३० ते ०९:००" // सोमवार
            3 -> "१५:०० ते १६:३०" // मंगळवार
            4 -> "१२:०० ते १३:३०" // बुधवार
            5 -> "१३:३० ते १५:००" // गुरुवार
            6 -> "१०:३० ते १२:००" // शुक्रवार
            7 -> "०९:०० ते १०:३०" // शनिवार
            else -> "१२:०० ते १३:३०"
        }

    val abhijitMuhurat: String
        get() = if (dayOfWeekIndex == 4) "बुधवारी अभिजित वर्ज्य" else "११:४८ ते १२:३६"

    val amritKaal: String
        get() = when (dayOfWeekIndex) {
            1 -> "०९:१५ ते १०:४५"
            2 -> "११:०० ते १२:३०"
            3 -> "०८:४५ ते १०:१५"
            4 -> "१५:३० ते १७:००"
            5 -> "०६:३० ते ०८:००"
            6 -> "१४:०० ते १५:३०"
            7 -> "१६:०० ते १७:३०"
            else -> "०९:०० ते १०:३०"
        }

    val gulikaKaal: String
        get() = when (dayOfWeekIndex) {
            1 -> "१५:०० ते १६:३०"
            2 -> "१३:३० ते १५:००"
            3 -> "१२:०० ते १३:३०"
            4 -> "१०:३० ते १२:००"
            5 -> "०९:०० ते १०:३०"
            6 -> "०७:३० ते ०९:००"
            7 -> "०६:०० ते ०७:३०"
            else -> "०९:०० ते १०:३०"
        }

    val suvichar: String
        get() = com.example.marathicalendar.data.datasource.DinvisheshProvider.getSuvichar(day, month)

    val dinvishesh: String
        get() = com.example.marathicalendar.data.datasource.DinvisheshProvider.getDinvishesh(day, month, safeFestivals)
}
