package com.marathi.vedcalendar.util

/**
 * सण, उत्सव, जयंती व महापरिनिर्वाण/पुण्यतिथी यांमधील भेद ओळखून
 * मराठी संस्कृती व आदरार्थी व्याकरणाला शोभेल असा मजकूर तयार करणारे इंजिन.
 */
enum class EventSentimentType {
    CELEBRATION,    // सण, उत्सव, जयंती (केवळ हार्दिक शुभेच्छा)
    TRIBUTE,        // महापरिनिर्वाण दिन, पुण्यतिथी, स्मृतीदिन, हुतात्मा दिन (केवळ विनम्र अभिवादन / आदरांजली)
    NATIONAL_DAY    // संविधान दिन, स्वातंत्र्य दिन, महाराष्ट्र दिन (हार्दिक शुभेच्छा)
}

data class EventHonorificInfo(
    val sentimentType: EventSentimentType,
    val mangalacharan: String,       // शीर्ष मंगलाचरण उदा. "॥ पावन स्मृतीस शतशः प्रणाम ॥"
    val bannerHeaderLine: String,    // मुख्य शीर्षक उदा. "छत्रपती शिवाजी महाराज यांच्या जयंतीनिमित्त..."
    val defaultGreetingText: String, // संपादनयोग्य मुख्य संदेश
    val badgeLabel: String,          // बॅज उदा. "विनम्र अभिवादन" किंवा "हार्दिक शुभेच्छा"
    val bgGradientStart: Long,       // बॅनरची पार्श्वभूमी रंगछटा
    val bgGradientEnd: Long
)

object EventHonorificEngine {

    // आदरांजली / अभिवादन दर्शक कीवर्ड्स
    private val tributeKeywords = listOf(
        "महापरिनिर्वाण", "परिनिर्वाण", "पुण्यतिथी", "स्मृतीदिन", "स्मृतिदिन",
        "हुतात्मा", "शहीद", "बलिदान", "आत्मार्पण", "संजीवन समाधी", "समाधी सोहळा", "निर्वाण दिन",
        "mahaparinirvan", "parinirvan", "punyatithi", "smrutidin", "martyr", "shaheed", "samadhi", "memorial"
    )

    // राष्ट्रीय व गौरव दिन कीवर्ड्स
    private val nationalKeywords = listOf(
        "स्वातंत्र्य दिन", "प्रजासत्ताक दिन", "संविधान दिन", "महाराष्ट्र दिन",
        "बालदिन", "शिक्षक दिन", "क्रांती दिन",
        "independence day", "republic day", "constitution day", "maharashtra day",
        "children's day", "teachers' day"
    )

    // जयंती व जन्मदिन कीवर्ड्स
    private val jayantiKeywords = listOf("जयंती", "जन्मदिन", "प्रकट दिन", "jayanti", "birthday", "prakat din")

    // सण म्हणून साजऱ्या केल्या जाणाऱ्या विशेष पौर्णिमा (यांच्या शुभेच्छा दिल्या जातात)
    private val celebratedPournimas = listOf(
        "कोजागरी", "त्रिपुरारी", "देवदिवाळी", "वटपौर्णिमा", "गुरुपौर्णिमा",
        "राखी", "नारळी", "बुद्ध", "हनुमान", "होळी", "धुलिवंदन",
        "kojagiri", "tripurari", "vat purnima", "guru purnima", "rakhi", "narali", "buddha", "hanuman", "holi"
    )

    /**
     * सण/उत्सव यादीतून असे घटक वगळणे ज्यांच्या शुभेच्छा दिल्या जात नाहीत:
     * १. अमावस्या (उदा. दर्श अमावस्या, साधी अमावस्या) - अमावस्येच्या शुभेच्छा दिल्या जात नाहीत
     * २. साधी पौर्णिमा (उदा. पौर्णिमा, पौष पौर्णिमा इ.) - फक्त विशेष सण पौर्णिमा ग्राह्य
     * ३. चंद्रोदय / खगोलीय नोंदी (उदा. चंद्रोदय ०८.५१, सूर्यग्रहण इ.)
     */
    fun filterGreetableFestivals(festivals: List<String>): List<String> {
        return festivals.map { it.trim() }.filter { isGreetableFestival(it) }
    }

    /**
     * एखादा इव्हेंट शुभेच्छा देण्याजोगा सण/उत्सव किंवा आदरांजली दिन आहे का?
     */
    fun isGreetableFestival(rawName: String): Boolean {
        val name = rawName.trim()
        if (name.isBlank()) return false

        // १. चंद्रोदय किंवा खगोलीय वेळ / विधी नोंदी वगळणे
        if (name.startsWith("चंद्रोदय") || name.startsWith("Moonrise", true) ||
            name.contains("चंद्र दर्शन") || name.contains("Moon Sighting", true) ||
            name.contains("सूर्यग्रहण") || name.contains("Solar Eclipse", true) ||
            name.contains("चंद्रग्रहण") || name.contains("Lunar Eclipse", true) ||
            name.contains("अभ्यंगस्नान") || name.contains("चातुर्मास समाप्ती") ||
            name.contains("चातुर्मास प्रारंभ") || name.contains("यमदीपदान")) {
            return false
        }

        // २. अमावस्या: हिंदू संस्कृतीत अमावस्येच्या शुभेच्छा दिल्या जात नाहीत.
        // मात्र जर "लक्ष्मीपूजन (दिवाळी अमावस्या)" असेल, तर मुख्य सण लक्ष्मीपूजन आहे तो ग्राह्य.
        val hasAmavasya = name.contains("अमावास्या") || name.contains("अमावस्या") || name.contains("amavasya", true)
        if (hasAmavasya) {
            val hasFestivalWithAmavasya = name.contains("लक्ष्मीपूजन") || name.contains("दिवाळी") ||
                name.contains("lakshmi", true) || name.contains("diwali", true)
            if (!hasFestivalWithAmavasya) {
                return false // दर्श अमावस्या, साधी अमावस्या, सोमवती अमावस्या इ. वगळणे
            }
        }

        // ३. साधी पौर्णिमा: साध्या पौर्णिमेच्या शुभेच्छा दिल्या जात नाहीत.
        // फक्त कोजागरी, त्रिपुरारी, वटपौर्णिमा, गुरुपौर्णिमा यांसारख्या सण पौर्णिमा ग्राह्य.
        val hasPournima = name.contains("पौर्णिमा") || name.contains("purnima", true) || name.contains("pournima", true)
        if (hasPournima) {
            val isCelebrated = celebratedPournimas.any { name.contains(it, ignoreCase = true) }
            if (!isCelebrated) {
                return false // साधी पौर्णिमा किंवा महिन्याची साधी पौर्णिमा वगळणे
            }
        }

        return true
    }

    /**
     * बॅनरवर दाखवण्यासाठी सणाचे नाव स्वच्छ करणे (उदा. "लक्ष्मीपूजन (दिवाळी अमावस्या)" -> "लक्ष्मीपूजन")
     */
    fun cleanFestivalNameForBanner(rawEventName: String): String {
        var clean = rawEventName.trim()
        if (clean.contains("लक्ष्मीपूजन") && (clean.contains("अमावस्या") || clean.contains("अमावास्या"))) {
            clean = "लक्ष्मीपूजन"
        } else if (clean.contains("lakshmi", true) && clean.contains("amavasya", true)) {
            clean = "Lakshmi Puja"
        }
        return clean
    }

    /**
     * इव्हेंटच्या नावावरून त्याचा प्रकार, आदरार्थी रचना आणि सुयोग्य मजकूर ठरवणे.
     */
    fun analyze(
        rawEventName: String,
        userSentimentOverride: EventSentimentType? = null,
        isEnglish: Boolean = LanguageManager.isEnglish()
    ): EventHonorificInfo {
        val cleanName = rawEventName.trim()

        // १. युझरचा ओव्हरराइड असेल तर त्यानुसार, अन्यथा आपोआप ओळखा
        val detectedSentiment = userSentimentOverride ?: detectSentiment(cleanName)

        return when (detectedSentiment) {
            EventSentimentType.TRIBUTE -> buildTributeInfo(cleanName, isEnglish)
            EventSentimentType.NATIONAL_DAY -> buildNationalDayInfo(cleanName, isEnglish)
            EventSentimentType.CELEBRATION -> buildCelebrationInfo(cleanName, isEnglish)
        }
    }

    /**
     * नावावरून आपोआप सेंटिमेंट ओळखणे
     */
    fun detectSentiment(cleanName: String): EventSentimentType {
        for (kw in tributeKeywords) {
            if (cleanName.contains(kw, ignoreCase = true)) {
                return EventSentimentType.TRIBUTE
            }
        }
        for (kw in nationalKeywords) {
            if (cleanName.contains(kw, ignoreCase = true)) {
                return EventSentimentType.NATIONAL_DAY
            }
        }
        return EventSentimentType.CELEBRATION
    }

    /**
     * १. आदरार्थी महापरिनिर्वाण / पुण्यतिथी / स्मृतीदिन रचना
     */
    private fun buildTributeInfo(cleanName: String, isEnglish: Boolean = false): EventHonorificInfo {
        val bgStart = 0xFF0F172AL // Deep Royal Navy Slate
        val bgEnd = 0xFF1E293BL
        if (isEnglish) {
            return EventHonorificInfo(
                sentimentType = EventSentimentType.TRIBUTE,
                mangalacharan = "॥ Humble Tribute & Respectful Homage ॥",
                bannerHeaderLine = "Humble tribute on the occasion of $cleanName",
                defaultGreetingText = "Remembering the noble legacy, ideals, and timeless inspiration on $cleanName with deepest respect and humble homage.",
                badgeLabel = "Humble Tribute",
                bgGradientStart = bgStart,
                bgGradientEnd = bgEnd
            )
        }
        val mangalacharan = "॥ पावन स्मृतीस शतशः प्रणाम ॥"
        val badge = "विनम्र अभिवादन"

        val (header, greeting) = when {
            cleanName.contains("महापरिनिर्वाण") -> {
                val person = extractPersonName(cleanName, listOf("महापरिनिर्वाण दिन", "महापरिनिर्वाण"))
                val h = if (person.isNotBlank()) "$person यांच्या महापरिनिर्वाण दिनानिमित्त विनम्र अभिवादन!" else "$cleanName निमित्त विनम्र अभिवादन!"
                val g = if (person.isNotBlank()) {
                    "$person यांच्या महापरिनिर्वाण दिनी त्यांच्या उत्तुंग विचारांना, कार्याला व त्यागाला कोटी कोटी प्रणाम आणि विनम्र अभिवादन!"
                } else {
                    "$cleanName निमित्त पावन स्मृतीस कोटी कोटी प्रणाम व विनम्र अभिवादन!"
                }
                h to g
            }
            cleanName.contains("पुण्यतिथी") -> {
                val person = extractPersonName(cleanName, listOf("पुण्यतिथी"))
                val h = if (person.isNotBlank()) "$person यांच्या पुण्यतिथीनिमित्त विनम्र अभिवादन!" else "$cleanName निमित्त विनम्र अभिवादन!"
                val g = if (person.isNotBlank()) {
                    "$person यांच्या पुण्यतिथीनिमित्त त्यांच्या महान कार्याला त्रिवार वंदन व विनम्र अभिवादन!"
                } else {
                    "$cleanName निमित्त पावन स्मृतीस शतशः प्रणाम!"
                }
                h to g
            }
            cleanName.contains("स्मृतीदिन") || cleanName.contains("स्मृतिदिन") -> {
                val person = extractPersonName(cleanName, listOf("स्मृतीदिन", "स्मृतिदिन"))
                val h = if (person.isNotBlank()) "$person यांच्या स्मृतीदिनानिमित्त विनम्र अभिवादन!" else "$cleanName निमित्त विनम्र अभिवादन!"
                val g = if (person.isNotBlank()) {
                    "$person यांच्या पावन स्मृतीस विनम्र आदरांजली व कोटी कोटी प्रणाम!"
                } else {
                    "$cleanName निमित्त विनम्र अभिवादन!"
                }
                h to g
            }
            cleanName.contains("हुतात्मा") || cleanName.contains("शहीद") || cleanName.contains("बलिदान") -> {
                val h = "$cleanName निमित्त विनम्र अभिवादन!"
                val g = "मातृभूमीच्या रक्षणासाठी सर्वोच्च बलिदान देणाऱ्या सर्व अमर हुतात्म्यांना व शहिदांना कोटी कोटी प्रणाम व विनम्र अभिवादन!"
                h to g
            }
            cleanName.contains("समाधी") -> {
                val person = extractPersonName(cleanName, listOf("संजीवन समाधी सोहळा", "समाधी सोहळा", "समाधी"))
                val h = if (person.isNotBlank()) "$person यांच्या संजीवन समाधी सोहळ्यास विनम्र वंदन!" else "$cleanName निमित्त विनम्र अभिवादन!"
                val g = "पावन संजीवन समाधी सोहळ्यानिमित्त चरणी कोटी कोटी वंदन व शतशः प्रणाम!"
                h to g
            }
            else -> {
                val h = "$cleanName निमित्त विनम्र अभिवादन!"
                val g = "$cleanName निमित्त त्यांच्या पावन स्मृतीस त्रिवार वंदन व विनम्र आदरांजली!"
                h to g
            }
        }

        return EventHonorificInfo(
            sentimentType = EventSentimentType.TRIBUTE,
            mangalacharan = mangalacharan,
            bannerHeaderLine = header,
            defaultGreetingText = greeting,
            badgeLabel = badge,
            bgGradientStart = bgStart,
            bgGradientEnd = bgEnd
        )
    }

    /**
     * २. राष्ट्रीय व इतर गौरव दिन रचना
     */
    private fun buildNationalDayInfo(cleanName: String, isEnglish: Boolean = false): EventHonorificInfo {
        val bgStart = 0xFF1E3A8AL // Royal Saffron Navy
        val bgEnd = 0xFF172554L
        if (isEnglish) {
            val mangalacharan = if (cleanName.contains("Maharashtra", true)) "॥ Jai Maharashtra ॥" else "॥ Jai Hind • Vande Mataram ॥"
            return EventHonorificInfo(
                sentimentType = EventSentimentType.NATIONAL_DAY,
                mangalacharan = mangalacharan,
                bannerHeaderLine = "Warm Wishes on $cleanName!",
                defaultGreetingText = "Wishing you and your family a proud and joyous $cleanName! May our nation continue to prosper and shine.",
                badgeLabel = "Best Wishes",
                bgGradientStart = bgStart,
                bgGradientEnd = bgEnd
            )
        }
        val mangalacharan = if (cleanName.contains("महाराष्ट्र")) "॥ जय जय महाराष्ट्र माझा ॥" else "॥ जय हिंद • वंदे मातरम् ॥"
        val badge = "हार्दिक शुभेच्छा"

        val header = "$cleanName निमित्त हार्दिक शुभेच्छा!"
        val greeting = "$cleanName निमित्त आपणास व आपल्या परिवारास मनःपूर्वक शुभेच्छा! आपला देश व राज्य अखंड प्रगतीपथावर राहो, हीच सदिच्छा."

        return EventHonorificInfo(
            sentimentType = EventSentimentType.NATIONAL_DAY,
            mangalacharan = mangalacharan,
            bannerHeaderLine = header,
            defaultGreetingText = greeting,
            badgeLabel = badge,
            bgGradientStart = bgStart,
            bgGradientEnd = bgEnd
        )
    }

    /**
     * ३. सण, उत्सव व महापुरुषांची जयंती रचना
     */
    private fun buildCelebrationInfo(cleanName: String, isEnglish: Boolean = false): EventHonorificInfo {
        val bannerName = cleanFestivalNameForBanner(cleanName)
        val isJayanti = jayantiKeywords.any { bannerName.contains(it, ignoreCase = true) }
        val bgStart = 0xFF800000L // Deep Crimson Maroon
        val bgEnd = 0xFF4A0000L

        if (isEnglish) {
            val mangalacharan = when {
                bannerName.contains("Shiv", true) -> "॥ Jai Bhavani • Jai Shivaji ॥"
                bannerName.contains("Ganesh", true) || bannerName.contains("Chaturthi", true) -> "॥ Ganpati Bappa Morya ॥"
                bannerName.contains("Ram", true) -> "॥ Jai Shri Ram ॥"
                bannerName.contains("Krishna", true) || bannerName.contains("Janmashtami", true) -> "॥ Jai Shri Krishna ॥"
                bannerName.contains("Ekadashi", true) || bannerName.contains("Vitthal", true) -> "॥ Jai Hari Vitthal ॥"
                bannerName.contains("Datta", true) -> "॥ Shri Gurudev Datta ॥"
                bannerName.contains("Navratri", true) || bannerName.contains("Devi", true) -> "॥ Jai Mata Di ॥"
                else -> "॥ Shri Ganeshaya Namah ॥"
            }
            return EventHonorificInfo(
                sentimentType = EventSentimentType.CELEBRATION,
                mangalacharan = mangalacharan,
                bannerHeaderLine = "Happy $bannerName!",
                defaultGreetingText = "Wishing you and your family happiness, peace, prosperity, and good health on this auspicious occasion of $bannerName!",
                badgeLabel = if (isJayanti) "Jayanti Wishes" else "Best Wishes",
                bgGradientStart = bgStart,
                bgGradientEnd = bgEnd
            )
        }

        val mangalacharan = when {
            bannerName.contains("शिव") || bannerName.contains("शिवाजी") -> "॥ जय भवानी • जय शिवाजी ॥"
            bannerName.contains("गणेश") || bannerName.contains("चतुर्थी") || bannerName.contains("गणपती") -> "॥ गणपती बाप्पा मोरया ॥"
            bannerName.contains("राम") -> "॥ जय श्री राम ॥"
            bannerName.contains("कृष्ण") || bannerName.contains("गोकुळ") -> "॥ जय श्री कृष्ण ॥"
            bannerName.contains("विठ्ठल") || bannerName.contains("एकादशी") || bannerName.contains("पंढरपूर") -> "॥ जय हरी विठ्ठल ॥"
            bannerName.contains("दत्त") || bannerName.contains("दत्तात्रेय") -> "॥ श्री गुरुदेव दत्त ॥"
            bannerName.contains("देवी") || bannerName.contains("नवरात्र") || bannerName.contains("भवानी") -> "॥ उदो बोला उदो अंबेचा ॥"
            else -> "॥ श्री गणेशाय नमः ॥"
        }

        val badge = if (isJayanti) "जयंती शुभेच्छा" else "हार्दिक शुभेच्छा"

        val (header, greeting) = if (isJayanti) {
            val person = extractPersonName(bannerName, listOf("जयंती", "जन्मदिन", "प्रकट दिन"))
            val h = if (person.isNotBlank()) "$person यांच्या जयंतीनिमित्त हार्दिक शुभेच्छा!" else "$bannerName निमित्त हार्दिक शुभेच्छा!"
            val g = if (person.isNotBlank()) {
                "$person यांच्या जयंतीनिमित्त आपणास व आपल्या संपूर्ण परिवारास मनःपूर्वक हार्दिक शुभेच्छा!"
            } else {
                "$bannerName निमित्त आपणास व आपल्या परिवारास सुख, समाधान व उत्तम आरोग्य लाभो, हीच प्रार्थना!"
            }
            h to g
        } else {
            val h = "$bannerName च्या हार्दिक मनःपूर्वक शुभेच्छा!"
            val g = "या मंगल दिनी आपणास व आपल्या परिवारास सुख, समाधान, समृद्धी आणि उत्तम आरोग्य लाभो, हीच ईश्वरचरणी प्रार्थना!"
            h to g
        }

        return EventHonorificInfo(
            sentimentType = EventSentimentType.CELEBRATION,
            mangalacharan = mangalacharan,
            bannerHeaderLine = header,
            defaultGreetingText = greeting,
            badgeLabel = badge,
            bgGradientStart = bgStart,
            bgGradientEnd = bgEnd
        )
    }

    /**
     * इव्हेंटच्या नावातून व्यक्तीचे नाव स्वच्छ वेगळे करणे
     * उदा. "छत्रपती शिवाजी महाराज जयंती" -> "छत्रपती शिवाजी महाराज"
     * उदा. "भारतरत्न डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन" -> "भारतरत्न डॉ. बाबासाहेब आंबेडकर"
     */
    private fun extractPersonName(fullName: String, removeKeywords: List<String>): String {
        var result = fullName
        for (kw in removeKeywords) {
            result = result.replace(kw, "")
        }
        return result.replace("(", "").replace(")", "").trim()
    }
}
