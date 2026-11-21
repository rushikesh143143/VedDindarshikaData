package com.marathi.vedcalendar.util

import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import java.util.Locale

/**
 * वेद दिनदर्शिका - स्मार्ट सर्च इंजिन (Smart Festival & Voice Search Engine)
 * इंग्रजी (English / Hinglish), अस्सल मराठी आणि व्हॉइस सर्चचे संभाषण (Conversational Prompts) अचूकपणे हाताळते.
 * उदा. "diwali", "diwali kadhi aahe pudhchi", "पुढची एकादशी कधी आहे", "ganpati" इत्यादी.
 */
object FestivalSearchEngine {

    // १. बोलताना किंवा टाईप करताना वापरले जाणारे निरुपयोगी शब्द (Conversational Stopwords)
    private val stopWords = setOf(
        "कधी", "आहे", "आहेत", "येईल", "येते", "येणार", "पाहिजे", "दाखवा", "सांगा", "सांग",
        "कोणता", "कोणती", "कोणते", "काय", "तारीख", "तारखेला", "वार", "दिवस", "महिना", "सांगशील",
        "kadhi", "aahe", "ahet", "yeil", "yete", "yenar", "sanga", "sang", "kiti", "tarikh",
        "tarikhela", "var", "divas", "when", "is", "which", "what", "date", "day", "tell",
        "me", "show", "in", "on", "the", "for", "of", "about"
    )

    // २. "पुढील / आगामी" दर्शवणारे शब्द (Upcoming Query Keywords)
    private val upcomingWords = setOf(
        "पुढची", "पुढचा", "पुढचे", "पुढील", "येणारी", "येणारा", "येणारे", "आगामी", "नजीकची", "नजीकचा",
        "pudhchi", "pudhcha", "pudhche", "pudhil", "pudhe", "yenari", "yenara", "aagami", "next", "upcoming"
    )

    // ३. "आज" दर्शवणारे शब्द
    private val todayWords = setOf("आज", "aaj", "today")

    // ४. इंग्रजी / हिंग्लिश ते मराठी सण व पंचांग मॅपिंग (English to Marathi Keyword Synonyms)
    private val englishToMarathiMap = mapOf(
        // दिवाळी
        "diwali" to listOf("दिवाळी", "दीपावली", "लक्ष्मीपूजन", "नरक चतुर्दशी", "पाडवा", "भाऊबीज", "धनत्रयोदशी", "धनतेरस"),
        "deepawali" to listOf("दिवाळी", "दीपावली", "लक्ष्मीपूजन"),
        "deepavali" to listOf("दिवाळी", "दीपावली", "लक्ष्मीपूजन"),
        "bhaubeej" to listOf("भाऊबीज", "यमद्वितीया"),
        "bhaubij" to listOf("भाऊबीज", "यमद्वितीया"),
        "dhanteras" to listOf("धनत्रयोदशी", "धनतेरस"),
        "dhantrayodashi" to listOf("धनत्रयोदशी", "धनतेरस"),
        "padwa" to listOf("पाडवा", "बलिप्रतिपदा", "गुढीपाडवा"),
        "balipratipada" to listOf("बलिप्रतिपदा", "दिवाळी पाडवा"),
        "lakshmi pujan" to listOf("लक्ष्मीपूजन", "लक्ष्मी"),
        "laxmi pujan" to listOf("लक्ष्मीपूजन", "लक्ष्मी"),
        "narak chaturdashi" to listOf("नरक चतुर्दशी"),

        // गणपती / गणेशोत्सव
        "ganpati" to listOf("गणपती", "गणेश", "अंगारकी", "संकष्टी", "विनायक"),
        "ganesh" to listOf("गणेश", "गणपती", "विनायक", "अंगारकी", "संकष्टी"),
        "ganesha" to listOf("गणेश", "गणपती"),
        "ganeshotsav" to listOf("गणेशोत्सव", "गणपती", "गणेश"),
        "chaturthi" to listOf("चतुर्थी", "संकष्टी", "विनायक"),
        "sankashti" to listOf("संकष्टी", "अंगारकी", "चतुर्थी"),
        "sankashthi" to listOf("संकष्टी", "चतुर्थी"),
        "sankast" to listOf("संकष्टी"),
        "angarki" to listOf("अंगारकी", "संकष्टी"),
        "angarki chaturthi" to listOf("अंगारकी"),
        "vinayak" to listOf("विनायक", "चतुर्थी"),
        "anant chaturdashi" to listOf("अनंत चतुर्दशी"),
        "visarjan" to listOf("अनंत चतुर्दशी", "विसर्जन"),

        // एकादशी
        "ekadashi" to listOf("एकादशी"),
        "ekadasi" to listOf("एकादशी"),
        "ashadhi" to listOf("आषाढी", "शयानी", "एकादशी"),
        "kartiki" to listOf("कार्तिकी", "प्रबोधिनी", "एकादशी"),
        "prabodhini" to listOf("प्रबोधिनी", "एकादशी"),
        "shayani" to listOf("शयानी", "आषाढी", "एकादशी"),
        "mokshada" to listOf("मोक्षदा एकादशी"),
        "nirjala" to listOf("निर्जला एकादशी"),
        "rama" to listOf("रमा एकादशी"),

        // पौर्णिमा व अमावस्या
        "purnima" to listOf("पौर्णिमा"),
        "pournima" to listOf("पौर्णिमा"),
        "poonam" to listOf("पौर्णिमा"),
        "amavasya" to listOf("अमावास्या", "अमावस्या"),
        "amavas" to listOf("अमावास्या", "अमावस्या"),
        "somvati" to listOf("सोमवती अमावास्या"),
        "tripurari" to listOf("त्रिपुरारी पौर्णिमा"),
        "guru purnima" to listOf("गुरु पौर्णिमा", "व्यास पौर्णिमा"),
        "vat purnima" to listOf("वटपौर्णिमा", "वट पौर्णिमा"),
        "narali purnima" to listOf("नारळी पौर्णिमा"),
        "kojagiri" to listOf("कोजागिरी पौर्णिमा", "कोजागरी"),
        "kojagari" to listOf("कोजागिरी", "कोजागरी"),
        "buddha purnima" to listOf("बुद्ध पौर्णिमा"),

        // होळी, रंगपंचमी
        "holi" to listOf("होळी", "धुलिवंदन", "रंगपंचमी", "होलिका दहन"),
        "dhulivandan" to listOf("धुलिवंदन"),
        "rangpanchami" to listOf("रंगपंचमी"),
        "shimga" to listOf("होळी", "शिमगा"),

        // गुढी पाडवा
        "gudi padwa" to listOf("गुढीपाडवा", "गुढी पाडवा"),
        "gudipadwa" to listOf("गुढीपाडवा"),
        "new year" to listOf("गुढीपाडवा", "नवीन वर्ष", "नूतन वर्ष"),

        // नवरात्र व दसरा
        "navratri" to listOf("नवरात्र", "नवरात्री", "घटस्थापना"),
        "navratra" to listOf("नवरात्र", "घटस्थापना"),
        "ghatasthapana" to listOf("घटस्थापना"),
        "dasara" to listOf("दसरा", "विजयादशमी"),
        "dussehra" to listOf("दसरा", "विजयादशमी"),
        "vijayadashami" to listOf("विजयादशमी", "दसरा"),

        // महाशिवरात्री
        "shivratri" to listOf("महाशिवरात्री", "शिवरात्र"),
        "mahashivratri" to listOf("महाशिवरात्री"),
        "shivaratri" to listOf("महाशिवरात्री"),

        // मकर संक्रांत
        "sankranti" to listOf("मकर संक्रांत", "संक्रांत", "भोग"),
        "makar sankranti" to listOf("मकर संक्रांत"),
        "bhogi" to listOf("भोगी"),

        // श्रीकृष्ण, राम, हनुमान
        "janmashtami" to listOf("गोकुळाष्टमी", "श्रीकृष्ण जयंती", "जन्माष्टमी"),
        "gokulashtami" to listOf("गोकुळाष्टमी"),
        "dahi handi" to listOf("दहीहंडी", "गोकुळाष्टमी"),
        "dahihandi" to listOf("दहीहंडी"),
        "ram navami" to listOf("राम नवमी", "श्रीराम नवमी"),
        "ramnavami" to listOf("राम नवमी"),
        "hanuman jayanti" to listOf("हनुमान जयंती"),

        // रक्षाबंधन, नागपंचमी
        "raksha bandhan" to listOf("रक्षाबंधन", "राखी पौर्णिमा"),
        "rakhi" to listOf("रक्षाबंधन", "राखी"),
        "nag panchami" to listOf("नागपंचमी", "नाग पंचमी"),
        "nagpanchami" to listOf("नागपंचमी"),
        "tulsi vivah" to listOf("तुळशी विवाह", "तुलसीविवाह"),

        // महापुरुष व राष्ट्रीय दिवस
        "shivaji maharaj" to listOf("छत्रपती शिवाजी महाराज जयंती", "शिवजयंती"),
        "shiv jayanti" to listOf("शिवजयंती", "छत्रपती शिवाजी महाराज जयंती"),
        "shivjayanti" to listOf("शिवजयंती"),
        "ambedkar" to listOf("डॉ. आंबेडकर जयंती", "डॉ. बाबासाहेब आंबेडकर"),
        "ambedkar jayanti" to listOf("डॉ. आंबेडकर जयंती"),
        "bhim jayanti" to listOf("डॉ. आंबेडकर जयंती"),
        "mahatma phule" to listOf("महात्मा जोतीराव फुले जयंती"),
        "gandhi jayanti" to listOf("महात्मा गांधी जयंती"),
        "independence day" to listOf("स्वातंत्र्य दिन"),
        "swatantrya din" to listOf("स्वातंत्र्य दिन"),
        "republic day" to listOf("प्रजासत्ताक दिन"),
        "prajasattak din" to listOf("प्रजासत्ताक दिन"),
        "maharashtra day" to listOf("महाराष्ट्र दिन"),
        "kamgar din" to listOf("कामगार दिन", "महाराष्ट्र दिन"),
        "eid" to listOf("रमझान ईद", "ईद", "बकरीद", "मोहरम"),
        "ramzan" to listOf("रमझान ईद", "ईद"),
        "bakrid" to listOf("बकरीद"),
        "christmas" to listOf("नाताळ", "ख्रिसमस"),
        "natal" to listOf("नाताळ"),
        "mahavir jayanti" to listOf("महावीर जयंती"),

        // सुट्टी / शुभ दिवस
        "holiday" to listOf("सुट्टी", "शासकीय"),
        "holidays" to listOf("सुट्टी", "शासकीय"),
        "sutti" to listOf("सुट्टी"),
        "chhutti" to listOf("सुट्टी"),
        "shubh" to listOf("शुभ दिवस"),
        "shubh divas" to listOf("शुभ दिवस"),
        "muhurta" to listOf("विवाह", "मुहूर्त")
    )

    /**
     * इनपुट क्वेरी विश्लेषित करून सर्व दिवसांमधून सुसंगत दिवस फिल्टर करणे
     */
    fun searchDays(
        rawQuery: String,
        allDays: List<CalendarDay>,
        todayDateStr: String
    ): List<CalendarDay> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            return allDays.filter { it.safeFestivals.isNotEmpty() || it.isHoliday }
        }

        // विरामचिन्हे काढून स्वच्छ करणे
        val cleanInput = trimmed.replace(Regex("""[?,!."'-/\\()]"""), " ")
            .trim()
            .lowercase(Locale.ROOT)

        val words = cleanInput.split(Regex("""\s+""")).filter { it.isNotBlank() }

        // १. "आज" चा शोध
        val isTodayQuery = words.any { it in todayWords }
        if (isTodayQuery && todayDateStr.isNotBlank()) {
            val todayMatches = allDays.filter { it.date == todayDateStr }
            if (todayMatches.isNotEmpty()) return todayMatches
        }

        // २. "पुढील / आगामी" शोध आहे का तपासणे
        val isUpcomingQuery = words.any { it in upcomingWords }

        // ३. स्टॉपवर्ड्स वगळून मुख्य शोध संज्ञा (Meaningful Keywords) काढणे
        val coreWords = words.filter { it !in stopWords && it !in upcomingWords }

        // ४. शोधायचे सर्व मराठी व इंग्रजी समानार्थी शब्द गोळा करणे
        val searchTargets = mutableSetOf<String>()

        // संपूर्ण इनपुट वाक्यांश मॅपमध्ये आहे का तपासणे (उदा. "gudi padwa", "makar sankranti")
        for ((phrase, marathiKeywords) in englishToMarathiMap) {
            if (cleanInput.contains(phrase)) {
                searchTargets.addAll(marathiKeywords)
            }
        }

        // प्रत्येक शब्दासाठी मॅपिंग तपासणे
        for (w in coreWords) {
            searchTargets.add(w)
            englishToMarathiMap[w]?.let { searchTargets.addAll(it) }
        }

        // जर युझरने फक्त "पुढचा सण कधी आहे" असा प्रश्न विचारला असेल (ज्यात सणाचे नाव नाही)
        if (searchTargets.isEmpty()) {
            return if (isUpcomingQuery && todayDateStr.isNotBlank()) {
                allDays.filter { it.safeFestivals.isNotEmpty() && it.date >= todayDateStr }
            } else {
                allDays.filter { it.safeFestivals.isNotEmpty() || it.isHoliday }
            }
        }

        // ५. दिवस जुळवणे (Matching)
        val matchedDays = allDays.filter { day ->
            val festivals = day.safeFestivals
            val tithi = day.tithi ?: ""
            val marathiMonth = day.marathiMonth ?: ""
            val dayNumberStr = day.day.toString()
            val dayMarathi = day.dayMarathi

            // सणांमध्ये शोध
            val festivalMatch = festivals.any { fest ->
                val lowerFest = fest.lowercase(Locale.ROOT)
                searchTargets.any { target -> lowerFest.contains(target.lowercase(Locale.ROOT)) }
            }

            // तिथी किंवा महिन्यात शोध
            val tithiMatch = searchTargets.any { target ->
                tithi.contains(target, ignoreCase = true) || marathiMonth.contains(target, ignoreCase = true)
            }

            // तारीख आकड्यात शोध (उदा. "15" किंवा "१५")
            val dateNumberMatch = searchTargets.any { target ->
                target == dayNumberStr || target == dayMarathi
            }

            // सुट्टी किंवा शुभ दिवस शोध
            val holidayMatch = day.isHoliday && searchTargets.any { it in listOf("सुट्टी", "शासकीय", "holiday", "holidays", "sutti", "chhutti") }
            val shubhMatch = day.isShubhDiwas && searchTargets.any { it in listOf("शुभ", "शुभ दिवस", "shubh") }

            festivalMatch || tithiMatch || dateNumberMatch || holidayMatch || shubhMatch
        }

        // ६. सॉर्टिंग (Sorting): जर "पुढील / आगामी" असेल तर आजपासून पुढील दिवस प्रथम दर्शवणे
        return if (isUpcomingQuery && todayDateStr.isNotBlank()) {
            val (upcoming, past) = matchedDays.partition { it.date >= todayDateStr }
            upcoming.sortedBy { it.date } + past.sortedBy { it.date }
        } else {
            matchedDays.sortedBy { it.date }
        }
    }
}
