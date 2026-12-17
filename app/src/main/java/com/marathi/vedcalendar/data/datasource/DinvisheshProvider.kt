package com.marathi.vedcalendar.data.datasource

import com.marathi.vedcalendar.util.LanguageManager

object DinvisheshProvider {

    private val suvicharList = listOf(
        "सत्य आणि प्रामाणिकपणा ही माणसाची खरी श्रीमंती आहे.",
        "ध्येय गाठण्यासाठी जिद्द आणि संयम अत्यंत महत्त्वाचा असतो.",
        "कर्म चांगले ठेवा, कर्माचे फळ वेळेवर नक्कीच मिळते.",
        "ज्याचे विचार शुद्ध असतात, त्याचे आयुष्य आनंदी असते.",
        "संकटांवर मात करण्याची ताकद आत्मविश्वासात असते.",
        "चांगल्या विचारांची सुरुवात सुंदर दिवसाला जन्म देते.",
        "नवे शिकण्याची जिद्द हीच माणसाला प्रगतीकडे नेते.",
        "अहंकार माणसाला मागे नेतो, नम्रता माणसाला मोठे करते.",
        "आई-वडिलांचे आशीर्वाद हीच आयुष्यातील सर्वात मोठी ताकद आहे.",
        "यश मिळवण्यासाठी आधी स्वतःवर विश्वास ठेवायला शिका.",
        "वेळेचे मोल ज्याला कळते, तो जीवनात कधीही पराभूत होत नाही.",
        "दुसऱ्याला मदत करणे हाच खरा मानवधर्म आहे.",
        "शांत मन हे जगातील सर्वात मोठे सामर्थ्य आहे.",
        "जीवनात नेहमी सकारात्मक दृष्टिकोन ठेवा, मार्ग आपोआप निघतो.",
        "प्रत्येक नवा दिवस नवी संधी आणि नवी आशा घेऊन येतो."
    )

    private val suvicharListEn = listOf(
        "Truthfulness and integrity are a person's true wealth.",
        "Determination and patience are the keys to achieving any goal.",
        "Do good deeds sincerely; good results always follow in due time.",
        "A pure and kind mind brings lasting peace and joy to life.",
        "Self-belief gives you the strength to overcome every obstacle.",
        "Every beautiful day begins with a positive and grateful thought.",
        "The eagerness to keep learning is what drives real progress.",
        "Ego holds a person back, while humility elevates them.",
        "The blessings of parents are the greatest strength in life.",
        "To achieve success, first learn to believe in yourself.",
        "One who values time is never defeated in life.",
        "Helping others selflessly is the truest form of humanity.",
        "A calm and composed mind is the greatest strength in the world.",
        "Always maintain a positive outlook; the path reveals itself.",
        "Every new day brings fresh opportunities and renewed hope."
    )

    private val goodNightList = listOf(
        "दिवसभराचा थकवा विसरून शांत आणि गाढ झोप घ्या. उद्याचा दिवस नवी ऊर्जा घेऊन येवो!",
        "आजच्या चांगल्या आठवणी मनात ठेवून निद्राधीन व्हा. शुभ रात्री!",
        "ईश्वराच्या कृपेने तुमची रात्र शांत, सुरक्षित आणि सुखद जावो.",
        "मन शांत ठेवा, चिंता सोडा; उद्याची पहाट नवे यश घेऊन नक्कीच उगवेल.",
        "कष्टांचा दिवस पूर्ण झाला, आता विश्रांती घ्या आणि उद्याच्या स्वागतासाठी सज्ज व्हा.",
        "गोड स्वप्नांनी भरलेली शांत रात्र आणि उद्याचा सुंदर दिवस हीच सदिच्छा!",
        "सकारात्मक विचारांसह झोपी जा, म्हणजे सकाळही तितकीच प्रसन्न असेल.",
        "रात्रीच्या शांततेत मनाला विसावा द्या; नवीन पहाट नवी आशा घेऊन येईल.",
        "आज जे उत्तम घडले त्याबद्दल कृतज्ञ राहा आणि शांत झोप घ्या. शुभ रात्री!",
        "तुमच्या कुटुंबाला सुख, शांती आणि उत्तम आरोग्य लाभो हीच प्रार्थना. शुभ रात्री!",
        "प्रत्येक रात्र आपल्याला उद्या अधिक चांगले करण्याची संधी देते. गोड स्वप्ने पहा!",
        "मनावरचा ताण दूर करून निवांत झोपी जा; उद्या सर्व काही छान होईल.",
        "चांदण्या रात्रीसारखे तुमचे जीवन नेहमीच उजळ आणि शांत राहो. शुभ रात्री!",
        "हसऱ्या चेहऱ्याने दिवसाचा निरोप घ्या आणि शांत झोप अनुभवा.",
        "देवाचे नामस्मरण करून दिवस संपवा, मन आपोआप शांत आणि प्रसन्न होईल.",
        "आजचे छोटे-मोठे यश साजरे करा आणि नव्या उमेदीने उद्याच्या दिवसाची वाट पहा.",
        "आरोग्यासाठी शांत झोप हीच सर्वात मोठी गुरुकिल्ली आहे. शुभ रात्री!",
        "स्नेही आणि आप्तेष्टांच्या आठवणींनी मन प्रसन्न ठेवा. शांत रात्र आणि गोड स्वप्ने!",
        "सकाळी उठल्यावर नवीन ध्येय गाठण्यासाठी आज पूर्ण विश्रांती घ्या.",
        "विश्वास आणि समाधानाने भरलेली रात्र तुम्हाला नवी ताकद देवो. शुभ रात्री!",
        "रात्र शांत असली की विचारही स्वच्छ होतात. निवांत विश्रांती घ्या!",
        "दिवसभराच्या कष्टांचे मोल नक्कीच मिळेल; सध्या निश्चिंत होऊन झोपी जा.",
        "तुमच्या सर्व स्वप्नांना बळ देणारी सुंदर पहाट तुमची वाट पाहत आहे. शुभ रात्री!",
        "मनमोकळेपणाने रात्रीचा निरोप घ्या, उद्या नवीन आनंद दारात उभा असेल.",
        "शांत झोप, सुंदर स्वप्ने आणि निरोगी उद्याचा दिवस लाभो हीच मनःपूर्वक सदिच्छा!",
        "दुःख विसरा, आनंद जपा आणि शांतपणे निद्रादेवीच्या कुशीत विसावा घ्या.",
        "प्रत्येक मावळणारा दिवस उद्याच्या तेजस्वी सूर्योदयाची तयारी असतो. शुभ रात्री!",
        "आजची रात्र तुमच्या आयुष्यात शांती, समाधान आणि सकारात्मकता घेऊन येवो.",
        "कुटुंबाच्या प्रेमासोबत आणि समाधानाने आजच्या दिवसाची गोड सांगता करा.",
        "उद्याचा प्रत्येक क्षण आनंददायी ठरो यासाठी आज शांत विश्रांती घ्या. शुभ रात्री!",
        "नव्या आशा, नवे संकल्प आणि उज्ज्वल भविष्याच्या स्वप्नांसह शुभ रात्री!"
    )

    private val goodNightListEn = listOf(
        "Let go of the day's fatigue and enjoy a deep, peaceful sleep. May tomorrow bring fresh energy!",
        "Cherish today's good memories as you drift off to sleep. Good Night!",
        "May your night be calm, safe, and filled with serenity.",
        "Keep a peaceful mind and let go of worries; tomorrow's dawn will bring new success.",
        "A day of hard work is done—rest well and prepare to welcome tomorrow.",
        "Wishing you a quiet night filled with sweet dreams and a wonderful tomorrow!",
        "Sleep with positive thoughts so your morning feels just as bright.",
        "Rest your mind in the stillness of the night; a new dawn brings new hope.",
        "Be grateful for all that went well today and sleep peacefully. Good Night!",
        "Praying for happiness, peace, and good health for you and your family. Good Night!",
        "Every night gives us a fresh start to do better tomorrow. Sweet dreams!",
        "Release today's stress and rest comfortably; everything will fall into place tomorrow.",
        "May your life shine as calmly and brightly as a starry night. Good Night!",
        "Bid farewell to the day with a smile and enjoy a restful sleep.",
        "End the day with gratitude and peaceful reflection for a calm mind.",
        "Celebrate today's small and big wins and look forward to tomorrow with new hope.",
        "Sound sleep is the greatest secret to good health. Good Night!",
        "Keep your heart happy with warm memories of loved ones. Peaceful night and sweet dreams!",
        "Get complete rest tonight to pursue new goals tomorrow morning.",
        "May a night filled with faith and contentment renew your strength. Good Night!",
        "When the night is peaceful, thoughts become clear. Rest well!",
        "Your hard work will surely bear fruit; rest peacefully tonight without worry.",
        "A bright morning ready to empower your dreams awaits you. Good Night!",
        "End the day with an open heart; new joy awaits at your doorstep tomorrow.",
        "Wishing you restful sleep, sweet dreams, and a healthy tomorrow!",
        "Forget worries, hold on to joy, and rest peacefully tonight.",
        "Every setting sun prepares the way for a radiant sunrise tomorrow. Good Night!",
        "May tonight bring peace, contentment, and positivity into your life.",
        "End today sweetly with love from family and a grateful heart.",
        "Rest calmly tonight so every moment tomorrow brings joy. Good Night!",
        "Wishing you a Good Night filled with new hopes, goals, and bright dreams!"
    )

    private val suvicharListHi = listOf(
        "सत्य और ईमानदारी ही मनुष्य की सच्ची संपत्ति है।",
        "लक्ष्य तक पहुँचने के लिए दृढ़ संकल्प और धैर्य अत्यंत आवश्यक है।",
        "कर्म अच्छे रखें, कर्म का फल समय पर अवश्य मिलता है।",
        "जिसका मन और विचार शुद्ध होते हैं, उसका जीवन आनंदमय होता है।",
        "कठिनाइयों पर विजय पाने की शक्ति आत्मविश्वास में होती है।",
        "सकारात्मक विचारों की शुरुआत एक सुंदर दिन को जन्म देती है।",
        "नया सीखने की लगन ही मनुष्य को प्रगति की ओर ले जाती है।",
        "अहंकार इंसान को पीछे धकेलता है, जबकि नम्रता महान बनाती है।",
        "माता-पिता का आशीर्वाद ही जीवन में सबसे बड़ी ताकत है।",
        "सफलता पाने के लिए सबसे पहले स्वयं पर विश्वास करना सीखें।",
        "समय का मूल्य जो समझता है, वह जीवन में कभी पराजित नहीं होता।",
        "दूसरों की सहायता करना ही सच्चा मानव धर्म है।",
        "शांत और संयमित मन दुनिया की सबसे बड़ी शक्ति है।",
        "जीवन में सदैव सकारात्मक दृष्टिकोण रखें, मार्ग अपने आप निकलता है।",
        "हर नया दिन नई उम्मीदें और नए अवसर लेकर आता है।"
    )

    private val goodNightListHi = listOf(
        "दिन भर की थकान भूलकर शांत और गहरी नींद लें। आने वाला कल नई ऊर्जा लेकर आए!",
        "आज की सुखद स्मृतियों को संजोकर विश्राम करें। शुभ रात्रि!",
        "ईश्वर की कृपा से आपकी रात शांत, सुरक्षित और सुखद रहे।",
        "मन शांत रखें, चिंता छोड़ें; कल की सुबह नई सफलता लेकर अवश्य आएगी।",
        "परिश्रम का दिन पूरा हुआ, अब विश्राम करें और कल के नए सवेरे का स्वागत करें।",
        "मधुर स्वप्नों से भरी शांत रात और आने वाला सुंदर दिन — यही शुभकामना!",
        "सकारात्मक विचारों के साथ सोएं, ताकि सुबह भी उतनी ही ताज़ा और सुखद हो।",
        "रात की नीरवता में मन को विश्राम दें; नई सुबह नई आशा लेकर आएगी।",
        "आज जो भी अच्छा हुआ उसके लिए ईश्वर का धन्यवाद करें और शांति से सोएं। शुभ रात्रि!",
        "आपके और आपके परिवार के लिए सुख, शांति और उत्तम स्वास्थ्य की प्रार्थना। शुभ रात्रि!",
        "हर रात हमें कल बेहतर करने का एक नया अवसर देती है। शुभ रात्रि!",
        "तनाव दूर करें और निश्चिंत होकर सोएं; कल सब अच्छा होगा।",
        "तारों भरी रात की तरह आपका जीवन सदैव उज्ज्वल और शांत रहे। शुभ रात्रि!",
        "मुस्कुराते चेहरे से दिन को विदा करें और शांतिपूर्ण नींद का आनंद लें।",
        "ईश्वर का स्मरण करके दिन का समापन करें, मन स्वतः शांत और प्रसन्न होगा।",
        "आज की छोटी-बड़ी उपलब्धियों पर प्रसन्न हों और नई उमंग से कल की प्रतीक्षा करें।",
        "उत्तम स्वास्थ्य के लिए गहरी और शांत नींद ही सबसे बड़ी कुंजी है। शुभ रात्रि!",
        "अपनो की मधुर स्मृतियों से मन को प्रसन्न रखें। शांत रात और मधुर सपने!",
        "सुबह उठकर नए लक्ष्य पाने के लिए आज रात पूर्ण विश्राम करें।",
        "विश्वास और संतोष से भरी रात आपको नई शक्ति प्रदान करे। शुभ रात्रि!",
        "जब रात शांत होती है, तो विचार भी स्पष्ट होते हैं। निश्चिंत होकर सोएं!",
        "दिन भर की मेहनत का फल अवश्य मिलेगा; फिलहाल बेफिक्र होकर विश्राम करें।",
        "आपकी महत्वाकांक्षाओं को नई उड़ान देने वाला सुंदर सवेरा आपकी प्रतीक्षा कर रहा है। शुभ रात्रि!",
        "प्रसन्न मन से रात को विदा कहें, कल नया आनंद आपके द्वार पर होगा।",
        "सुखद नींद, सुंदर सपने और निरोगी कल का दिन मिले — यही सहृदय शुभकामना!",
        "चिंताओं को छोड़ें, आनंद को अपनाएं और शांति से विश्राम करें।",
        "हर ढलता सूरज कल के ओजस्वी सूर्योदय की तैयारी होता है। शुभ रात्रि!",
        "आज की रात आपके जीवन में शांति, संतोष और सकारात्मकता लाए।",
        "परिवार के प्रेम और संतोष के साथ आज के दिन का मधुर समापन करें।",
        "कल का हर क्षण आनंददायक हो, इसके लिए आज शांत विश्राम करें। शुभ रात्रि!",
        "नई आशाओं, नए संकल्पों और उज्ज्वल भविष्य के सपनों के साथ शुभ रात्रि!"
    )

    fun getSuvichar(day: Int, month: Int): String {
        val lang = LanguageManager.getCurrentLanguageOrDefault()
        val list = when (lang) {
            LanguageManager.LANG_ENGLISH -> suvicharListEn
            LanguageManager.LANG_HINDI -> suvicharListHi
            else -> suvicharList
        }
        val index = (day * 3 + month * 7) % list.size
        return list[index]
    }

    fun getGoodNightMessage(day: Int, month: Int): String {
        val lang = LanguageManager.getCurrentLanguageOrDefault()
        val list = when (lang) {
            LanguageManager.LANG_ENGLISH -> goodNightListEn
            LanguageManager.LANG_HINDI -> goodNightListHi
            else -> goodNightList
        }
        val index = ((month - 1).coerceAtLeast(0) * 31 + (day - 1).coerceAtLeast(0)) % list.size
        return list[index]
    }

    fun getDinvishesh(
        day: Int,
        month: Int,
        festivals: List<String>
    ): String {
        val key = "$month-$day"
        val lang = LanguageManager.getCurrentLanguageOrDefault()

        if (lang == LanguageManager.LANG_ENGLISH) {
            val historicEn = when (key) {
                "1-1" -> "New Year's Day."
                "1-3" -> "Savitribai Phule Jayanti (Girls' Education Day)."
                "1-12" -> "Swami Vivekananda & Jijau Masaheb Jayanti (National Youth Day)."
                "1-23" -> "Netaji Subhas Chandra Bose Jayanti (Parakram Diwas)."
                "1-26" -> "Indian Republic Day."
                "2-19" -> "Chhatrapati Shivaji Maharaj Jayanti."
                "2-27" -> "Marathi Language Pride Day (Kusumagraj Jayanti)."
                "3-8" -> "International Women's Day."
                "3-12" -> "Yashwantrao Chavan Jayanti."
                "3-23" -> "Shaheed Diwas (Martyrs' Day)."
                "4-11" -> "Mahatma Jyotirao Phule Jayanti."
                "4-14" -> "Dr. Babasaheb Ambedkar Jayanti."
                "5-1" -> "Maharashtra Day & International Labour Day."
                "6-6" -> "Shivrajyabhishek Day (Coronation of Chhatrapati Shivaji Maharaj)."
                "6-26" -> "Rajarshi Chhatrapati Shahu Maharaj Jayanti (Social Justice Day)."
                "8-1" -> "Lokmanya Tilak Punyatithi & Annabhau Sathe Jayanti."
                "8-15" -> "Indian Independence Day."
                "9-5" -> "Teachers' Day (Dr. Sarvepalli Radhakrishnan Jayanti)."
                "10-2" -> "Mahatma Gandhi & Lal Bahadur Shastri Jayanti."
                "10-15" -> "Dr. A. P. J. Abdul Kalam Jayanti."
                "11-14" -> "Pandit Jawaharlal Nehru Jayanti (Children's Day)."
                "11-26" -> "Indian Constitution Day."
                "11-28" -> "Mahatma Jyotirao Phule Punyatithi."
                "12-6" -> "Dr. Babasaheb Ambedkar Mahaparinirvan Din."
                else -> null
            }
            if (historicEn != null) return historicEn
            val mainFest = festivals.firstOrNull()
            return if (!mainFest.isNullOrBlank()) {
                when {
                    mainFest.contains("Ekadashi", true) -> "Today is $mainFest — auspicious day for fasting and devotion to Lord Vishnu."
                    mainFest.contains("Chaturthi", true) -> "Today is $mainFest — auspicious day for Lord Ganesha worship and moonrise puja."
                    mainFest.contains("Purnima", true) || mainFest.contains("Full Moon", true) -> "Today is $mainFest — sacred Full Moon day for prayers and charity."
                    mainFest.contains("Amavasya", true) || mainFest.contains("New Moon", true) -> "Today is $mainFest — sacred New Moon day for ancestral remembrance and charity."
                    mainFest.contains("Pradosh", true) -> "Today is $mainFest — auspicious Pradosh Vrat dedicated to Lord Shiva."
                    else -> "Today is $mainFest — an auspicious day of joy and celebration."
                }
            } else {
                "Make today auspicious and successful with positive thoughts, dedication, and kindness."
            }
        }

        if (lang == LanguageManager.LANG_HINDI) {
            val historicHi = when (key) {
                "1-1" -> "अंग्रेजी नववर्ष दिवस।"
                "1-3" -> "क्रांतिज्योति सावित्रीबाई फुले जयंती (बालिका दिवस)।"
                "1-12" -> "स्वामी विवेकानंद जयंती एवं जिजाऊ मां साहेब जयंती (राष्ट्रीय युवा दिवस)।"
                "1-23" -> "नेताजी सुभाष चंद्र बोस जयंती (पराक्रम दिवस)।"
                "1-26" -> "भारतीय गणतंत्र दिवस (Republic Day)।"
                "2-19" -> "छत्रपति शिवाजी महाराज जयंती।"
                "2-27" -> "मराठी भाषा गौरव दिवस (कुसुमाग्रज जयंती)।"
                "3-8" -> "अंतर्राष्ट्रीय महिला दिवस।"
                "3-12" -> "यशवंतराव चव्हाण जयंती।"
                "3-23" -> "शहीद दिवस (भगत सिंह, राजगुरु, सुखदेव स्मृति दिवस)।"
                "4-11" -> "महात्मा ज्योतिराव फुले जयंती।"
                "4-14" -> "भारतरत्न डॉ. बाबासाहेब आंबेडकर जयंती।"
                "5-1" -> "महाराष्ट्र दिवस एवं अंतर्राष्ट्रीय मजदूर दिवस।"
                "6-6" -> "शिवराज्याभिषेक समारोह दिवस।"
                "6-26" -> "राजर्षि छत्रपति शाहू महाराज जयंती (सामाजिक न्याय दिवस)।"
                "8-1" -> "लोकमान्य बाल गंगाधर तिलक पुण्यतिथि एवं अन्नाभाऊ साठे जयंती।"
                "8-15" -> "भारतीय स्वतंत्रता दिवस।"
                "9-5" -> "शिक्षक दिवस (डॉ. सर्वपल्ली राधाकृष्णन जयंती)।"
                "10-2" -> "महात्मा गांधी एवं लाल बहादुर शास्त्री जयंती।"
                "10-15" -> "डॉ. ए. पी. जे. अब्दुल कलाम जयंती (वाचन प्रेरणा दिवस)।"
                "11-14" -> "पंडित जवाहरलाल नेहरू जयंती (बाल दिवस)।"
                "11-26" -> "भारतीय संविधान दिवस।"
                "11-28" -> "महात्मा ज्योतिराव फुले पुण्यतिथि।"
                "12-6" -> "भारतरत्न डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिवस।"
                else -> null
            }
            if (historicHi != null) return historicHi

            val mainFest = festivals.firstOrNull()
            return if (!mainFest.isNullOrBlank()) {
                when {
                    mainFest.contains("एकादशी") || mainFest.contains("Ekadashi", true) -> "आज $mainFest है। भगवान श्री हरि विष्णु की आराधना व एकादशी व्रत का पवित्र दिन।"
                    mainFest.contains("संकष्ट") || mainFest.contains("चतुर्थी") || mainFest.contains("Chaturthi", true) -> "आज $mainFest है। विघ्नहर्ता भगवान श्री गणेश की उपासना व संकष्टी चंद्रोदय पूजन।"
                    mainFest.contains("पूर्णिमा") || mainFest.contains("पौर्णिमा") || mainFest.contains("Purnima", true) -> "आज $mainFest है। सत्यनारायण पूजन, दान-पुण्य एवं पवित्र स्नान का दिन।"
                    mainFest.contains("अमावस्या") || mainFest.contains("अमावास्या") || mainFest.contains("Amavasya", true) -> "आज $mainFest है। पितृ तर्पण, दान व धर्म-कर्म का विशेष दिन।"
                    mainFest.contains("प्रदोष") || mainFest.contains("Pradosh", true) -> "आज $mainFest है। भगवान भोलेनाथ की उपासना व प्रदोष व्रत।"
                    else -> "आज $mainFest का पावन एवं मंगलमय पर्व है।"
                }
            } else {
                "सकारात्मक विचार, कर्तव्यनिष्ठा और सदाचार से आज का दिन मंगलमय व सफल बनाएं।"
            }
        }

        // प्रथम महत्वाचे ऐतिहासिक दिवस (मराठी)
        val historicEvent = when (key) {
            "1-1" -> "इंग्रजी नववर्ष दिन व भीमा कोरेगाव विजय दिन."
            "1-3" -> "क्रांतिज्योती सावित्रीबाई फुले जयंती (बालिका दिन)."
            "1-12" -> "स्वामी विवेकानंद जयंती व जिजाऊ मॉसाहेब जयंती (राष्ट्रीय युवा दिन)."
            "1-23" -> "नेताजी सुभाषचंद्र बोस जयंती (पराक्रम दिन)."
            "1-26" -> "भारतीय प्रजासत्ताक दिन."
            "2-19" -> "शिवछत्रपती श्री शिवाजी महाराज जयंती."
            "2-27" -> "मराठी राजभाषा गौरव दिन (कुसुमाग्रज जयंती)."
            "3-8" -> "जागतिक महिला दिन."
            "3-12" -> "यशवंतराव चव्हाण जयंती."
            "3-23" -> "शहीद दिन (भगतसिंग, राजगुरू, सुखदेव स्मृती)."
            "4-11" -> "क्रांतिसूर्य महात्मा जोतीराव फुले जयंती."
            "4-14" -> "भारतरत्न डॉ. बाबासाहेब आंबेडकर जयंती."
            "5-1" -> "महाराष्ट्र दिन व आंतरराष्ट्रीय कामगार दिन."
            "6-6" -> "शिवराज्याभिषेक सोहळा दिन."
            "6-26" -> "राजर्षी छत्रपती शाहू महाराज जयंती (सामाजिक न्याय दिन)."
            "8-1" -> "लोकमान्य बाळ गंगाधर टिळक पुण्यतिथी व अण्णा भाऊ साठे जयंती."
            "8-15" -> "भारतीय स्वातंत्र्य दिन."
            "9-5" -> "शिक्षक दिन (डॉ. सर्वपल्ली राधाकृष्णन जयंती)."
            "10-2" -> "महात्मा गांधी व लालबहादूर शास्त्री जयंती."
            "10-15" -> "डॉ. ए. पी. जे. अब्दुल कलाम जयंती (वाचन प्रेरणा दिन)."
            "11-14" -> "पंडित जवाहरलाल नेहरू जयंती (बालदिन)."
            "11-26" -> "भारतीय संविधान दिन."
            "11-28" -> "महात्मा जोतीराव फुले पुण्यतिथी."
            "12-6" -> "भारतरत्न डॉ. बाबासाहेब आंबेडकर महापरिनिर्वाण दिन."
            else -> null
        }

        if (historicEvent != null) {
            return historicEvent
        }

        // जर सण असेल तर सणानुसार दिनविशेष
        val mainFest = festivals.firstOrNull()
        return if (!mainFest.isNullOrBlank()) {
            when {
                mainFest.contains("एकादशी") -> "आज $mainFest. श्रीविष्णूंची आराधना, नामस्मरण व एकादशी व्रताचा पवित्र दिवस."
                mainFest.contains("संकष्ट") || mainFest.contains("चतुर्थी") -> "आज $mainFest. विघ्नहर्ता श्रीगणेशाची उपासना व सायंकाळी चंद्रोदय पूजन."
                mainFest.contains("पौर्णिमा") -> "आज $mainFest. कुलदेवतेचे पूजन, सत्यनारायण कथा व पवित्र स्नान-दान दिन."
                mainFest.contains("अमावास्या") -> "आज $mainFest. पितृतर्पण, दीपपूजन व दानधर्माचा विशेष दिवस."
                mainFest.contains("प्रदोष") -> "आज $mainFest. देवाधिदेव महादेव शंकरांचे प्रदोष व्रत व शिवपूजन."
                else -> "आज $mainFest चा सण व मंगलमय दिवस. सर्वत्र आनंदाचे व मांगल्याचे वातावरण."
            }
        } else {
            "सकारात्मक विचार, कार्यनिष्ठा आणि सदाचाराने आजचा दिवस मंगलमय व यशस्वी करा."
        }
    }
}
