import json

def convert_calendar_data(src_path, dst_path, year):
    with open(src_path, 'r', encoding='utf-8') as f:
        data = json.load(f)

    converted_list = []

    for item in data:
        date_str = item.get("date", "")
        day_num = item.get("day", 1)
        month_num = item.get("month", 1)
        year_num = item.get("year", year)
        day_of_week = item.get("dayOfWeek", "")
        day_of_week_index = item.get("dayOfWeekIndex", 1)
        is_holiday = item.get("isHoliday", False)

        notes = item.get("specialNotes", "")
        raw_fests = item.get("festivals") or []
        holiday_reason = item.get("holidayReason", "")

        # Check shubh diwas
        shubh_val = item.get("shubhDivas") or item.get("isShubhDiwas") or False
        is_shubh = bool(shubh_val and str(shubh_val).strip() not in ("", "false", "False", "0"))
        if any("शुभ" in s or "मुहूर्त" in s for s in [notes, holiday_reason] + raw_fests):
            is_shubh = True

        marathi_month = item.get("marathiMonth", "")

        # Format tithi like "पौष शु. १३"
        raw_tithi = item.get("tithi", "")
        raw_paksha = item.get("paksha", "")
        if "शु." in raw_tithi or "व." in raw_tithi or "कृ." in raw_tithi:
            formatted_tithi = raw_tithi
        else:
            p_prefix = "शु." if "शुक्ल" in raw_paksha else "व."
            tithi_map = {
                "प्रतिपदा": "१", "द्वितीया": "२", "तृतीया": "३", "चतुर्थी": "४", "पंचमी": "५",
                "षष्ठी": "६", "सप्तमी": "७", "अष्टमी": "८", "नवमी": "९", "दशमी": "१०",
                "एकादशी": "११", "द्वादशी": "१२", "त्रयोदशी": "१३", "चतुर्दशी": "१४",
                "पौर्णिमा": "पौर्णिमा", "अमावस्या": "अमावास्या", "अमावास्या": "अमावास्या"
            }
            mapped_t = tithi_map.get(raw_tithi, raw_tithi)
            if mapped_t in ("पौर्णिमा", "अमावास्या"):
                formatted_tithi = f"{marathi_month} {mapped_t}"
            else:
                formatted_tithi = f"{marathi_month} {p_prefix} {mapped_t}".strip()

        nakshatra = item.get("nakshatra", "")
        yoga = item.get("yoga", "")
        karana = item.get("karana", "")

        # Collect festivals
        fest_list = []
        if notes:
            parts = [p.strip() for p in notes.split(",") if p.strip()]
            for p in parts:
                if p not in fest_list:
                    fest_list.append(p)

        for rf in raw_fests:
            if rf and rf.strip() and rf.strip() not in fest_list:
                fest_list.append(rf.strip())

        if holiday_reason and holiday_reason not in ("रविवार सुट्टी", "") and holiday_reason not in fest_list:
            fest_list.append(holiday_reason)

        # Pad or slice to 8 festivals
        fests = [""] * 8
        for i in range(min(8, len(fest_list))):
            fests[i] = fest_list[i]

        sunrise = item.get("sunrise", "०६:४५")
        sunset = item.get("sunset", "१८:३०")
        moonrise = item.get("moonrise", "")

        is_sankashti = item.get("isSankashti", False)
        is_ekadashi = item.get("isEkadashi", False)
        is_purnima = item.get("isPurnima", False)
        is_amavasya = item.get("isAmavasya", False)

        # Specific accuracy for November 2026 based on user Kalnirnay screenshot
        if year_num == 2026 and month_num == 11:
            if day_num == 1:
                is_shubh = True
                fests[0] = "भानुसप्तमी"
                fests[1] = "कालाष्टमी"
                fests[2] = "कराष्टमी"
            elif day_num == 8:
                fests[0] = "नरक चतुर्दशी"
                fests[1] = "लक्ष्मीपूजन"
                fests[2] = "दर्श अमावास्या"
            elif day_num == 9:
                fests[0] = "अभ्यंगस्नान"
                fests[1] = "सोमवती अमावास्या"
            elif day_num == 10:
                fests[0] = "बलिप्रतिपदा"
                fests[1] = "दीपावली पाडवा"
                fests[2] = "विक्रम संवत २०८३"
            elif day_num == 11:
                is_shubh = True
                fests[0] = "भाऊबीज"
                fests[1] = "यमद्वितीया"
                fests[2] = "चंद्रदर्शन"
            elif day_num == 15:
                is_shubh = True
                fests[0] = "बिरसा मुंडा जयंती"
            elif day_num == 16:
                is_shubh = True
                fests[0] = "जलाराम जयंती"
                fests[1] = "महालय समाप्ती"
            elif day_num == 17:
                is_shubh = True
                fests[0] = "दुर्गाष्टमी"
                fests[1] = "गोपाष्टमी"
            elif day_num == 20:
                is_ekadashi = True
                fests[0] = "प्रबोधिनी स्मार्त एकादशी"
                fests[1] = "विष्णू प्रबोधोत्सव"
            elif day_num == 21:
                is_ekadashi = True
                is_shubh = True
                fests[0] = "भागवत एकादशी"
                fests[1] = "तुलसीविवाहारंभ"
                fests[2] = "पंढरपूर यात्रा"
            elif day_num == 24:
                is_purnima = True
                fests[0] = "त्रिपुरारी पौर्णिमा"
                fests[1] = "गुरु नानक जयंती"
            elif day_num in (25, 26, 29):
                is_shubh = True
            elif day_num in (27, 28):
                is_sankashti = True
                if day_num == 27:
                    fests[0] = "संकष्ट चतुर्थी"
                    moonrise = "रात्री ०८:५९"
                else:
                    fests[0] = "महात्मा फुले पुण्यतिथी"

        entry = {
            "date": date_str,
            "day": day_num,
            "month": month_num,
            "year": year_num,
            "dayOfWeek": day_of_week,
            "dayOfWeekIndex": day_of_week_index,
            "isHoliday": is_holiday,
            "isShubhDiwas": is_shubh,
            "marathiMonth": marathi_month,
            "tithi": formatted_tithi,
            "nakshatra": nakshatra,
            "yoga": yoga,
            "karana": karana,
            "festival 1": fests[0],
            "festival 2": fests[1],
            "festival 3": fests[2],
            "festival 4": fests[3],
            "festival 5": fests[4],
            "festival 6": fests[5],
            "festival 7": fests[6],
            "festival 8": fests[7],
            "sunrise": sunrise,
            "sunset": sunset,
            "moonrise": moonrise,
            "isSankashti": is_sankashti,
            "isEkadashi": is_ekadashi,
            "isPurnima": is_purnima,
            "isAmavasya": is_amavasya
        }
        converted_list.append(entry)

    with open(dst_path, 'w', encoding='utf-8') as f:
        json.dump(converted_list, f, ensure_ascii=False, indent=2)
    print(f"Done: {dst_path} has {len(converted_list)} items")

convert_calendar_data(
    r"D:\MyProjects\MarathiCalendar\app\src\main\assets\calendar_data_2026.json",
    r"D:\MyProjects\MarathiCalendar\app\src\main\assets\calendar_data_2026.json",
    2026
)

convert_calendar_data(
    r"D:\MyProjects\MarathiCalendar\app\src\main\assets\calendar_data_2027.json",
    r"D:\MyProjects\MarathiCalendar\app\src\main\assets\calendar_data_2027.json",
    2027
)
