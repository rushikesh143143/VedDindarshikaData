import json
import os
from openpyxl import Workbook
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter

def convert_json_to_excel():
    json_path = os.path.join(os.path.dirname(__file__), '..', 'data', 'calendar_data_2027.json')
    excel_path = os.path.join(os.path.dirname(__file__), '..', 'data', 'calendar_data_2027.xlsx')

    with open(json_path, 'r', encoding='utf-8') as f:
        data = json.load(f)

    if not data:
        print("JSON data is empty!")
        return

    wb = Workbook()
    ws = wb.active
    ws.title = "Calendar 2027"

    headers = list(data[0].keys())
    ws.append(headers)

    # Header styling
    header_font = Font(name="Calibri", size=11, bold=True, color="FFFFFF")
    header_fill = PatternFill(start_color="800000", end_color="800000", fill_type="solid") # Maroon
    header_alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)

    thin_border = Border(
        left=Side(style='thin', color='DDDDDD'),
        right=Side(style='thin', color='DDDDDD'),
        top=Side(style='thin', color='DDDDDD'),
        bottom=Side(style='thin', color='DDDDDD')
    )

    for col_num, header in enumerate(headers, 1):
        cell = ws.cell(row=1, column=col_num)
        cell.font = header_font
        cell.fill = header_fill
        cell.alignment = header_alignment

    # Row data
    for row_idx, item in enumerate(data, 2):
        row_values = []
        for h in headers:
            val = item.get(h, "")
            row_values.append(val)
        ws.append(row_values)

        for col_num in range(1, len(headers) + 1):
            cell = ws.cell(row=row_idx, column=col_num)
            cell.border = thin_border
            if isinstance(cell.value, bool):
                cell.alignment = Alignment(horizontal="center", vertical="center")
            elif isinstance(cell.value, (int, float)):
                cell.alignment = Alignment(horizontal="center", vertical="center")
            else:
                cell.alignment = Alignment(vertical="center")

    # Freeze header row
    ws.freeze_panes = "A2"

    # Set column widths
    for col in ws.columns:
        max_len = 0
        col_letter = get_column_letter(col[0].column)
        for cell in col:
            val_str = str(cell.value or '')
            if len(val_str) > max_len:
                max_len = len(val_str)
        # Add safety margin
        ws.column_dimensions[col_letter].width = min(max(max_len + 3, 10), 50)

    wb.save(excel_path)
    print(f"Successfully created: {excel_path} ({len(data)} rows)")

if __name__ == '__main__':
    convert_json_to_excel()
