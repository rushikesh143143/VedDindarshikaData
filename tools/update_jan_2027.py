import json
import os

# Exact data from the Mahalakshmi Calendar January 2027 photo
jan_panchang_data = [
    # 01
    {
        "date": "2027-01-01",
        "marathiMonth": "मार्गशीर्ष",
        "tithi": "मार्गशीर्ष कृ. ९",
        "nakshatra": "चित्रा",
        "yoga": "अतिगंड",
        "karana": "वणिज",
        "sunrise": "०७:१४",
        "sunset": "१८:१०"
    },
    # 02
    {
        "date": "2027-01-02",
        "marathiMonth": "मार्गशीर्ष",
        "tithi": "मार्गशीर्ष कृ. १०",
        "nakshatra": "स्वाती",
        "yoga": "सुकर्मा",
        "karana": "बव",
        "sunrise": "०७:१४",
        "sunset": "१८:११"
    },
    # 03
    {
        "date": "2027-01-03",
        "marathiMonth": "मार्गशीर्ष",
        "tithi": "मार्गशीर्ष कृ. ११",
        "nakshatra": "विशाखा",
        "yoga": "धृती",
        "karana": "कौलव",
        "sunrise": "०७:१४",
        "sunset": "१८:१२"
    },
    # 04
    {
        "date": "2027-01-04",
        "marathiMonth": "मार्गशीर्ष",
        "tithi": "मार्गशीर्ष कृ. १२",
        "nakshatra": "अनुराधा",
        "yoga": "शूल",
        "karana": "गर",
        "sunrise": "०७:१५",
        "sunset": "१८:१२"
    },
    # 05
    {
        "date": "2027-01-05",
        "marathiMonth": "मार्गशीर्ष",
        "tithi": "मार्गशीर्ष कृ. १३",
        "nakshatra": "ज्येष्ठा",
        "yoga": "गंड",
        "karana": "गर",
        "sunrise": "०७:१५",
        "sunset": "१८:१३"
    },
    # 06
    {
        "date": "2027-01-06",
        "marathiMonth": "मार्गशीर्ष",
        "tithi": "मार्गशीर्ष कृ. १४",
        "nakshatra": "मूळ",
        "yoga": "वृद्धि",
        "karana": "विष्टी",
        "sunrise": "०७:१५",
        "sunset": "१८:१३"
    },
    # 07
    {
        "date": "2027-01-07",
        "marathiMonth": "मार्गशीर्ष",
        "tithi": "मार्गशीर्ष कृ. ३० (अमावास्या)",
        "nakshatra": "पूर्वाषाढा",
        "yoga": "ध्रुव",
        "karana": "चतुष्पाद",
        "sunrise": "०७:१५",
        "sunset": "१८:१४",
        "isAmavasya": True
    },
    # 08
    {
        "date": "2027-01-08",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. १",
        "nakshatra": "पूर्वाषाढा",
        "yoga": "व्याघात",
        "karana": "किंस्तुघ्न",
        "sunrise": "०७:१६",
        "sunset": "१८:१५"
    },
    # 09
    {
        "date": "2027-01-09",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. २",
        "nakshatra": "उत्तराषाढा",
        "yoga": "हर्षण",
        "karana": "बालव",
        "sunrise": "०७:१६",
        "sunset": "१८:१५"
    },
    # 10
    {
        "date": "2027-01-10",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ३",
        "nakshatra": "श्रवण",
        "yoga": "वज्र",
        "karana": "तैतिल",
        "sunrise": "०७:१६",
        "sunset": "१८:१६"
    },
    # 11
    {
        "date": "2027-01-11",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ३",
        "nakshatra": "धनिष्ठा",
        "yoga": "सिद्धि",
        "karana": "वणिज",
        "sunrise": "०७:१६",
        "sunset": "१८:१७"
    },
    # 12
    {
        "date": "2027-01-12",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ४",
        "nakshatra": "शततारका",
        "yoga": "व्यतीपात",
        "karana": "बव",
        "sunrise": "०७:१६",
        "sunset": "१८:१७"
    },
    # 13
    {
        "date": "2027-01-13",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ५",
        "nakshatra": "पू.भाद्रपदा",
        "yoga": "वरीयान",
        "karana": "कौलव",
        "sunrise": "०७:१६",
        "sunset": "१८:१८"
    },
    # 14
    {
        "date": "2027-01-14",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ६",
        "nakshatra": "उ.भाद्रपदा",
        "yoga": "परिघ",
        "karana": "गर",
        "sunrise": "०७:१६",
        "sunset": "१८:१९"
    },
    # 15
    {
        "date": "2027-01-15",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ७",
        "nakshatra": "रेवती",
        "yoga": "शिव",
        "karana": "विष्टी",
        "sunrise": "०७:१६",
        "sunset": "१८:१९"
    },
    # 16
    {
        "date": "2027-01-16",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ८",
        "nakshatra": "अश्विनी",
        "yoga": "सिद्ध",
        "karana": "बालव",
        "sunrise": "०७:१६",
        "sunset": "१८:२०"
    },
    # 17
    {
        "date": "2027-01-17",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ९",
        "nakshatra": "भरणी",
        "yoga": "साध्य",
        "karana": "तैतिल",
        "sunrise": "०७:१६",
        "sunset": "१८:२१"
    },
    # 18
    {
        "date": "2027-01-18",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. १०",
        "nakshatra": "कृत्तिका",
        "yoga": "शुभ",
        "karana": "वणिज",
        "sunrise": "०७:१६",
        "sunset": "१८:२१"
    },
    # 19
    {
        "date": "2027-01-19",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. ११/१२",
        "nakshatra": "रोहिणी",
        "yoga": "ब्रह्मा",
        "karana": "बव",
        "sunrise": "०७:१६",
        "sunset": "१८:२२",
        "isEkadashi": True
    },
    # 20
    {
        "date": "2027-01-20",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. १३",
        "nakshatra": "मृग",
        "yoga": "ऐंद्र",
        "karana": "कौलव",
        "sunrise": "०७:१६",
        "sunset": "१८:२२"
    },
    # 21
    {
        "date": "2027-01-21",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. १४",
        "nakshatra": "आर्द्रा",
        "yoga": "वैधृति",
        "karana": "गर",
        "sunrise": "०७:१६",
        "sunset": "१८:२३"
    },
    # 22
    {
        "date": "2027-01-22",
        "marathiMonth": "पौष",
        "tithi": "पौष शु. १५ (पौर्णिमा)",
        "nakshatra": "पुनर्वसु",
        "yoga": "विष्कंभ",
        "karana": "विष्टी",
        "sunrise": "०७:१६",
        "sunset": "१८:२४",
        "isPournima": True
    },
    # 23
    {
        "date": "2027-01-23",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. १",
        "nakshatra": "पुष्य",
        "yoga": "प्रीती",
        "karana": "तैतिल",
        "sunrise": "०७:१६",
        "sunset": "१८:२४"
    },
    # 24
    {
        "date": "2027-01-24",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. २",
        "nakshatra": "मघा",
        "yoga": "सौभाग्य",
        "karana": "वणिज",
        "sunrise": "०७:१६",
        "sunset": "१८:२५"
    },
    # 25
    {
        "date": "2027-01-25",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. ३/४",
        "nakshatra": "पू.फाल्गुनी",
        "yoga": "शोभन",
        "karana": "बव",
        "sunrise": "०७:१५",
        "sunset": "१८:२५",
        "isSankashti": True
    },
    # 26
    {
        "date": "2027-01-26",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. ५",
        "nakshatra": "उ.फाल्गुनी",
        "yoga": "अतिगंड",
        "karana": "कौलव",
        "sunrise": "०७:१५",
        "sunset": "१८:२६"
    },
    # 27
    {
        "date": "2027-01-27",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. ६",
        "nakshatra": "हस्त",
        "yoga": "सुकर्मा",
        "karana": "गर",
        "sunrise": "०७:१५",
        "sunset": "१८:२६"
    },
    # 28
    {
        "date": "2027-01-28",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. ७",
        "nakshatra": "चित्रा",
        "yoga": "धृती",
        "karana": "विष्टी",
        "sunrise": "०७:१५",
        "sunset": "१८:२७"
    },
    # 29
    {
        "date": "2027-01-29",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. ८",
        "nakshatra": "स्वाती",
        "yoga": "शूल",
        "karana": "बालव",
        "sunrise": "०७:१५",
        "sunset": "१८:२७"
    },
    # 30
    {
        "date": "2027-01-30",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. ९",
        "nakshatra": "विशाखा",
        "yoga": "गंड",
        "karana": "तैतिल",
        "sunrise": "०७:१५",
        "sunset": "१८:२८"
    },
    # 31
    {
        "date": "2027-01-31",
        "marathiMonth": "पौष",
        "tithi": "पौष कृ. १०",
        "nakshatra": "अनुराधा",
        "yoga": "वृद्धि",
        "karana": "वणिज",
        "sunrise": "०७:१५",
        "sunset": "१८:२९"
    }
]

def update_january():
    json_path = os.path.join(os.path.dirname(__file__), '..', 'data', 'calendar_data_2027.json')
    with open(json_path, 'r', encoding='utf-8') as f:
        data = json.load(f)

    panchang_by_date = {item['date']: item for item in jan_panchang_data}

    updated_count = 0
    for day in data:
        d = day.get('date')
        if d in panchang_by_date:
            p = panchang_by_date[d]
            for key, val in p.items():
                if key != "date":
                    day[key] = val
            updated_count += 1

    with open(json_path, 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=2)

    print(f"Successfully updated {updated_count} days in {json_path}")

if __name__ == '__main__':
    update_january()
