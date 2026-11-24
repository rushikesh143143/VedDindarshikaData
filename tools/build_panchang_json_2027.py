import json
import os

def build_panchang():
    extracted_path = os.path.join(os.path.dirname(__file__), 'jan_panchang_extracted.md')
    cal_2027_path = os.path.join(os.path.dirname(__file__), '..', 'data', 'calendar_data_2027.json')
    out_json_path = os.path.join(os.path.dirname(__file__), '..', 'data', 'panchang_data_2027.json')

    with open(cal_2027_path, 'r', encoding='utf-8') as f:
        cal_data = json.load(f)

    # Map by date string YYYY-MM-DD
    cal_by_date = {d['date']: d for d in cal_data}

    with open(extracted_path, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    table_lines = [l.strip() for l in lines if l.strip().startswith('|') and not l.strip().startswith('| :')]
    # skip header
    data_rows = table_lines[1:]

    days = []
    for row in data_rows:
        parts = [p.strip().replace('**', '') for p in row.split('|')[1:-1]]
        if len(parts) < 14:
            continue

        date_num_marathi = parts[0]
        # convert marathi digit to int
        marathi_digits = '०१२३४५६७८९'
        date_num_str = ''.join(str(marathi_digits.index(c)) if c in marathi_digits else c for c in date_num_marathi)
        date_num = int(date_num_str)
        date_iso = f"2027-01-{date_num:02d}"

        day_cal = cal_by_date.get(date_iso, {})

        # Collect festivals
        festivals = []
        for k in range(1, 9):
            fest = day_cal.get(f"festival {k}") or day_cal.get(f"festival{k}")
            if fest and fest.strip():
                festivals.append(fest.strip())

        day_dict = {
            "date": date_iso,
            "day": date_num,
            "dayMarathi": date_num_marathi,
            "dayOfWeek": parts[1],
            "tithi": parts[2],
            "tithiTime": parts[3],
            "nakshatra": parts[4],
            "nakshatraTime": parts[5],
            "yoga": parts[6],
            "yogaTime": parts[7],
            "karana": parts[8],
            "karanaTime": parts[9],
            "rashi": parts[10],
            "sunrise": parts[11],
            "sunset": parts[12],
            "saurDate": parts[13],
            "moonrise": day_cal.get("moonrise", ""),
            "moonset": day_cal.get("moonset", ""),
            "festivals": festivals,
            "isSunday": (parts[1] == "रवि"),
            "isShubh": day_cal.get("isShubhDiwas", False),
            "isAmavasya": day_cal.get("isAmavasya", False),
            "isPurnima": day_cal.get("isPurnima", False) or day_cal.get("isPournima", False),
            "isEkadashi": day_cal.get("isEkadashi", False),
            "isSankashti": day_cal.get("isSankashti", False)
        }
        days.append(day_dict)

    month_1 = {
        "month": 1,
        "monthName": "जानेवारी २०२७",
        "shakaInfo": "श्री शालिवाहन शके १९४८ | मार्गशीर्ष - पौष - माघ | विक्रम संवत् २०८३",
        "notes": [
            "मार्गशीर्ष अमावास्या: प्रारंभ - बुध. दि. ६ जानेवारी रात्री ११.१३ | समाप्ती - गुरु. दि. ७ जानेवारी उत्तररात्री ०१.५३ (२५.५३)",
            "पौष पौर्णिमा: प्रारंभ - गुरु. दि. २१ जानेवारी रात्री ०९.३० | समाप्ती - शुक्र. दि. २२ जानेवारी सायं. ०५.४७ (१७.४७)"
        ],
        "grahasthiti": [
            "रवि, बुध — धनू",
            "चंद्र, शुक्र — तूळ",
            "मंगळ, गुरु — सिंह",
            "शनि, नेपच्यून — मीन",
            "हर्षल — वृषभ",
            "प्लूटो — मकर"
        ],
        "grahaBadal": [
            "दि. १ जानेवारी: शुक्र ➔ वृश्चिक",
            "दि. ९ जानेवारी: बुध ➔ मकर",
            "दि. १४ जानेवारी: रवि ➔ मकर (मकर संक्रांती)",
            "दि. २४ जानेवारी: गुरु(व) ➔ कर्क",
            "दि. २७ जानेवारी: बुध ➔ कुंभ",
            "दि. २९ जानेवारी: शुक्र ➔ धनू"
        ],
        "days": days
    }

    panchang_doc = {
        "year": 2027,
        "mumbaiTimeNotice": "ही दिनदर्शिका मुंबई वेळेप्रमाणे आहे",
        "months": {
            "1": month_1
        }
    }

    with open(out_json_path, 'w', encoding='utf-8') as f:
        json.dump(panchang_doc, f, ensure_ascii=False, indent=2)

    print(f"Successfully generated {out_json_path} with {len(days)} days for January 2027.")

if __name__ == '__main__':
    build_panchang()
