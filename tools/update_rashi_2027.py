import json
import os

jan_rashi_option2 = {
    1: "तूळ",
    2: "तूळ",
    3: "तूळ (१४.५९ नं. वृश्चिक)",
    4: "वृश्चिक",
    5: "वृश्चिक (०७.२५ नं. धनू)",
    6: "धनू",
    7: "धनू",
    8: "धनू (१५.५८ नं. मकर)",
    9: "मकर",
    10: "मकर (२८.३४ नं. कुंभ)",
    11: "कुंभ",
    12: "कुंभ",
    13: "कुंभ (१९.३९ नं. मीन)",
    14: "मीन",
    15: "मीन (२३.५० नं. मेष)",
    16: "मेष",
    17: "मेष (२८.२१ नं. वृषभ)",
    18: "वृषभ",
    19: "वृषभ (२९.३७ नं. मिथुन)",
    20: "मिथुन",
    21: "मिथुन (२९.०९ नं. कर्क)",
    22: "कर्क",
    23: "कर्क (२८.५२ नं. सिंह)",
    24: "सिंह",
    25: "सिंह (२०.४४ नं. कन्या)",
    26: "कन्या",
    27: "कन्या",
    28: "कन्या (१२.०७ नं. तूळ)",
    29: "तूळ",
    30: "तूळ (२१.२१ नं. वृश्चिक)",
    31: "वृश्चिक"
}

def calc_rashi_fallback(nak):
    nak = nak.strip() if nak else ''
    if any(x in nak for x in ['अश्विनी', 'भरणी', 'कृत्तिका']): return 'मेष'
    if any(x in nak for x in ['रोहिणी', 'मृगशीर्ष', 'मृग']): return 'वृषभ'
    if any(x in nak for x in ['आर्द्रा', 'पुनर्वसु']): return 'मिथुन'
    if any(x in nak for x in ['पुष्य', 'आश्लेषा']): return 'कर्क'
    if any(x in nak for x in ['मघा', 'पूर्वा फाल्गुनी', 'पू.फाल्गुनी']): return 'सिंह'
    if any(x in nak for x in ['उत्तरा फाल्गुनी', 'उ.फाल्गुनी', 'हस्त']): return 'कन्या'
    if any(x in nak for x in ['चित्रा', 'स्वाती', 'विशाखा']): return 'तूळ'
    if any(x in nak for x in ['अनुराधा', 'ज्येष्ठा']): return 'वृश्चिक'
    if any(x in nak for x in ['मूळ', 'पूर्वाषाढा']): return 'धनु'
    if any(x in nak for x in ['उत्तराषाढा', 'श्रवण']): return 'मकर'
    if any(x in nak for x in ['धनिष्ठा', 'शततारका']): return 'कुंभ'
    if any(x in nak for x in ['पूर्वाभाद्रपदा', 'पू.भाद्रपदा', 'उत्तराभाद्रपदा', 'उ.भाद्रपदा', 'रेवती']): return 'मीन'
    return 'मेष'

def update_json_with_rashi():
    json_path = os.path.join(os.path.dirname(__file__), '..', 'data', 'calendar_data_2027.json')
    with open(json_path, 'r', encoding='utf-8') as f:
        data = json.load(f)

    updated_data = []
    for item in data:
        month = item.get('month', 1)
        day = item.get('day', 1)

        # Decide rashi
        if month == 1 and day in jan_rashi_option2:
            rashi_val = jan_rashi_option2[day]
        else:
            rashi_val = calc_rashi_fallback(item.get('nakshatra', ''))

        # Insert 'rashi' right after 'karana' or before festivals
        new_item = {}
        for k, v in item.items():
            new_item[k] = v
            if k == 'karana':
                new_item['rashi'] = rashi_val
        if 'rashi' not in new_item:
            new_item['rashi'] = rashi_val

        updated_data.append(new_item)

    with open(json_path, 'w', encoding='utf-8') as f:
        json.dump(updated_data, f, ensure_ascii=False, indent=2)

    print(f"Successfully updated 'rashi' field for all {len(updated_data)} days in {json_path}")

if __name__ == '__main__':
    update_json_with_rashi()
