import json
import os

def to_marathi_digits(n):
    marathi_digits = '०१२३४५६७८९'
    return ''.join(marathi_digits[int(d)] if d.isdigit() else d for d in str(n))

def get_saur_date(month, day):
    # Standard Indian National Solar Calendar
    # March 22 = Chaitra 1
    # Apr 21 = Vaishakha 1, May 22 = Jyeshtha 1, Jun 22 = Ashadha 1, Jul 23 = Shravana 1, Aug 23 = Bhadrapada 1
    # Sep 23 = Ashwina 1, Oct 23 = Kartika 1, Nov 22 = Margashirsha 1, Dec 22 = Pausha 1, Jan 21 = Magha 1, Feb 20 = Phalguna 1
    if month == 1:
        if day <= 20:
            return f"पौष {to_marathi_digits(day + 10)}"
        else:
            return f"माघ {to_marathi_digits(day - 20)}"
    elif month == 2:
        if day <= 19:
            return f"माघ {to_marathi_digits(day + 11)}"
        else:
            return f"फाल्गुन {to_marathi_digits(day - 19)}"
    elif month == 3:
        if day <= 21:
            return f"फाल्गुन {to_marathi_digits(day + 9)}"
        else:
            return f"चैत्र {to_marathi_digits(day - 21)}"
    elif month == 4:
        if day <= 20:
            return f"चैत्र {to_marathi_digits(day + 10)}"
        else:
            return f"वैशाख {to_marathi_digits(day - 20)}"
    elif month == 5:
        if day <= 21:
            return f"वैशाख {to_marathi_digits(day + 10)}"
        else:
            return f"ज्येष्ठ {to_marathi_digits(day - 21)}"
    elif month == 6:
        if day <= 21:
            return f"ज्येष्ठ {to_marathi_digits(day + 10)}"
        else:
            return f"आषाढ {to_marathi_digits(day - 21)}"
    elif month == 7:
        if day <= 22:
            return f"आषाढ {to_marathi_digits(day + 9)}"
        else:
            return f"श्रावण {to_marathi_digits(day - 22)}"
    elif month == 8:
        if day <= 22:
            return f"श्रावण {to_marathi_digits(day + 9)}"
        else:
            return f"भाद्रपद {to_marathi_digits(day - 22)}"
    elif month == 9:
        if day <= 22:
            return f"भाद्रपद {to_marathi_digits(day + 9)}"
        else:
            return f"आश्विन {to_marathi_digits(day - 22)}"
    elif month == 10:
        if day <= 22:
            return f"आश्विन {to_marathi_digits(day + 8)}"
        else:
            return f"कार्तिक {to_marathi_digits(day - 22)}"
    elif month == 11:
        if day <= 21:
            return f"कार्तिक {to_marathi_digits(day + 9)}"
        else:
            return f"मार्गशीर्ष {to_marathi_digits(day - 21)}"
    elif month == 12:
        if day <= 21:
            return f"मार्गशीर्ष {to_marathi_digits(day + 9)}"
        else:
            return f"पौष {to_marathi_digits(day - 21)}"
    return ""

def get_rashi_from_nakshatra(nakshatra):
    nakshatra = (nakshatra or "").strip()
    mapping = {
        "अश्विनी": "मेष",
        "भरणी": "मेष",
        "कृतिका": "मेष / वृषभ",
        "रोहिणी": "वृषभ",
        "मृगशीर्ष": "वृषभ / मिथुन",
        "मृग": "वृषभ / मिथुन",
        "आर्द्रा": "मिथुन",
        "पुनर्वसु": "मिथुन / कर्क",
        "पुष्य": "कर्क",
        "आश्लेषा": "कर्क",
        "मघा": "सिंह",
        "पूर्वाफाल्गुनी": "सिंह",
        "पूर्वा": "सिंह",
        "उत्तराफाल्गुनी": "सिंह / कन्या",
        "उत्तरा": "सिंह / कन्या",
        "हस्त": "कन्या",
        "चित्रा": "कन्या / तूळ",
        "स्वाती": "तूळ",
        "विशाखा": "तूळ / वृश्चिक",
        "अनुराधा": "वृश्चिक",
        "ज्येष्ठा": "वृश्चिक",
        "मूळ": "धनू",
        "पूर्वाषाढा": "धनू",
        "उत्तराषाढा": "धनू / मकर",
        "श्रवण": "मकर",
        "धनिष्ठा": "मकर / कुंभ",
        "शततारका": "कुंभ",
        "शतभिषा": "कुंभ",
        "पूर्वाभाद्रपदा": "कुंभ / मीन",
        "उत्तराभाद्रपदा": "मीन",
        "रेवती": "मीन"
    }
    for k, v in mapping.items():
        if k in nakshatra:
            return v
    return "मेष"

def clean_tithi(tithi_str):
    if not tithi_str:
        return ""
    t = tithi_str.strip()
    # If starts with month name e.g. "पौष शु. १३" -> "शु.१३"
    parts = t.split()
    if len(parts) >= 2:
        # Check if first part is marathi month
        marathi_months = ["चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ", "श्रावण", "भाद्रपद", "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन"]
        if parts[0] in marathi_months:
            return "".join(parts[1:])
    return t

def build_panchang_2026():
    base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    cal_2026_path = os.path.join(base_dir, 'data', 'calendar_data_2026.json')
    out_json_path = os.path.join(base_dir, 'data', 'panchang_data_2026.json')

    with open(cal_2026_path, 'r', encoding='utf-8') as f:
        days_2026 = json.load(f)

    month_names_marathi = [
        "", "जानेवारी २०२६", "फेब्रुवारी २०२६", "मार्च २०२६", "एप्रिल २०२६", "मे २०२६", "जून २०२६",
        "जुलै २०२६", "ऑगस्ट २०२६", "सप्टेंबर २०२६", "ऑक्टोबर २०२६", "नोव्हेंबर २०२६", "डिसेंबर २०२६"
    ]

    shaka_infos = [
        "",
        "श्री शालिवाहन शके १९४७ | मार्गशीर्ष - पौष - माघ | विक्रम संवत् २०८२",
        "श्री शालिवाहन शके १९४७ | माघ - फाल्गुन | विक्रम संवत् २०८२",
        "श्री शालिवाहन शके १९४७-१९४८ | फाल्गुन - चैत्र | विक्रम संवत् २०८२-२०८३",
        "श्री शालिवाहन शके १९४८ | चैत्र - वैशाख | विक्रम संवत् २०८३",
        "श्री शालिवाहन शके १९४८ | वैशाख - ज्येष्ठ | विक्रम संवत् २०८३",
        "श्री शालिवाहन शके १९४८ | ज्येष्ठ - आषाढ | विक्रम संवत् २०८३",
        "श्री शालिवाहन शके १९४८ | आषाढ - श्रावण | विक्रम संवत् २०८३",
        "श्री शालिवाहन शके १९४८ | श्रावण - भाद्रपद | विक्रम संवत् २०८३",
        "श्री शालिवाहन शके १९४८ | भाद्रपद - आश्विन | विक्रम संवत् २०८३",
        "श्री शालिवाहन शके १९४८ | आश्विन - कार्तिक | विक्रम संवत् २०८३",
        "श्री शालिवाहन शके १९४८ | कार्तिक - मार्गशीर्ष | विक्रम संवत् २०८३",
        "श्री शालिवाहन शके १९४८ | मार्गशीर्ष - पौष | विक्रम संवत् २०८३"
    ]

    month_notes = {
        1: [
            "पौष पौर्णिमा: शनिवार दि. ३ जानेवारी",
            "पौष अमावास्या: रविवार दि. १८ जानेवारी"
        ],
        2: [
            "माघ पौर्णिमा: रविवार दि. १ फेब्रुवारी",
            "माघ अमावास्या: मंगळवार दि. १७ फेब्रुवारी"
        ],
        3: [
            "फाल्गुन पौर्णिमा (धुलिवंदन): मंगळवार दि. ३ मार्च",
            "फाल्गुन अमावास्या: बुधवार दि. १८ मार्च",
            "गुढीपाडवा (शके १९४८ नूतन संवत्सर प्रारंभ): गुरुवार दि. १९ मार्च"
        ],
        4: [
            "चैत्र पौर्णिमा (हनुमान जयंती): गुरुवार दि. २ एप्रिल",
            "चैत्र अमावास्या: शुक्रवार दि. १७ एप्रिल"
        ],
        5: [
            "वैशाख पौर्णिमा (बुद्ध पौर्णिमा): शुक्रवार दि. १ मे",
            "वैशाख अमावास्या: शनिवार दि. १६ मे",
            "ज्येष्ठ पौर्णिमा (वटपौर्णिमा): रविवार दि. ३१ मे"
        ],
        6: [
            "ज्येष्ठ अमावास्या: सोमवार दि. १५ जून",
            "आषाढ पौर्णिमा (गुरुपौर्णिमा): सोमवार दि. २९ जून"
        ],
        7: [
            "आषाढ अमावास्या (दीपपूजन): मंगळवार दि. १४ जुलै",
            "श्रावण पौर्णिमा (रक्षाबंधन / नारळी पौर्णिमा): बुधवार दि. २९ जुलै"
        ],
        8: [
            "श्रावण अमावास्या (पिठोरी अमावास्या): बुधवार दि. १२ ऑगस्ट",
            "भाद्रपद पौर्णिमा (अनंत चतुर्दशी): गुरुवार दि. २७ ऑगस्ट"
        ],
        9: [
            "भाद्रपद अमावास्या (सर्वपित्री अमावास्या): शुक्रवार दि. ११ सप्टेंबर",
            "आश्विन पौर्णिमा (कोजागरी पौर्णिमा): शनिवार दि. २६ सप्टेंबर"
        ],
        10: [
            "आश्विन अमावास्या (लक्ष्मीपूजन / दिवाळी): रविवार दि. ११ ऑक्टोबर",
            "कार्तिक पौर्णिमा (त्रिपुरारी पौर्णिमा / देवदिवाळी): रविवार दि. २५ ऑक्टोबर"
        ],
        11: [
            "कार्तिक अमावास्या: सोमवार दि. ९ नोव्हेंबर",
            "मार्गशीर्ष पौर्णिमा (दत्त जयंती): मंगळवार दि. २४ नोव्हेंबर"
        ],
        12: [
            "मार्गशीर्ष अमावास्या: बुधवार दि. ९ डिसेंबर",
            "पौष पौर्णिमा: गुरुवार दि. २४ डिसेंबर"
        ]
    }

    month_grahasthiti = {
        1: ["रवि, बुध — धनू", "चंद्र — वृषभ", "मंगळ — कर्क", "गुरु — मिथुन", "शनि — कुंभ", "राहु — मीन", "केतु — कन्या"],
        2: ["रवि, बुध — मकर", "चंद्र — सिंह", "मंगळ — कर्क", "गुरु — मिथुन", "शनि — कुंभ", "राहु — मीन", "केतु — कन्या"],
        3: ["रवि — कुंभ / मीन", "चंद्र — कन्या", "मंगळ — सिंह", "गुरु — मिथुन", "शनि — मीन", "राहु — मीन", "केतु — कन्या"],
        4: ["रवि — मेष (उच्च)", "चंद्र — तूळ", "मंगळ — सिंह", "गुरु — कर्क (उच्च)", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"],
        5: ["रवि — वृषभ", "चंद्र — वृश्चिक", "मंगळ — कन्या", "गुरु — कर्क", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"],
        6: ["रवि — मिथुन", "चंद्र — धनू", "मंगळ — कन्या", "गुरु — कर्क", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"],
        7: ["रवि — कर्क", "चंद्र — मकर", "मंगळ — तूळ", "गुरु — सिंह", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"],
        8: ["रवि — सिंह (स्वराशी)", "चंद्र — कुंभ", "मंगळ — तूळ", "गुरु — सिंह", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"],
        9: ["रवि — कन्या", "चंद्र — मीन", "मंगळ — वृश्चिक (स्वराशी)", "गुरु — सिंह", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"],
        10: ["रवि — तूळ (नीच)", "चंद्र — मेष", "मंगळ — वृश्चिक", "गुरु — कन्या", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"],
        11: ["रवि — वृश्चिक", "चंद्र — वृषभ", "मंगळ — धनू", "गुरु — कन्या", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"],
        12: ["रवि — धनू", "चंद्र — मिथुन", "मंगळ — धनू", "गुरु — कन्या", "शनि — मीन", "राहु — कुंभ", "केतु — सिंह"]
    }

    month_grahabadal = {
        1: ["दि. १४ जानेवारी: रवि ➔ मकर (मकर संक्रांती)"],
        2: ["दि. १३ फेब्रुवारी: रवि ➔ कुंभ"],
        3: ["दि. १५ मार्च: रवि ➔ मीन", "दि. १९ मार्च: गुढीपाडवा (नूतन संवत्सर)"],
        4: ["दि. १४ एप्रिल: रवि ➔ मेष (मेष संक्रांती)"],
        5: ["दि. १५ मे: रवि ➔ वृषभ"],
        6: ["दि. १५ जून: रवि ➔ मिथुन"],
        7: ["दि. १६ जुलै: रवि ➔ कर्क (कर्क संक्रांती / दक्षिणायन प्रारंभ)"],
        8: ["दि. १७ ऑगस्ट: रवि ➔ सिंह (सिंह संक्रांती)"],
        9: ["दि. १७ सप्टेंबर: रवि ➔ कन्या (कन्या संक्रांती)"],
        10: ["दि. १७ ऑक्टोबर: रवि ➔ तूळ (तूळ संक्रांती)"],
        11: ["दि. १६ नोव्हेंबर: रवि ➔ वृश्चिक (वृश्चिक संक्रांती)"],
        12: ["दि. १६ डिसेंबर: रवि ➔ धनू (धनू संक्रांती)"]
    }

    short_days = {
        "रविवार": "रवि",
        "सोमवार": "सोम",
        "मंगळवार": "मंगळ",
        "बुधवार": "बुध",
        "गुरुवार": "गुरु",
        "शुक्रवार": "शुक्र",
        "शनिवार": "शनि"
    }

    # Group days by month
    months_dict = {}
    for m in range(1, 13):
        m_days = [d for d in days_2026 if d.get('month') == m]
        panchang_day_rows = []

        for d in m_days:
            day_num = d.get('day', 1)
            day_str_marathi = to_marathi_digits(f"{day_num:02d}")
            dow_full = d.get('dayOfWeek', '')
            dow_short = short_days.get(dow_full, dow_full[:2])
            is_sun = (dow_full == "रविवार")

            festivals = []
            for k in range(1, 9):
                f_val = d.get(f"festival {k}") or d.get(f"festival{k}")
                if f_val and f_val.strip():
                    festivals.append(f_val.strip())

            nakshatra_val = d.get('nakshatra', '').strip()
            rashi_val = get_rashi_from_nakshatra(nakshatra_val)
            saur_val = get_saur_date(m, day_num)

            raw_tithi = d.get('tithi', '').strip()
            tithi_clean = clean_tithi(raw_tithi)

            row = {
                "date": d.get('date', f"2026-{m:02d}-{day_num:02d}"),
                "day": day_num,
                "dayMarathi": day_str_marathi,
                "dayOfWeek": dow_short,
                "tithi": tithi_clean,
                "tithiTime": "",
                "nakshatra": nakshatra_val,
                "nakshatraTime": "",
                "yoga": d.get('yoga', '').strip(),
                "yogaTime": "",
                "karana": d.get('karana', '').strip(),
                "karanaTime": "",
                "rashi": rashi_val,
                "sunrise": d.get('sunrise', '०६:४५'),
                "sunset": d.get('sunset', '१८:३०'),
                "saurDate": saur_val,
                "moonrise": d.get('moonrise', ''),
                "moonset": "",
                "festivals": festivals,
                "isSunday": is_sun,
                "isShubh": d.get('isShubhDiwas', False),
                "isAmavasya": d.get('isAmavasya', False),
                "isPurnima": d.get('isPurnima', False) or d.get('isPournima', False),
                "isEkadashi": d.get('isEkadashi', False),
                "isSankashti": d.get('isSankashti', False)
            }
            panchang_day_rows.append(row)

        month_obj = {
            "month": m,
            "monthName": month_names_marathi[m],
            "shakaInfo": shaka_infos[m],
            "notes": month_notes.get(m, []),
            "grahasthiti": month_grahasthiti.get(m, []),
            "grahaBadal": month_grahabadal.get(m, []),
            "days": panchang_day_rows
        }
        months_dict[str(m)] = month_obj

    panchang_doc = {
        "year": 2026,
        "mumbaiTimeNotice": "ही दिनदर्शिका मुंबई वेळेप्रमाणे आहे",
        "months": months_dict
    }

    with open(out_json_path, 'w', encoding='utf-8') as f:
        json.dump(panchang_doc, f, ensure_ascii=False, indent=2)

    total_days = sum(len(m['days']) for m in months_dict.values())
    print(f"Successfully generated {out_json_path}")
    print(f"Total months: {len(months_dict)}, Total days: {total_days}")

if __name__ == '__main__':
    build_panchang_2026()
