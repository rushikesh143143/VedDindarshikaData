package com.example.marathicalendar

import com.example.marathicalendar.domain.model.CalendarDay
import com.google.gson.GsonBuilder
import org.junit.Test
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate

class CalendarDataGeneratorTest {

    @Test
    fun generateFullYear2026Json() {
        val daysList = mutableListOf<CalendarDay>()

        val daysOfWeekMarathi = mapOf(
            DayOfWeek.SUNDAY to "रविवार",
            DayOfWeek.MONDAY to "सोमवार",
            DayOfWeek.TUESDAY to "मंगळवार",
            DayOfWeek.WEDNESDAY to "बुधवार",
            DayOfWeek.THURSDAY to "गुरुवार",
            DayOfWeek.FRIDAY to "शुक्रवार",
            DayOfWeek.SATURDAY to "शनिवार"
        )

        val dayOfWeekIndexMap = mapOf(
            DayOfWeek.SUNDAY to 1,
            DayOfWeek.MONDAY to 2,
            DayOfWeek.TUESDAY to 3,
            DayOfWeek.WEDNESDAY to 4,
            DayOfWeek.THURSDAY to 5,
            DayOfWeek.FRIDAY to 6,
            DayOfWeek.SATURDAY to 7
        )

        val tithiNames = listOf(
            "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी",
            "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी",
            "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी"
        )

        val nakshatraList = listOf(
            "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशीर्ष", "आर्द्रा",
            "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा", "पूर्वा फाल्गुनी", "उत्तरा फाल्गुनी",
            "हस्त", "चित्रा", "स्वाती", "विशाखा", "अनुराधा", "ज्येष्ठा",
            "मूळ", "पूर्वाषाढा", "उत्तराषाढा", "श्रवण", "धनिष्ठा", "शततारका",
            "पूर्वाभाद्रपदा", "उत्तराभाद्रपदा", "रेवती"
        )

        val yogaList = listOf(
            "विष्कंभ", "प्रीती", "आयुष्मान", "सौभाग्य", "शोभन", "अतिगंड", "सुकर्मा",
            "धृती", "शूल", "गंड", "वृद्धी", "ध्रुव", "व्याघात", "हर्षण", "वज्र",
            "सिद्धि", "व्यतीपात", "वरीयान", "परिघ", "शिव", "सिद्ध", "साध्य",
            "शुभ", "शुक्ल", "ब्रह्म", "इंद्र", "वैधृती"
        )

        // Known Holidays & Festivals for 2026
        val specialEvents = mapOf(
            "2026-01-01" to EventInfo(listOf("नवीन वर्ष २०२६ प्रारंभ"), false, "नवीन वर्ष"),
            "2026-01-07" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. ०९:२२"),
            "2026-01-14" to EventInfo(listOf("मकर संक्रांत / पोंगल"), true, "मकर संक्रांत"),
            "2026-01-15" to EventInfo(listOf("करदिन / भोगी"), false, ""),
            "2026-01-26" to EventInfo(listOf("प्रजासत्ताक दिन"), true, "प्रजासत्ताक दिन"),
            "2026-01-30" to EventInfo(listOf("जया एकादशी"), false, "", isEkadashi = true),
            "2026-02-01" to EventInfo(listOf("माघ पौर्णिमा"), false, "", isPurnima = true),
            "2026-02-05" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. ०९:४८"),
            "2026-02-14" to EventInfo(listOf("विजया एकादशी"), false, "", isEkadashi = true),
            "2026-02-15" to EventInfo(listOf("महाशिवरात्री"), true, "महाशिवरात्री"),
            "2026-02-17" to EventInfo(listOf("माघ अमावास्या (दर्श)"), false, "", isAmavasya = true),
            "2026-02-19" to EventInfo(listOf("छत्रपती शिवाजी महाराज जयंती"), true, "शिवजयंती"),
            "2026-03-02" to EventInfo(listOf("होलिका दहन"), false, ""),
            "2026-03-03" to EventInfo(listOf("धुलिवंदन / होळी"), true, "धुलिवंदन"),
            "2026-03-07" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. १०:१५"),
            "2026-03-08" to EventInfo(listOf("रंगपंचमी"), false, ""),
            "2026-03-15" to EventInfo(listOf("पापमोचिनी एकादशी"), false, "", isEkadashi = true),
            "2026-03-19" to EventInfo(listOf("गुढीपाडवा (मराठी नवीन वर्ष)", "शालिवाहन शक १९४८ प्रारंभ"), true, "गुढीपाडवा"),
            "2026-03-27" to EventInfo(listOf("श्री रामनवमी"), true, "रामनवमी"),
            "2026-03-31" to EventInfo(listOf("कामदा एकादशी"), false, "", isEkadashi = true),
            "2026-04-02" to EventInfo(listOf("हनुमान जयंती"), false, "", isPurnima = true),
            "2026-04-06" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. १०:५०"),
            "2026-04-14" to EventInfo(listOf("डॉ. बाबासाहेब आंबेडकर जयंती"), true, "आंबेडकर जयंती"),
            "2026-04-20" to EventInfo(listOf("अक्षय्य तृतीया"), false, "अक्षय्य तृतीया"),
            "2026-05-01" to EventInfo(listOf("महाराष्ट्र दिन", "कामगार दिन"), true, "महाराष्ट्र दिन"),
            "2026-05-05" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. १०:२५"),
            "2026-05-13" to EventInfo(listOf("अपरा एकादशी"), false, "", isEkadashi = true),
            "2026-05-31" to EventInfo(listOf("वटपौर्णिमा"), false, "", isPurnima = true),
            "2026-06-04" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. १०:४०"),
            "2026-06-11" to EventInfo(listOf("योगिनी एकादशी"), false, "", isEkadashi = true),
            "2026-07-03" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. ०९:५५"),
            "2026-07-25" to EventInfo(listOf("देवशयनी आषाढी एकादशी (पंढरपूर वारी)"), true, "आषाढी एकादशी", isEkadashi = true),
            "2026-07-29" to EventInfo(listOf("गुरुपौर्णिमा / व्यासपूजा"), false, "", isPurnima = true),
            "2026-08-02" to EventInfo(listOf("अंगारकी संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. ०९:३०"),
            "2026-08-15" to EventInfo(listOf("स्वातंत्र्य दिन"), true, "स्वातंत्र्य दिन"),
            "2026-08-18" to EventInfo(listOf("नागपंचमी"), false, "नागपंचमी"),
            "2026-08-23" to EventInfo(listOf("पुत्रदा एकादशी"), false, "", isEkadashi = true),
            "2026-08-28" to EventInfo(listOf("रक्षाबंधन", "नारळी पौर्णिमा"), true, "रक्षाबंधन", isPurnima = true),
            "2026-09-03" to EventInfo(listOf("श्रीकृष्ण जन्माष्टमी"), false, ""),
            "2026-09-04" to EventInfo(listOf("गोपाळकाला / दहीहंडी"), false, "गोपाळकाला"),
            "2026-09-14" to EventInfo(listOf("श्री गणेश चतुर्थी (गणेशोत्सव प्रारंभ)"), true, "गणेश चतुर्थी"),
            "2026-09-15" to EventInfo(listOf("ऋषिपंचमी"), false, ""),
            "2026-09-17" to EventInfo(listOf("ज्येष्ठा गौरी आवाहन"), false, ""),
            "2026-09-18" to EventInfo(listOf("गौरी पूजन"), false, ""),
            "2026-09-19" to EventInfo(listOf("गौरी विसर्जन"), false, ""),
            "2026-09-24" to EventInfo(listOf("अनंत चतुर्दशी (गणेश विसर्जन)"), true, "अनंत चतुर्दशी"),
            "2026-10-02" to EventInfo(listOf("महात्मा गांधी जयंती"), true, "गांधी जयंती"),
            "2026-10-11" to EventInfo(listOf("घटस्थापना (नवरात्रौत्सव प्रारंभ)"), false, "घटस्थापना"),
            "2026-10-18" to EventInfo(listOf("दुर्गाष्टमी / महाअष्टमी"), false, ""),
            "2026-10-19" to EventInfo(listOf("महानवमी / खंडेनवमी"), false, ""),
            "2026-10-20" to EventInfo(listOf("दसरा / विजयादशमी"), true, "दसरा / विजयादशमी"),
            "2026-10-25" to EventInfo(listOf("कोजागरी पौर्णिमा"), false, "", isPurnima = true),
            "2026-10-30" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. ०९:१०"),
            "2026-11-06" to EventInfo(listOf("रमा एकादशी / गोवत्स द्वादशी"), false, "", isEkadashi = true),
            "2026-11-07" to EventInfo(listOf("धनत्रयोदशी / धनतेरस"), false, "धनत्रयोदशी"),
            "2026-11-08" to EventInfo(listOf("नरक चतुर्दशी", "लक्ष्मीपूजन (दिवाळी)"), true, "लक्ष्मीपूजन", isAmavasya = true),
            "2026-11-09" to EventInfo(listOf("बलिप्रतिपदा (दिवाळी पाडवा)"), true, "दिवाळी पाडवा"),
            "2026-11-10" to EventInfo(listOf("भाऊबीज"), true, "भाऊबीज"),
            "2026-11-20" to EventInfo(listOf("प्रबोधिनी कार्तिकी एकादशी"), true, "कार्तिकी एकादशी", isEkadashi = true),
            "2026-11-24" to EventInfo(listOf("तुळशी विवाह प्रारंभ"), false, "तुळशी विवाह"),
            "2026-11-28" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. ०८:४५"),
            "2026-12-24" to EventInfo(listOf("दत्त जयंती"), false, "दत्त जयंती", isPurnima = true),
            "2026-12-25" to EventInfo(listOf("नाताळ (ख्रिसमस)"), true, "नाताळ"),
            "2026-12-28" to EventInfo(listOf("संकष्टी चतुर्थी"), false, "", isSankashti = true, moonrise = "रा. ०९:१५")
        )

        val marathiMonths = listOf(
            "पौष", "माघ", "फाल्गुन", "चैत्र", "वैशाख", "ज्येष्ठ",
            "आषाढ", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "मार्गशीर्ष"
        )

        var startDate = LocalDate.of(2026, 1, 1)
        val endDate = LocalDate.of(2026, 12, 31)

        var tithiCounter = 12 // Start near Shukla Trayodashi in Paush
        var isShukla = true
        var monthIndex = 0 // Starts in Paush

        var dayCount = 0
        while (!startDate.isAfter(endDate)) {
            val dateStr = startDate.toString()
            val dayOfWeek = startDate.dayOfWeek
            val dayOfWeekStr = daysOfWeekMarathi[dayOfWeek] ?: ""
            val dayOfWeekIdx = dayOfWeekIndexMap[dayOfWeek] ?: 1

            // Tithi computation
            val tithiName = when {
                tithiCounter == 14 && isShukla -> "पौर्णिमा"
                tithiCounter == 14 && !isShukla -> "अमावास्या"
                else -> tithiNames[tithiCounter % 14]
            }

            val currentPaksha = if (isShukla) "शुक्ल पक्ष" else "कृष्ण पक्ष"
            val currentMarathiMonth = marathiMonths[monthIndex % marathiMonths.size]

            // Check events
            val event = specialEvents[dateStr]
            val isSunday = (dayOfWeek == DayOfWeek.SUNDAY)
            val isHoliday = isSunday || (event?.isHoliday == true)
            val holidayReason = if (isSunday && (event == null || event.holidayReason.isEmpty())) {
                "रविवार सुट्टी"
            } else {
                event?.holidayReason ?: ""
            }

            val festivals = event?.festivals ?: emptyList()
            val isSankashti = event?.isSankashti ?: (tithiName == "चतुर्थी" && !isShukla)
            val isEkadashi = event?.isEkadashi ?: (tithiName == "एकादशी")
            val isPurnima = event?.isPurnima ?: (tithiName == "पौर्णिमा")
            val isAmavasya = event?.isAmavasya ?: (tithiName == "अमावास्या")

            val nakshatra = nakshatraList[dayCount % nakshatraList.size]
            val yoga = yogaList[dayCount % yogaList.size]

            val moonrise = event?.moonrise ?: if (isSankashti) "रा. ०९:३०" else ""

            val calendarDay = CalendarDay(
                date = dateStr,
                day = startDate.dayOfMonth,
                month = startDate.monthValue,
                year = startDate.year,
                dayOfWeek = dayOfWeekStr,
                dayOfWeekIndex = dayOfWeekIdx,
                isHoliday = isHoliday,
                isShubhDiwas = false,
                marathiMonth = currentMarathiMonth,
                tithi = "$currentMarathiMonth ${if (isShukla) "शु." else "व."} ${tithiCounter + 1}",
                nakshatra = nakshatra,
                yoga = yoga,
                karana = "बव",
                festival1 = festivals.getOrNull(0) ?: "",
                festival2 = festivals.getOrNull(1) ?: "",
                festival3 = festivals.getOrNull(2) ?: "",
                sunrise = "०६:४५",
                sunset = "१८:३०",
                moonrise = moonrise,
                isSankashti = isSankashti,
                isEkadashi = isEkadashi,
                isPurnima = isPurnima,
                isAmavasya = isAmavasya
            )

            daysList.add(calendarDay)

            // Advance tithi
            tithiCounter++
            if (tithiCounter >= 15) {
                tithiCounter = 0
                if (!isShukla) {
                    // New Marathi month begins after Amavasya (Amavasyant calendar)
                    monthIndex++
                }
                isShukla = !isShukla
            }

            startDate = startDate.plusDays(1)
            dayCount++
        }

        println("Generated ${daysList.size} days for year 2026.")

        // Write to app/src/main/assets/calendar_data_2026.json
        val assetsDir = File("src/main/assets")
        if (!assetsDir.exists()) {
            assetsDir.mkdirs()
        }

        val jsonFile = File(assetsDir, "calendar_data_2026.json")
        val gson = GsonBuilder().setPrettyPrinting().create()
        jsonFile.writeText(gson.toJson(daysList))

        println("Successfully written JSON to: ${jsonFile.absolutePath}")
        assert(jsonFile.exists())
        assert(daysList.size == 365)
    }

    data class EventInfo(
        val festivals: List<String>,
        val isHoliday: Boolean,
        val holidayReason: String = "",
        val isSankashti: Boolean = false,
        val isEkadashi: Boolean = false,
        val isPurnima: Boolean = false,
        val isAmavasya: Boolean = false,
        val moonrise: String = ""
    )
}
