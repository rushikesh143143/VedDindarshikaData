package com.marathi.vedcalendar.util

import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.model.toMarathiDigits
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.min

/**
 * वेद दिनदर्शिका - ऑफलाइन एआय / स्मार्ट सर्च इंजिन
 * १) स्मार्ट उत्तर कार्ड + मराठी उच्चार (Smart Answer Summary)
 * २) नैसर्गिक भाषा तारीख / महिना / वार / वर्ष पार्सिंग (Natural Language Temporal Parsing)
 * ३) स्पेलिंग व ध्वनी-आधारित दुरुस्ती (Phonetic + Damerau-Levenshtein Fuzzy Matching)
 * ४) अर्थपूर्ण / उद्देश व देवता-आधारित शोध (Semantic Intent & Deity Search)
 */
object FestivalSearchEngine {

    private val fullMarathiMonths = listOf(
        "जानेवारी", "फेब्रुवारी", "मार्च", "एप्रिल", "मे", "जून",
        "जुलै", "ऑगस्ट", "सप्टेंबर", "ऑक्टोबर", "नोव्हेंबर", "डिसेंबर"
    )

    // १. बोलताना किंवा टाईप करताना वापरले जाणारे संभाषणात्मक व व्याकरणिक शब्द
    private val stopWords = setOf(
        "कधी", "आहे", "आहेत", "येईल", "येते", "येणार", "पाहिजे", "दाखवा", "सांगा", "सांग",
        "कोणता", "कोणती", "कोणते", "कोणत्या", "काय", "तारीख", "तारखेला", "वार", "दिवस",
        "महिना", "महिन्यात", "महिन्यातले", "महिन्यातील", "महिन्याचे", "महिन्याची",
        "मधल्या", "मधील", "मध्ये", "मधले", "मधली", "वर्षी", "वर्ष", "या", "ह्या", "चालू",
        "सण", "उत्सव", "सणवार", "फेस्टिव्हल", "सांगशील", "माहिती", "द्या",
        "kadhi", "aahe", "ahet", "yeil", "yete", "yenar", "sanga", "sang", "kiti", "tarikh",
        "tarikhela", "var", "divas", "madhe", "madhlya", "madhil", "mahinyat", "mahinyatle",
        "varshi", "san", "festival", "festivals", "when", "is", "are", "which", "what",
        "date", "day", "tell", "me", "show", "in", "on", "the", "for", "of", "about", "this"
    )

    // २. "पुढील / आगामी" दर्शवणारे शब्द
    private val upcomingWords = setOf(
        "पुढची", "पुढचा", "पुढचे", "पुढच्या", "पुढील", "येणारी", "येणारा", "येणारे", "येणाऱ्या",
        "आगामी", "नजीकची", "नजीकचा",
        "pudhchi", "pudhcha", "pudhche", "pudhchya", "pudhil", "pudhe", "yenari", "yenara",
        "aagami", "next", "upcoming"
    )

    private val todayWords = setOf("आज", "आजचा", "आजचे", "आजची", "aaj", "today")
    private val tomorrowWords = setOf("उद्या", "उद्याचा", "उद्याचे", "उद्याची", "udya", "tomorrow")
    private val dayAfterTomorrowWords = setOf("परवा", "परवाचा", "परवाचे", "परवाची", "parva", "parwa")

    // ३. इंग्रजी महिना व संक्षेप ते महिना क्रमांक (1..12)
    private val monthKeywordToNumber = mapOf(
        "जानेवारी" to 1, "january" to 1, "jan" to 1,
        "फेब्रुवारी" to 2, "february" to 2, "feb" to 2,
        "मार्च" to 3, "march" to 3, "mar" to 3,
        "एप्रिल" to 4, "april" to 4, "apr" to 4,
        "मे" to 5, "may" to 5,
        "जून" to 6, "june" to 6, "jun" to 6,
        "जुलै" to 7, "july" to 7, "jul" to 7,
        "ऑगस्ट" to 8, "august" to 8, "aug" to 8,
        "सप्टेंबर" to 9, "september" to 9, "sep" to 9, "sept" to 9,
        "ऑक्टोबर" to 10, "october" to 10, "oct" to 10,
        "नोव्हेंबर" to 11, "november" to 11, "nov" to 11,
        "डिसेंबर" to 12, "december" to 12, "dec" to 12
    )

    private val marathiMonthPrefixes = listOf(
        "जानेवारी" to 1,
        "फेब्रुवारी" to 2,
        "मार्च" to 3,
        "एप्रिल" to 4,
        "मेमध्य" to 5,
        "मेमधी" to 5,
        "जून" to 6,
        "जुलै" to 7,
        "ऑगस्ट" to 8,
        "सप्टेंबर" to 9,
        "ऑक्टोबर" to 10,
        "नोव्हेंबर" to 11,
        "डिसेंबर" to 12
    )

    // ४. आठवड्याचे वार ते dayOfWeekIndex (1 = रविवार .. 7 = शनिवार)
    private val weekdayPrefixes = listOf(
        "रविवार" to 1, "ravivar" to 1, "raviwar" to 1, "sunday" to 1,
        "सोमवार" to 2, "somvar" to 2, "somwar" to 2, "monday" to 2,
        "मंगळवार" to 3, "mangalvar" to 3, "mangalwar" to 3, "tuesday" to 3,
        "बुधवार" to 4, "budhvar" to 4, "budhwar" to 4, "wednesday" to 4,
        "गुरुवार" to 5, "guruvar" to 5, "guruwar" to 5, "thursday" to 5,
        "शुक्रवार" to 6, "shukravar" to 6, "shukrawar" to 6, "friday" to 6,
        "शनिवार" to 7, "shanivar" to 7, "shaniwar" to 7, "saturday" to 7
    )

    // ५. इंग्रजी / हिंग्लिश ते मराठी सण, देवता व उद्देश मॅपिंग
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
        "bappa" to listOf("गणेश", "गणपती", "संकष्टी", "अंगारकी"),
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
        "vatpournima" to listOf("वटपौर्णिमा", "वट पौर्णिमा"),
        "narali purnima" to listOf("नारळी पौर्णिमा"),
        "kojagiri" to listOf("कोजागिरी पौर्णिमा", "कोजागरी"),
        "kojagari" to listOf("कोजागिरी", "कोजागरी"),
        "buddha purnima" to listOf("बुद्ध पौर्णिमा"),

        // होळी, रंगपंचमी
        "holi" to listOf("होळी", "धुलिवंदन", "रंगपंचमी", "होलिका दहन"),
        "dhulivandan" to listOf("धुलिवंदन"),
        "rangpanchami" to listOf("रंगपंचमी"),
        "shimga" to listOf("होळी", "शिमगा"),

        // गुढी पाडवा व अक्षय्य तृतीया
        "gudi padwa" to listOf("गुढीपाडवा", "गुढी पाडवा"),
        "gudipadwa" to listOf("गुढीपाडवा"),
        "akshaya tritiya" to listOf("अक्षय्य तृतीया"),
        "akshay tritiya" to listOf("अक्षय्य तृतीया"),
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
        "sankranti" to listOf("मकर संक्रांत", "संक्रांत", "भोगी"),
        "makar sankranti" to listOf("मकर संक्रांत"),
        "bhogi" to listOf("भोगी"),

        // श्रीकृष्ण, राम, हनुमान, दत्त, विठ्ठल, देवी, खंडोबा
        "janmashtami" to listOf("गोकुळाष्टमी", "श्रीकृष्ण जयंती", "जन्माष्टमी"),
        "gokulashtami" to listOf("गोकुळाष्टमी"),
        "dahi handi" to listOf("दहीहंडी", "गोकुळाष्टमी"),
        "dahihandi" to listOf("दहीहंडी"),
        "ram navami" to listOf("राम नवमी", "श्रीराम नवमी"),
        "ramnavami" to listOf("राम नवमी"),
        "hanuman jayanti" to listOf("हनुमान जयंती"),
        "hanuman" to listOf("हनुमान जयंती", "मारुती"),
        "maruti" to listOf("हनुमान जयंती"),
        "krishna" to listOf("गोकुळाष्टमी", "दहीहंडी", "श्रीकृष्ण", "जन्माष्टमी"),
        "kanha" to listOf("गोकुळाष्टमी", "दहीहंडी"),
        "ram" to listOf("राम नवमी", "श्रीराम", "दसरा", "विजयादशमी"),
        "shriram" to listOf("राम नवमी", "श्रीराम"),
        "shankar" to listOf("महाशिवरात्री", "श्रावण", "प्रदोष", "शिवरात्र"),
        "mahadev" to listOf("महाशिवरात्री", "श्रावण", "प्रदोष", "शिवरात्र"),
        "shiva" to listOf("महाशिवरात्री", "शिवरात्र", "प्रदोष"),
        "vitthal" to listOf("आषाढी", "कार्तिकी", "एकादशी", "प्रबोधिनी", "शयानी"),
        "vithoba" to listOf("आषाढी", "कार्तिकी", "एकादशी"),
        "pandurang" to listOf("आषाढी", "कार्तिकी", "एकादशी"),
        "wari" to listOf("आषाढी", "कार्तिकी", "एकादशी"),
        "datta" to listOf("दत्त जयंती", "गुरु पौर्णिमा", "गुरुपुष्यामृत"),
        "dattatreya" to listOf("दत्त जयंती", "गुरु पौर्णिमा"),
        "datta jayanti" to listOf("दत्त जयंती"),
        "devi" to listOf("नवरात्र", "घटस्थापना", "दसरा", "विजयादशमी", "लक्ष्मीपूजन", "कोजागिरी", "महालक्ष्मी"),
        "durga" to listOf("नवरात्र", "घटस्थापना", "दुर्गाष्टमी", "विजयादशमी"),
        "mata" to listOf("नवरात्र", "घटस्थापना", "लक्ष्मीपूजन"),
        "laxmi" to listOf("लक्ष्मीपूजन", "महालक्ष्मी", "कोजागिरी"),
        "lakshmi" to listOf("लक्ष्मीपूजन", "महालक्ष्मी", "कोजागिरी"),
        "khandoba" to listOf("चंपाषष्ठी", "मार्तंड", "खंडोबा"),

        // रक्षाबंधन, नागपंचमी, इतर
        "raksha bandhan" to listOf("रक्षाबंधन", "राखी पौर्णिमा"),
        "rakhi" to listOf("रक्षाबंधन", "राखी"),
        "nag panchami" to listOf("नागपंचमी", "नाग पंचमी"),
        "nagpanchami" to listOf("नागपंचमी"),
        "tulsi vivah" to listOf("तुळशी विवाह", "तुलसीविवाह"),
        "hartalika" to listOf("हरतालिका"),
        "rishipanchami" to listOf("ऋषीपंचमी"),
        "champashashthi" to listOf("चंपाषष्ठी"),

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
        "jayanti" to listOf("जयंती"),

        // उद्देश / आशय-आधारित (Intent & Semantic Search)
        "upvas" to listOf("एकादशी", "संकष्टी", "अंगारकी", "महाशिवरात्री", "प्रदोष", "वटपौर्णिमा", "हरतालिका"),
        "upavas" to listOf("एकादशी", "संकष्टी", "अंगारकी", "महाशिवरात्री", "प्रदोष", "वटपौर्णिमा"),
        "vrat" to listOf("एकादशी", "संकष्टी", "प्रदोष", "वटपौर्णिमा", "हरतालिका", "व्रत"),
        "fast" to listOf("एकादशी", "संकष्टी", "महाशिवरात्री"),
        "fasting" to listOf("एकादशी", "संकष्टी", "महाशिवरात्री"),
        "gold" to listOf("धनत्रयोदशी", "धनतेरस", "अक्षय्य तृतीया", "गुढीपाडवा", "दसरा", "विजयादशमी", "गुरुपुष्यामृत"),
        "shopping" to listOf("धनत्रयोदशी", "अक्षय्य तृतीया", "गुढीपाडवा", "दसरा"),
        "sister" to listOf("रक्षाबंधन", "भाऊबीज", "राखी"),
        "brother" to listOf("रक्षाबंधन", "भाऊबीज", "राखी"),
        "vehicle" to listOf("दसरा", "विजयादशमी", "गुढीपाडवा", "अक्षय्य तृतीया"),
        "puja" to listOf("लक्ष्मीपूजन", "दसरा", "विजयादशमी", "गणेश", "घटस्थापना", "सत्यनारायण"),
        "holiday" to listOf("सुट्टी", "शासकीय"),
        "holidays" to listOf("सुट्टी", "शासकीय"),
        "sutti" to listOf("सुट्टी"),
        "chhutti" to listOf("सुट्टी"),
        "shubh" to listOf("शुभ दिवस"),
        "shubh divas" to listOf("शुभ दिवस"),
        "muhurta" to listOf("विवाह", "मुहूर्त")
    )

    // ६. मराठी आशय, उद्देश व देवता-आधारित समानार्थी शब्दकोश (Feature 4)
    private val semanticMarathiToMarathiMap = mapOf(
        // उपवास / व्रत
        "उपवास" to listOf("एकादशी", "संकष्टी", "अंगारकी", "महाशिवरात्री", "प्रदोष", "वटपौर्णिमा", "हरतालिका", "ऋषीपंचमी"),
        "उपास" to listOf("एकादशी", "संकष्टी", "अंगारकी", "महाशिवरात्री", "प्रदोष"),
        "व्रत" to listOf("एकादशी", "संकष्टी", "प्रदोष", "वटपौर्णिमा", "हरतालिका", "व्रत"),

        // सोने खरेदी / शुभ खरेदी
        "सोने खरेदी" to listOf("धनत्रयोदशी", "धनतेरस", "अक्षय्य तृतीया", "गुढीपाडवा", "दसरा", "विजयादशमी", "गुरुपुष्यामृत"),
        "सोने" to listOf("धनत्रयोदशी", "धनतेरस", "अक्षय्य तृतीया", "गुढीपाडवा", "दसरा", "विजयादशमी", "गुरुपुष्यामृत"),
        "खरेदी" to listOf("धनत्रयोदशी", "अक्षय्य तृतीया", "गुढीपाडवा", "दसरा", "दिवाळी पाडवा"),

        // बहीण-भाऊ
        "बहीण भाऊ" to listOf("रक्षाबंधन", "भाऊबीज", "राखी"),
        "बहीण" to listOf("रक्षाबंधन", "भाऊबीज", "राखी"),
        "भाऊ" to listOf("रक्षाबंधन", "भाऊबीज", "राखी"),

        // वाहन पूजा
        "वाहन पूजा" to listOf("दसरा", "विजयादशमी", "गुढीपाडवा", "अक्षय्य तृतीया", "विश्वकर्मा"),
        "वाहन" to listOf("दसरा", "विजयादशमी", "गुढीपाडवा", "अक्षय्य तृतीया"),
        "गाडी" to listOf("दसरा", "विजयादशमी", "गुढीपाडवा", "अक्षय्य तृतीया"),

        // प्रमुख सण व समानार्थी नावे (उदा. दिवाळी <-> दीपावली <-> लक्ष्मीपूजन, ल <-> ळ, होळी <-> शिमगा)
        "दिवाळी" to listOf("दिवाळी", "दीपावली", "लक्ष्मीपूजन", "नरक चतुर्दशी", "दिवाळी पाडवा", "दीपावली पाडवा", "बलिप्रतिपदा", "भाऊबीज", "धनत्रयोदशी", "धनतेरस"),
        "दीपावली" to listOf("दिवाळी", "दीपावली", "लक्ष्मीपूजन", "नरक चतुर्दशी", "दिवाळी पाडवा", "दीपावली पाडवा", "बलिप्रतिपदा", "भाऊबीज", "धनत्रयोदशी", "धनतेरस"),
        "लक्ष्मीपूजन" to listOf("लक्ष्मीपूजन", "दिवाळी", "दीपावली", "महालक्ष्मी"),
        "भाऊबीज" to listOf("भाऊबीज", "यमद्वितीया"),
        "धनत्रयोदशी" to listOf("धनत्रयोदशी", "धनतेरस"),
        "धनतेरस" to listOf("धनत्रयोदशी", "धनतेरस"),
        "होळी" to listOf("होळी", "शिमगा", "धुलिवंदन", "होलिका दहन", "रंगपंचमी"),
        "शिमगा" to listOf("होळी", "शिमगा", "धुलिवंदन", "रंगपंचमी"),
        "धुलिवंदन" to listOf("धुलिवंदन", "होळी", "रंगपंचमी"),
        "दसरा" to listOf("दसरा", "विजयादशमी"),
        "विजयादशमी" to listOf("दसरा", "विजयादशमी"),
        "नवरात्र" to listOf("नवरात्र", "नवरात्री", "घटस्थापना"),
        "नवरात्री" to listOf("नवरात्र", "नवरात्री", "घटस्थापना"),
        "घटस्थापना" to listOf("घटस्थापना", "नवरात्र"),
        "गुढीपाडवा" to listOf("गुढीपाडवा", "गुढी पाडवा"),
        "पाडवा" to listOf("गुढीपाडवा", "गुढी पाडवा", "बलिप्रतिपदा", "दिवाळी पाडवा", "दीपावली पाडवा"),
        "तुळशी" to listOf("तुळशी विवाह", "तुलसीविवाह", "तुळशी", "तुलसी"),
        "तुलसी" to listOf("तुळशी विवाह", "तुलसीविवाह", "तुळशी", "तुलसी"),
        "तुळशी विवाह" to listOf("तुळशी विवाह", "तुलसीविवाह"),
        "नारळी" to listOf("नारळी पौर्णिमा", "रक्षाबंधन"),
        "गोकुळाष्टमी" to listOf("गोकुळाष्टमी", "दहीहंडी", "श्रीकृष्ण जयंती", "जन्माष्टमी"),
        "जन्माष्टमी" to listOf("गोकुळाष्टमी", "दहीहंडी", "श्रीकृष्ण जयंती", "जन्माष्टमी"),
        "संक्रांत" to listOf("मकर संक्रांत", "संक्रांत", "भोगी"),
        "संक्रांती" to listOf("मकर संक्रांत", "संक्रांत", "भोगी"),
        "पौर्णिमा" to listOf("पौर्णिमा", "पूर्णिमा"),
        "पूर्णिमा" to listOf("पौर्णिमा", "पूर्णिमा"),
        "पूनम" to listOf("पौर्णिमा", "पूर्णिमा"),
        "अमावस्या" to listOf("अमावास्या", "अमावस्या"),
        "अमावास्या" to listOf("अमावास्या", "अमावस्या"),
        "गणपती" to listOf("गणपती", "गणेश", "अंगारकी", "संकष्टी", "विनायक"),
        "गणेश" to listOf("गणेश", "गणपती", "अंगारकी", "संकष्टी", "विनायक"),
        "महाशिवरात्री" to listOf("महाशिवरात्री", "शिवरात्र"),
        "शिवरात्र" to listOf("महाशिवरात्री", "शिवरात्र"),
        "शिवरात्री" to listOf("महाशिवरात्री", "शिवरात्र"),
        "नाताळ" to listOf("नाताळ", "ख्रिसमस"),
        "ख्रिसमस" to listOf("नाताळ", "ख्रिसमस"),
        "ईद" to listOf("रमझान ईद", "ईद", "बकरीद", "मोहरम"),

        // देवता
        "शंकर" to listOf("महाशिवरात्री", "शिवरात्र", "श्रावण", "प्रदोष"),
        "महादेव" to listOf("महाशिवरात्री", "शिवरात्र", "श्रावण", "प्रदोष"),
        "भोलेनाथ" to listOf("महाशिवरात्री", "शिवरात्र", "श्रावण"),
        "शिव" to listOf("महाशिवरात्री", "शिवरात्र", "प्रदोष"),
        "विठ्ठल" to listOf("आषाढी", "कार्तिकी", "एकादशी", "प्रबोधिनी", "शयानी"),
        "पांडुरंग" to listOf("आषाढी", "कार्तिकी", "एकादशी"),
        "विठोबा" to listOf("आषाढी", "कार्तिकी", "एकादशी"),
        "वारी" to listOf("आषाढी", "कार्तिकी", "एकादशी"),
        "पंढरपूर" to listOf("आषाढी", "कार्तिकी", "एकादशी"),
        "दत्त" to listOf("दत्त जयंती", "गुरु पौर्णिमा", "गुरुपुष्यामृत"),
        "दत्तात्रय" to listOf("दत्त जयंती", "गुरु पौर्णिमा"),
        "दत्तगुरु" to listOf("दत्त जयंती", "गुरु पौर्णिमा"),
        "देवी" to listOf("नवरात्र", "घटस्थापना", "दसरा", "विजयादशमी", "लक्ष्मीपूजन", "कोजागिरी", "महालक्ष्मी"),
        "अंबा" to listOf("नवरात्र", "घटस्थापना", "विजयादशमी"),
        "दुर्गा" to listOf("नवरात्र", "घटस्थापना", "दुर्गाष्टमी"),
        "लक्ष्मी" to listOf("लक्ष्मीपूजन", "महालक्ष्मी", "कोजागिरी"),
        "हनुमान" to listOf("हनुमान जयंती"),
        "मारुती" to listOf("हनुमान जयंती"),
        "कृष्ण" to listOf("गोकुळाष्टमी", "दहीहंडी", "श्रीकृष्ण", "जन्माष्टमी"),
        "कान्हा" to listOf("गोकुळाष्टमी", "दहीहंडी"),
        "गोपाल" to listOf("गोकुळाष्टमी", "दहीहंडी"),
        "राम" to listOf("राम नवमी", "श्रीराम", "दसरा", "विजयादशमी"),
        "श्रीराम" to listOf("राम नवमी", "श्रीराम"),
        "खंडोबा" to listOf("चंपाषष्ठी", "मार्तंड", "खंडोबा"),
        "मल्हारी" to listOf("चंपाषष्ठी", "मार्तंड"),
        "बाप्पा" to listOf("गणेश", "गणपती", "संकष्टी", "अंगारकी", "विनायक")
    )

    private val normalizedSemanticMarathiMap: Map<String, List<String>> by lazy {
        val map = linkedMapOf<String, MutableList<String>>()
        for ((key, values) in semanticMarathiToMarathiMap) {
            if (!key.contains(" ")) {
                val foldedKey = phoneticFoldMarathi(key.lowercase(Locale.ROOT))
                val bucket = map.getOrPut(foldedKey) { mutableListOf() }
                values.forEach { if (it !in bucket) bucket.add(it) }
            }
        }
        map
    }

    enum class SearchFilterType {
        UPCOMING,
        ALL,
        EKADASHI,
        SANKASHTI,
        POURNIMA,
        AMAVASYA,
        SHUBH_DIVAS
    }

    enum class RelativeDayKind {
        TODAY,
        TOMORROW,
        UPCOMING_DAYS,
        PAST
    }

    data class RelativeDayInfo(
        val kind: RelativeDayKind,
        val daysDiff: Int
    )

    data class SmartAnswerSummary(
        val headline: String,
        val subtext: String,
        val spokenText: String,
        val featuredDay: CalendarDay?
    )

    data class SearchAnalysisResult(
        val days: List<CalendarDay>,
        val highlightTargets: List<String>,
        val didYouMeanMarathi: String?,
        val smartAnswer: SmartAnswerSummary?
    )

    private data class TemporalConstraints(
        val targetExactDate: String? = null,
        val targetYear: Int? = null,
        val targetMonth: Int? = null,
        val targetDayOfWeekIndex: Int? = null,
        val isUpcomingHint: Boolean = false,
        val remainingWords: List<String> = emptyList(),
        val normalizedInputForPhrases: String = ""
    )

    private data class InternalSearchOutput(
        val days: List<CalendarDay>,
        val highlightTargets: List<String>,
        val didYouMeanMarathi: String?,
        val temporal: TemporalConstraints,
        val hadContentKeywords: Boolean
    )

    private fun utcDateFormat(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    private fun parseUtcCalendar(dateStr: String): Calendar? {
        if (dateStr.length < 10) return null
        return try {
            val parsed = utcDateFormat().parse(dateStr.substring(0, 10)) ?: return null
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                time = parsed
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun addDaysToDate(dateStr: String, deltaDays: Int): String? {
        val cal = parseUtcCalendar(dateStr) ?: return null
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return utcDateFormat().format(cal.time)
    }

    private fun addMonthsYearMonth(dateStr: String, deltaMonths: Int): Pair<Int, Int>? {
        val cal = parseUtcCalendar(dateStr) ?: return null
        cal.add(Calendar.MONTH, deltaMonths)
        return Pair(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    private fun extractCurrentYear(dateStr: String): Int? {
        if (dateStr.length < 4) return null
        return dateStr.substring(0, 4).toIntOrNull()
    }

    private fun marathiDigitsToAscii(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '०'..'९') {
                sb.append(('0'.code + (ch.code - '०'.code)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * दोन "yyyy-MM-dd" तारखांमधील दिवसांचा फरक मोजणे (API 24+ सुरक्षित)
     */
    fun computeRelativeDayInfo(dayDateStr: String, todayDateStr: String): RelativeDayInfo? {
        if (dayDateStr.length < 10 || todayDateStr.length < 10) return null
        return try {
            val sdf = utcDateFormat()
            val dayTime = sdf.parse(dayDateStr.substring(0, 10))?.time ?: return null
            val todayTime = sdf.parse(todayDateStr.substring(0, 10))?.time ?: return null
            val diffDays = ((dayTime - todayTime) / 86_400_000L).toInt()
            when {
                diffDays == 0 -> RelativeDayInfo(RelativeDayKind.TODAY, 0)
                diffDays == 1 -> RelativeDayInfo(RelativeDayKind.TOMORROW, 1)
                diffDays > 1 -> RelativeDayInfo(RelativeDayKind.UPCOMING_DAYS, diffDays)
                else -> RelativeDayInfo(RelativeDayKind.PAST, diffDays)
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * सण व विशेष दिवस आहेत का तपासणे
     */
    fun isFestivalOrEventDay(day: CalendarDay): Boolean {
        return day.safeFestivals.isNotEmpty() ||
            day.hasEkadashi ||
            day.hasChaturthi ||
            day.hasPurnima ||
            day.hasAmavasya ||
            day.isShubhDiwas
    }

    /**
     * नैसर्गिक भाषा क्वेरीमधून तारीख, महिना, वार व वर्ष काढणे (Feature 2)
     */
    private fun parseTemporalConstraints(rawCleanInput: String, todayDateStr: String): TemporalConstraints {
        var working = marathiDigitsToAscii(rawCleanInput)
        var targetExactDate: String? = null
        var targetYear: Int? = null
        var targetMonth: Int? = null
        var targetDayOfWeekIndex: Int? = null
        var isUpcomingHint = false

        // १. बहु-शब्द कालवाचक वाक्प्रचार तपासणे
        val nextMonthPhrases = listOf(
            "पुढच्या महिन्यातले", "पुढच्या महिन्यातील", "पुढच्या महिन्यात", "पुढच्या महिन्याचे",
            "पुढील महिन्यातले", "पुढील महिन्यातील", "पुढील महिन्यात", "पुढील महिन्याचे",
            "येणाऱ्या महिन्यात", "next month"
        )
        for (phrase in nextMonthPhrases) {
            if (working.contains(phrase)) {
                addMonthsYearMonth(todayDateStr, 1)?.let { (y, m) ->
                    targetYear = y
                    targetMonth = m
                }
                isUpcomingHint = true
                working = working.replace(phrase, " ")
            }
        }

        val thisMonthPhrases = listOf(
            "या महिन्यातले", "या महिन्यातील", "या महिन्यात", "या महिन्याचे", "या महिन्याची",
            "ह्या महिन्यातले", "ह्या महिन्यातील", "ह्या महिन्यात", "चालू महिन्यात", "this month"
        )
        for (phrase in thisMonthPhrases) {
            if (working.contains(phrase)) {
                addMonthsYearMonth(todayDateStr, 0)?.let { (y, m) ->
                    targetYear = y
                    targetMonth = m
                }
                working = working.replace(phrase, " ")
            }
        }

        val lastMonthPhrases = listOf("मागच्या महिन्यात", "मागील महिन्यात", "last month")
        for (phrase in lastMonthPhrases) {
            if (working.contains(phrase)) {
                addMonthsYearMonth(todayDateStr, -1)?.let { (y, m) ->
                    targetYear = y
                    targetMonth = m
                }
                working = working.replace(phrase, " ")
            }
        }

        val nextYearPhrases = listOf("पुढच्या वर्षी", "पुढील वर्षी", "next year")
        for (phrase in nextYearPhrases) {
            if (working.contains(phrase)) {
                extractCurrentYear(todayDateStr)?.let { targetYear = it + 1 }
                isUpcomingHint = true
                working = working.replace(phrase, " ")
            }
        }

        val thisYearPhrases = listOf("या वर्षी", "ह्या वर्षी", "चालू वर्षी", "this year")
        for (phrase in thisYearPhrases) {
            if (working.contains(phrase)) {
                extractCurrentYear(todayDateStr)?.let { targetYear = it }
                working = working.replace(phrase, " ")
            }
        }

        // २. शब्दांनुसार तपासणी (आज, उद्या, परवा, वर्ष, महिने, आठवड्याचे वार)
        val rawTokens = working.split(Regex("""\s+""")).filter { it.isNotBlank() }
        val keptTokens = mutableListOf<String>()

        for (token in rawTokens) {
            var consumed = false

            if (token in upcomingWords) {
                isUpcomingHint = true
                consumed = true
            }

            if (!consumed && token in todayWords && todayDateStr.isNotBlank()) {
                targetExactDate = todayDateStr
                consumed = true
            }

            if (!consumed && token in tomorrowWords && todayDateStr.isNotBlank()) {
                targetExactDate = addDaysToDate(todayDateStr, 1)
                consumed = true
            }

            if (!consumed && token in dayAfterTomorrowWords && todayDateStr.isNotBlank()) {
                targetExactDate = addDaysToDate(todayDateStr, 2)
                consumed = true
            }

            // ४-अंकी वर्ष (उदा. 2026 / 2027)
            if (!consumed && token.length == 4 && token.all { it in '0'..'9' }) {
                val yr = token.toIntOrNull()
                if (yr != null && yr in 2024..2035) {
                    targetYear = yr
                    consumed = true
                }
            }

            // अचूक महिना शब्द (जानेवारी..डिसेंबर / january..december / jan..dec)
            if (!consumed) {
                val exactMonth = monthKeywordToNumber[token]
                if (exactMonth != null) {
                    targetMonth = exactMonth
                    consumed = true
                }
            }

            // मराठी प्रत्यययुक्त महिने (उदा. "डिसेंबरमधल्या", "डिसेंबरमध्ये", "डिसेंबरचे")
            if (!consumed) {
                for ((prefix, monthNum) in marathiMonthPrefixes) {
                    if (token.startsWith(prefix) && token.length >= prefix.length) {
                        targetMonth = monthNum
                        consumed = true
                        break
                    }
                }
            }

            // आठवड्याचा वार (उदा. "रविवारी", "सोमवार", "sunday")
            if (!consumed) {
                for ((prefix, weekdayIdx) in weekdayPrefixes) {
                    if (token == prefix || (prefix.length >= 4 && token.startsWith(prefix))) {
                        targetDayOfWeekIndex = weekdayIdx
                        consumed = true
                        break
                    }
                }
            }

            if (!consumed && token !in stopWords) {
                keptTokens.add(token)
            }
        }

        val normalizedForPhrases = keptTokens.joinToString(" ")
        return TemporalConstraints(
            targetExactDate = targetExactDate,
            targetYear = targetYear,
            targetMonth = targetMonth,
            targetDayOfWeekIndex = targetDayOfWeekIndex,
            isUpcomingHint = isUpcomingHint,
            remainingWords = keptTokens,
            normalizedInputForPhrases = normalizedForPhrases
        )
    }

    /**
     * इंग्रजी/हिंग्लिश ध्वनी-समानता सामान्यीकरण (Feature 3: Phonetic Folding)
     */
    private fun phoneticFoldLatin(input: String): String {
        val s = input.lowercase(Locale.ROOT)
            .replace("chh", "c")
            .replace("ch", "c")
            .replace("sh", "s")
            .replace("th", "t")
            .replace("dh", "d")
            .replace("bh", "b")
            .replace("kh", "k")
            .replace("gh", "g")
            .replace("ph", "f")
            .replace("jh", "j")
            .replace("ee", "i")
            .replace("ea", "i")
            .replace("oo", "u")
            .replace("aa", "a")
            .replace('w', 'v')
            .replace('z', 'j')
            .replace('q', 'k')
        // लगतची सारखी अक्षरे एकच करणे (उदा. "holli" -> "holi", "dussehra" -> "dusera")
        val sb = StringBuilder(s.length)
        var prev: Char? = null
        for (ch in s) {
            if (ch != prev) {
                sb.append(ch)
                prev = ch
            }
        }
        return sb.toString()
    }

    /**
     * मराठी अक्षर सौम्य सामान्यीकरण (ल/ळ, ण/न, श/ष/स, ह्रस्व-दीर्घ फरकासाठी)
     */
    private fun phoneticFoldMarathi(input: String): String {
        return input.lowercase(Locale.ROOT)
            .replace('ी', 'ि')
            .replace('ू', 'ु')
            .replace('ळ', 'ल')
            .replace('ण', 'न')
            .replace('ष', 'स')
            .replace('श', 'स')
            .replace('ॅ', 'े')
            .replace('ॉ', 'ो')
    }

    private fun foldMarathiCompact(input: String): String {
        return phoneticFoldMarathi(input)
            .replace("ं", "")
            .replace(Regex("""[\s\-/(),•]+"""), "")
    }

    /**
     * Damerau-Levenshtein संपादन अंतर (दोन शेजारील अक्षरांची अदलाबदल = अंतर १)
     */
    private fun damerauLevenshtein(a: String, b: String): Int {
        val n = a.length
        val m = b.length
        if (n == 0) return m
        if (m == 0) return n

        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in 0..n) dp[i][0] = i
        for (j in 0..m) dp[0][j] = j

        for (i in 1..n) {
            for (j in 1..m) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var best = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    best = min(best, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = best
            }
        }
        return dp[n][m]
    }

    private data class FuzzyMatchResult(
        val marathiTargets: List<String>,
        val displaySuggestion: String
    )

    private val fuzzyLatinCandidates: List<Triple<String, String, List<String>>> by lazy {
        englishToMarathiMap.entries.map { (key, values) ->
            val compactKey = key.replace(" ", "")
            Triple(compactKey, phoneticFoldLatin(compactKey), values)
        }
    }

    /**
     * चुकीच्या स्पेलिंगसाठी जवळचा मराठी सण शोधणे (Feature 3)
     */
    private fun findFuzzySuggestionForWord(
        word: String,
        allDays: List<CalendarDay>
    ): FuzzyMatchResult? {
        if (word.isBlank()) return null

        // १. इंग्रजी / हिंग्लिश शब्द
        if (word.all { it in 'a'..'z' }) {
            if (word.length < 4) return null
            val foldedWord = phoneticFoldLatin(word)
            val maxAllowedDist = when {
                word.length <= 5 -> 1
                word.length <= 8 -> 2
                else -> 2
            }

            var bestCandidate: Triple<String, String, List<String>>? = null
            var bestFoldedDist = Int.MAX_VALUE
            var bestRawDist = Int.MAX_VALUE

            for (candidate in fuzzyLatinCandidates) {
                val (compactKey, foldedKey, _) = candidate
                if (abs(foldedKey.length - foldedWord.length) > 3) continue
                val fDist = damerauLevenshtein(foldedWord, foldedKey)
                if (fDist > maxAllowedDist) continue
                // लहान शब्दांमध्ये पहिले अक्षर समान असावे (जोपर्यंत अचूक ध्वनी मॅच नाही)
                if (fDist > 0 && word.length <= 6 && foldedWord.firstOrNull() != foldedKey.firstOrNull()) {
                    continue
                }
                val rDist = damerauLevenshtein(word, compactKey)
                if (fDist < bestFoldedDist || (fDist == bestFoldedDist && rDist < bestRawDist)) {
                    bestFoldedDist = fDist
                    bestRawDist = rDist
                    bestCandidate = candidate
                }
            }

            if (bestCandidate != null) {
                val targets = bestCandidate.third
                return FuzzyMatchResult(
                    marathiTargets = targets,
                    displaySuggestion = targets.first()
                )
            }
            return null
        }

        // २. मराठी देवनागरी शब्द (उदा. "दिवाळि", "एकादशि", "गणपत्ती")
        if (word.length < 3) return null
        val foldedMarathiWord = phoneticFoldMarathi(word)
        val marathiCandidates = linkedSetOf<String>()
        semanticMarathiToMarathiMap.keys.forEach { if (!it.contains(" ")) marathiCandidates.add(it) }
        englishToMarathiMap.values.forEach { list -> list.firstOrNull()?.let { marathiCandidates.add(it) } }
        allDays.forEach { day ->
            day.safeFestivals.forEach { fest ->
                fest.split(Regex("""[\s/(),•-]+"""))
                    .map { it.trim() }
                    .filter { it.length >= 3 }
                    .forEach { marathiCandidates.add(it) }
            }
        }

        val maxMarathiDist = if (word.length <= 5) 1 else 2
        var bestMarathi: String? = null
        var bestDist = Int.MAX_VALUE

        for (candidate in marathiCandidates) {
            if (abs(candidate.length - word.length) > 2) continue
            val foldedCandidate = phoneticFoldMarathi(candidate)
            val dist = damerauLevenshtein(foldedMarathiWord, foldedCandidate)
            if (dist in 0..maxMarathiDist && dist < bestDist) {
                bestDist = dist
                bestMarathi = candidate
            }
        }

        if (bestMarathi != null) {
            val semanticExpansion = semanticMarathiToMarathiMap[bestMarathi] ?: listOf(bestMarathi)
            return FuzzyMatchResult(
                marathiTargets = (listOf(bestMarathi) + semanticExpansion).distinct(),
                displaySuggestion = bestMarathi
            )
        }

        return null
    }

    /**
     * सिंगल टर्म मॅचिंग (सण, तिथी, मराठी मास, तारीख, ल/ळ सामान्यीकरण आणि धार्मिक फ्लॅग्ससह)
     */
    private fun dayMatchesTarget(day: CalendarDay, target: String): Boolean {
        val lowerTarget = target.lowercase(Locale.ROOT)
        val foldedTarget = phoneticFoldMarathi(lowerTarget)
        val compactTarget = foldMarathiCompact(lowerTarget)
        val festivals = day.safeFestivals
        val lowerFestivals = festivals.map { it.lowercase(Locale.ROOT) }
        val lowerTithi = (day.tithi ?: "").lowercase(Locale.ROOT)
        val lowerMarathiMonth = (day.marathiMonth ?: "").lowercase(Locale.ROOT)
        val dayNumberStr = day.day.toString()
        val dayMarathi = day.dayMarathi

        val festHit = lowerFestivals.any { fest ->
            fest.contains(lowerTarget) ||
                phoneticFoldMarathi(fest).contains(foldedTarget) ||
                (compactTarget.length >= 3 && foldMarathiCompact(fest).contains(compactTarget))
        }
        val tithiHit = lowerTithi.contains(lowerTarget) ||
            lowerMarathiMonth.contains(lowerTarget) ||
            phoneticFoldMarathi(lowerTithi).contains(foldedTarget) ||
            phoneticFoldMarathi(lowerMarathiMonth).contains(foldedTarget)
        val dateHit = lowerTarget == dayNumberStr || lowerTarget == dayMarathi
        val holidayHit = day.isHoliday && (lowerTarget == "सुट्टी" || lowerTarget == "शासकीय")
        val shubhHit = day.isShubhDiwas && (lowerTarget == "शुभ दिवस" || lowerTarget == "शुभ")
        val flagHit = when {
            foldedTarget == phoneticFoldMarathi("एकादशी") -> day.hasEkadashi
            foldedTarget == phoneticFoldMarathi("संकष्टी") ||
                compactTarget == foldMarathiCompact("संकष्टी") ||
                foldedTarget == phoneticFoldMarathi("चतुर्थी") ||
                foldedTarget == phoneticFoldMarathi("अंगारकी") -> day.hasChaturthi
            foldedTarget == phoneticFoldMarathi("पौर्णिमा") ||
                foldedTarget == phoneticFoldMarathi("पूर्णिमा") -> day.hasPurnima
            foldedTarget == phoneticFoldMarathi("अमावास्या") ||
                foldedTarget == phoneticFoldMarathi("अमावस्या") -> day.hasAmavasya
            foldedTarget == phoneticFoldMarathi("श्रावण") -> day.isShravanDay
            else -> false
        }
        return festHit || tithiHit || dateHit || holidayHit || shubhHit || flagHit
    }

    private fun buildSmartAnswer(
        rawQuery: String,
        matchedDays: List<CalendarDay>,
        todayDateStr: String,
        temporal: TemporalConstraints,
        hadContentKeywords: Boolean
    ): SmartAnswerSummary? {
        if (rawQuery.isBlank() || matchedDays.isEmpty()) return null

        val featured = matchedDays.firstOrNull {
            todayDateStr.isBlank() || it.date >= todayDateStr
        } ?: matchedDays.first()

        val monthName = fullMarathiMonths.getOrElse(featured.month - 1) { "" }
        val formattedDate = "${featured.dayMarathi} $monthName ${featured.yearMarathi} (${featured.dayOfWeek})"
        val mainEvent = featured.safeFestivals.firstOrNull()
            ?: if (featured.isShubhDiwas) "शुभ दिवस"
            else (featured.tithi?.takeIf { it.isNotBlank() } ?: "सामान्य दिन")

        val relInfo = if (todayDateStr.isNotBlank()) {
            computeRelativeDayInfo(featured.date, todayDateStr)
        } else {
            null
        }

        val countdownText = when (relInfo?.kind) {
            RelativeDayKind.TODAY -> "आजच आहे"
            RelativeDayKind.TOMORROW -> "उद्याच आहे"
            RelativeDayKind.UPCOMING_DAYS -> "${relInfo.daysDiff.toMarathiDigits()} दिवसांत"
            RelativeDayKind.PAST -> "होऊन गेले"
            null -> null
        }

        val tithiLabel = featured.tithi?.takeIf { it.isNotBlank() }
        val totalLabel = "एकूण ${matchedDays.size.toMarathiDigits()} तारखा"

        // Case 1: अचूक दिवस विचारला असल्यास (आज / उद्या / परवा)
        if (temporal.targetExactDate != null && !hadContentKeywords) {
            val headline = if (featured.safeFestivals.isNotEmpty() || featured.isShubhDiwas) {
                "$formattedDate रोजी '$mainEvent' आहे"
            } else {
                "$formattedDate — $mainEvent"
            }
            val extraEvents = featured.safeFestivals.drop(1).take(2).joinToString(", ")
            val subParts = listOfNotNull(
                countdownText,
                tithiLabel,
                extraEvents.takeIf { it.isNotBlank() }
            )
            val subtext = subParts.joinToString(" • ")
            val spoken = buildString {
                append(headline)
                append(". ")
                if (!tithiLabel.isNullOrBlank() && tithiLabel != mainEvent) {
                    append("तिथी $tithiLabel. ")
                }
                if (extraEvents.isNotBlank()) {
                    append("इतर विशेष: $extraEvents.")
                }
            }.trim()
            return SmartAnswerSummary(headline, subtext, spoken, featured)
        }

        // Case 2: महिना / वर्ष / वार निहाय सामान्य प्रश्न (उदा. "या महिन्यातले सण", "या रविवारी काय आहे")
        if (!hadContentKeywords && (temporal.targetMonth != null || temporal.targetYear != null || temporal.targetDayOfWeekIndex != null)) {
            val headline = "या कालावधीत ${matchedDays.size.toMarathiDigits()} सण व विशेष दिवस आहेत"
            val subtext = "पहिले: '$mainEvent' • $formattedDate" +
                (countdownText?.let { " ($it)" } ?: "")
            val spoken = "$headline. पहिले दिनविशेष: $mainEvent, $formattedDate रोजी आहे."
            return SmartAnswerSummary(headline, subtext, spoken, featured)
        }

        // Case 3: ठराविक सण, उद्देश किंवा देवता शोध
        val headline = when (relInfo?.kind) {
            RelativeDayKind.TODAY -> "आज '$mainEvent' आहे — $formattedDate"
            RelativeDayKind.TOMORROW -> "उद्या '$mainEvent' आहे — $formattedDate"
            RelativeDayKind.PAST -> "'$mainEvent' $formattedDate रोजी होता"
            else -> "पुढील '$mainEvent' $formattedDate रोजी आहे"
        }

        val subParts = listOfNotNull(
            countdownText,
            tithiLabel,
            totalLabel.takeIf { matchedDays.size > 1 }
        )
        val subtext = subParts.joinToString(" • ")

        val spoken = buildString {
            append(headline)
            append(". ")
            if (relInfo?.kind == RelativeDayKind.UPCOMING_DAYS) {
                append("आजपासून ${relInfo.daysDiff.toMarathiDigits()} दिवसांनी. ")
            }
            if (!tithiLabel.isNullOrBlank()) {
                append("तिथी $tithiLabel.")
            }
        }.trim()

        return SmartAnswerSummary(headline, subtext, spoken, featured)
    }

    /**
     * अंतर्गत शोध इंजिन (सर्व ४ एआय/स्मार्ट फीचर्स एकत्रित)
     */
    private fun performInternalSearch(
        rawQuery: String,
        allDays: List<CalendarDay>,
        todayDateStr: String
    ): InternalSearchOutput {
        val cleanInput = rawQuery.replace(Regex("""[?,!."'-/\\()]"""), " ")
            .trim()
            .lowercase(Locale.ROOT)

        val temporal = parseTemporalConstraints(cleanInput, todayDateStr)

        // १. कालवाचक (महिना / वर्ष / वार / आज-उद्या-परवा) फिल्टर लावणे
        val temporalFilteredDays = allDays.filter { day ->
            val exactOk = temporal.targetExactDate == null || day.date == temporal.targetExactDate
            val yearOk = temporal.targetYear == null || day.year == temporal.targetYear
            val monthOk = temporal.targetMonth == null || day.month == temporal.targetMonth
            val weekdayOk = temporal.targetDayOfWeekIndex == null || day.dayOfWeekIndex == temporal.targetDayOfWeekIndex
            exactOk && yearOk && monthOk && weekdayOk
        }

        val coreWords = temporal.remainingWords
        val phraseText = temporal.normalizedInputForPhrases

        val termGroups = mutableListOf<Set<String>>()
        val consumedPhraseWords = mutableSetOf<String>()
        val highlightTargets = linkedSetOf<String>()

        // २. बहु-शब्दांचे इंग्रजी व मराठी आशय वाक्प्रचार (उदा. "सोने खरेदी", "बहीण भाऊ", "gudi padwa")
        for ((phrase, marathiKeywords) in englishToMarathiMap) {
            if (phrase.contains(" ") && phraseText.contains(phrase)) {
                val lowerSet = marathiKeywords.map { it.lowercase(Locale.ROOT) }.toSet()
                termGroups.add(lowerSet)
                highlightTargets.addAll(marathiKeywords)
                phrase.split(" ").forEach { consumedPhraseWords.add(it) }
            }
        }
        for ((phrase, marathiKeywords) in semanticMarathiToMarathiMap) {
            if (phrase.contains(" ") && phraseText.contains(phrase)) {
                val lowerSet = marathiKeywords.map { it.lowercase(Locale.ROOT) }.toSet()
                termGroups.add(lowerSet)
                highlightTargets.addAll(marathiKeywords)
                phrase.split(" ").forEach { consumedPhraseWords.add(it) }
            }
        }

        // ३. एकेरी शब्द व समानार्थी गट
        var didYouMeanMarathi: String? = null

        for (w in coreWords) {
            if (w in consumedPhraseWords &&
                !englishToMarathiMap.containsKey(w) &&
                !semanticMarathiToMarathiMap.containsKey(w)
            ) {
                continue
            }

            val group = mutableSetOf<String>()
            var hadDirectMatchOrDictionary = false

            // अ) इंग्रजी ते मराठी शब्दकोश + Prefix Match (३+ अक्षरे)
            englishToMarathiMap[w]?.let { list ->
                hadDirectMatchOrDictionary = true
                list.forEach {
                    group.add(it.lowercase(Locale.ROOT))
                    highlightTargets.add(it)
                }
            }
            if (w.length >= 3 && w.all { it in 'a'..'z' }) {
                for ((key, marathiKeywords) in englishToMarathiMap) {
                    if (key.startsWith(w)) {
                        hadDirectMatchOrDictionary = true
                        marathiKeywords.forEach {
                            group.add(it.lowercase(Locale.ROOT))
                            highlightTargets.add(it)
                        }
                    }
                }
            }

            // ब) मराठी आशय / देवता / समानार्थी सण शब्दकोश (ल/ळ, ह्रस्व-दीर्घ सामान्यीकरणासह)
            val marathiSynonyms = semanticMarathiToMarathiMap[w]
                ?: normalizedSemanticMarathiMap[phoneticFoldMarathi(w)]
            marathiSynonyms?.let { list ->
                hadDirectMatchOrDictionary = true
                list.forEach {
                    group.add(it.lowercase(Locale.ROOT))
                    highlightTargets.add(it)
                }
            }

            // क) मूळ शब्दही मॅचिंगसाठी ठेवा (जर डेटा मध्ये थेट सापडला तर)
            val directHitInDays = temporalFilteredDays.any { dayMatchesTarget(it, w) }
            if (directHitInDays) {
                hadDirectMatchOrDictionary = true
            }
            group.add(w)
            highlightTargets.add(w)

            // ड) Feature 3: जर शब्द थेट किंवा शब्दकोशात सापडला नाही तर Fuzzy Spelling Correction
            if (!hadDirectMatchOrDictionary) {
                val fuzzy = findFuzzySuggestionForWord(w, allDays)
                if (fuzzy != null) {
                    if (didYouMeanMarathi == null) {
                        didYouMeanMarathi = fuzzy.displaySuggestion
                    }
                    fuzzy.marathiTargets.forEach { target ->
                        group.add(target.lowercase(Locale.ROOT))
                        highlightTargets.add(target)
                    }
                }
            }

            termGroups.add(group)
        }

        // ४. जर फक्त कालवाचक प्रश्न असेल आणि मुख्य सण शब्द नसतील (उदा. "या महिन्यातले सण", "उद्या", "या रविवारी")
        if (termGroups.isEmpty()) {
            val baseList = if (temporal.targetExactDate != null || temporal.targetDayOfWeekIndex != null) {
                // अचूक दिवस किंवा वारासाठी सर्व दिवस दाखवा (अगदी नियमित तिथीसुद्धा)
                temporalFilteredDays
            } else {
                // महिना / वर्ष / "आगामी सण" साठी फक्त सण व विशेष दिवस
                temporalFilteredDays.filter { isFestivalOrEventDay(it) }
            }

            val sorted = if (todayDateStr.isNotBlank()) {
                val (upcoming, past) = baseList.partition { it.date >= todayDateStr }
                if (temporal.isUpcomingHint && upcoming.isNotEmpty()) {
                    upcoming.sortedBy { it.date }
                } else {
                    upcoming.sortedBy { it.date } + past.sortedBy { it.date }
                }
            } else {
                baseList.sortedBy { it.date }
            }

            return InternalSearchOutput(
                days = sorted,
                highlightTargets = highlightTargets.filter { it.length >= 2 },
                didYouMeanMarathi = didYouMeanMarathi,
                temporal = temporal,
                hadContentKeywords = false
            )
        }

        // ५. दिवस जुळवणे व प्राधान्य गुण (Relevance Score) देणे
        val allSearchTargets = termGroups.flatten().toSet()
        data class ScoredDay(val day: CalendarDay, val score: Int)

        val scoredMatches = temporalFilteredDays.mapNotNull { day ->
            val lowerFestivals = day.safeFestivals.map { it.lowercase(Locale.ROOT) }

            val matchedGroupCount = termGroups.count { group ->
                group.any { target -> dayMatchesTarget(day, target) }
            }

            if (matchedGroupCount == 0) {
                null
            } else {
                var score = 0
                if (matchedGroupCount == termGroups.size) {
                    score += 1000
                } else {
                    score += matchedGroupCount * 200
                }

                if (lowerFestivals.any { fest -> allSearchTargets.any { t -> fest.contains(t) } }) {
                    score += 300
                }

                if (lowerFestivals.any { fest -> fest == phraseText }) {
                    score += 150
                }

                if (todayDateStr.isNotBlank() && day.date >= todayDateStr) {
                    score += if (temporal.isUpcomingHint) 2000 else 500
                }

                ScoredDay(day, score)
            }
        }

        val sortedResults = scoredMatches
            .sortedWith(
                compareByDescending<ScoredDay> { it.score }
                    .thenBy { it.day.date }
            )
            .map { it.day }

        return InternalSearchOutput(
            days = sortedResults,
            highlightTargets = highlightTargets.filter { it.length >= 2 },
            didYouMeanMarathi = didYouMeanMarathi,
            temporal = temporal,
            hadContentKeywords = true
        )
    }

    /**
     * फुल-स्क्रीन सर्चसाठी संपूर्ण विश्लेषण: निकाल, हायलाइट शब्द, स्पेलिंग सूचना व स्मार्ट उत्तर कार्ड
     */
    fun analyzeAndSearch(
        rawQuery: String,
        allDays: List<CalendarDay>,
        todayDateStr: String,
        filterType: SearchFilterType = SearchFilterType.UPCOMING,
        selectedYear: Int? = null
    ): SearchAnalysisResult {
        val yearFiltered = if (selectedYear != null) {
            allDays.filter { it.year == selectedYear }
        } else {
            allDays
        }

        val categoryFiltered = when (filterType) {
            SearchFilterType.UPCOMING -> {
                val base = if (todayDateStr.isNotBlank()) {
                    yearFiltered.filter { it.date >= todayDateStr }
                } else {
                    yearFiltered
                }
                if (rawQuery.isBlank()) base.filter { isFestivalOrEventDay(it) } else base
            }
            SearchFilterType.ALL -> {
                if (rawQuery.isBlank()) yearFiltered.filter { isFestivalOrEventDay(it) } else yearFiltered
            }
            SearchFilterType.EKADASHI -> yearFiltered.filter {
                it.hasEkadashi || it.safeFestivals.any { f ->
                    f.contains("एकादशी") || f.contains("Ekadashi", ignoreCase = true)
                }
            }
            SearchFilterType.SANKASHTI -> yearFiltered.filter {
                it.hasChaturthi || it.safeFestivals.any { f ->
                    f.contains("संकष्टी") || f.contains("चतुर्थी") || f.contains("अंगारकी") ||
                        f.contains("Sankashti", ignoreCase = true) || f.contains("Chaturthi", ignoreCase = true) || f.contains("Angarki", ignoreCase = true)
                }
            }
            SearchFilterType.POURNIMA -> yearFiltered.filter {
                it.hasPurnima || it.safeFestivals.any { f ->
                    f.contains("पौर्णिमा") || f.contains("पूर्णिमा") ||
                        f.contains("Purnima", ignoreCase = true) || f.contains("Pournima", ignoreCase = true)
                }
            }
            SearchFilterType.AMAVASYA -> yearFiltered.filter {
                it.hasAmavasya || it.safeFestivals.any { f ->
                    f.contains("अमावस्या") || f.contains("अमावास्या") || f.contains("Amavasya", ignoreCase = true)
                }
            }
            SearchFilterType.SHUBH_DIVAS -> yearFiltered.filter {
                it.isShubhDiwas || it.safeFestivals.any { f ->
                    f.contains("शुभ दिवस") || f.contains("Shubh", ignoreCase = true)
                }
            }
        }

        if (rawQuery.isBlank()) {
            val blankSorted = if (todayDateStr.isNotBlank() && filterType != SearchFilterType.UPCOMING) {
                val (upcoming, past) = categoryFiltered.partition { it.date >= todayDateStr }
                upcoming.sortedBy { it.date } + past.sortedBy { it.date }
            } else {
                categoryFiltered.sortedBy { it.date }
            }
            return SearchAnalysisResult(
                days = blankSorted,
                highlightTargets = emptyList(),
                didYouMeanMarathi = null,
                smartAnswer = null
            )
        }

        val output = performInternalSearch(
            rawQuery = rawQuery,
            allDays = categoryFiltered,
            todayDateStr = todayDateStr
        )

        val smartAnswer = buildSmartAnswer(
            rawQuery = rawQuery,
            matchedDays = output.days,
            todayDateStr = todayDateStr,
            temporal = output.temporal,
            hadContentKeywords = output.hadContentKeywords
        )

        return SearchAnalysisResult(
            days = output.days,
            highlightTargets = output.highlightTargets,
            didYouMeanMarathi = output.didYouMeanMarathi,
            smartAnswer = smartAnswer
        )
    }

    /**
     * निवडलेल्या फिल्टर व वर्षानुसार दिवस फिल्टर करणे (फक्त सण/धार्मिक दिनविशेषांसाठी)
     */
    fun filterAndSearch(
        rawQuery: String,
        allDays: List<CalendarDay>,
        todayDateStr: String,
        filterType: SearchFilterType = SearchFilterType.UPCOMING,
        selectedYear: Int? = null
    ): List<CalendarDay> {
        return analyzeAndSearch(
            rawQuery = rawQuery,
            allDays = allDays,
            todayDateStr = todayDateStr,
            filterType = filterType,
            selectedYear = selectedYear
        ).days
    }

    /**
     * इनपुट क्वेरीचे समानार्थी मराठी शब्द मिळवणे (UI हायलाईटिंगसाठी)
     */
    fun resolveHighlightTargets(rawQuery: String): List<String> {
        if (rawQuery.isBlank()) return emptyList()
        return performInternalSearch(
            rawQuery = rawQuery,
            allDays = emptyList(),
            todayDateStr = ""
        ).highlightTargets
    }

    /**
     * इनपुट क्वेरी विश्लेषित करून सर्व दिवसांमधून सुसंगत दिवस फिल्टर करणे व प्राधान्यक्रमाने लावणे
     */
    fun searchDays(
        rawQuery: String,
        allDays: List<CalendarDay>,
        todayDateStr: String
    ): List<CalendarDay> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            val base = allDays.filter { it.safeFestivals.isNotEmpty() || it.isHoliday }
            return if (todayDateStr.isNotBlank()) {
                val (upcoming, past) = base.partition { it.date >= todayDateStr }
                upcoming.sortedBy { it.date } + past.sortedBy { it.date }
            } else {
                base.sortedBy { it.date }
            }
        }
        return performInternalSearch(
            rawQuery = rawQuery,
            allDays = allDays,
            todayDateStr = todayDateStr
        ).days
    }
}
