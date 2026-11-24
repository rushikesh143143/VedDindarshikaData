import json
import os
import openpyxl

def convert_excel_to_json():
    excel_path = os.path.join(os.path.dirname(__file__), '..', 'data', 'calendar_data_2027.xlsx')
    json_path = os.path.join(os.path.dirname(__file__), '..', 'data', 'calendar_data_2027.json')

    if not os.path.exists(excel_path):
        print(f"Error: Excel file not found at {excel_path}")
        return

    wb = openpyxl.load_workbook(excel_path, data_only=True)
    ws = wb.active

    rows = list(ws.iter_rows(values_only=True))
    if not rows or len(rows) < 2:
        print("Excel file does not have enough rows!")
        return

    headers = [str(h).strip() if h is not None else "" for h in rows[0]]

    # Define boolean and integer fields to ensure exact types
    bool_fields = {"isHoliday", "isShubhDiwas", "isSankashti", "isEkadashi", "isPournima", "isAmavasya"}
    int_fields = {"day", "month", "year", "dayOfWeekIndex"}

    json_data = []

    for row in rows[1:]:
        # Skip completely empty rows
        if not any(cell is not None and str(cell).strip() != "" for cell in row):
            continue

        item = {}
        for h, val in zip(headers, row):
            if not h:
                continue

            if h in bool_fields:
                if val is None or val == "":
                    item[h] = False
                elif isinstance(val, bool):
                    item[h] = val
                elif isinstance(val, (int, float)):
                    item[h] = bool(val)
                elif isinstance(val, str):
                    val_lower = val.strip().lower()
                    item[h] = val_lower in ("true", "1", "yes", "होय", "हो")
                else:
                    item[h] = False
            elif h in int_fields:
                if val is None or val == "":
                    item[h] = 0
                else:
                    try:
                        item[h] = int(float(val))
                    except (ValueError, TypeError):
                        item[h] = 0
            else:
                if val is None:
                    item[h] = ""
                else:
                    item[h] = str(val).strip()

        json_data.append(item)

    with open(json_path, 'w', encoding='utf-8') as f:
        json.dump(json_data, f, ensure_ascii=False, indent=2)

    print(f"Successfully converted Excel back to JSON: {json_path} ({len(json_data)} days)")

if __name__ == '__main__':
    convert_excel_to_json()
