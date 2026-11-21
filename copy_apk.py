import shutil
import os

src = r"D:\MyProjects\MarathiCalendar\app\build\outputs\apk\debug\app-debug.apk"
dst_desktop = r"C:\Users\chede appliances\Desktop\MarathiCalendar.apk"
dst_root = r"D:\MyProjects\MarathiCalendar\MarathiCalendar-debug.apk"

if os.path.exists(src):
    shutil.copy2(src, dst_desktop)
    shutil.copy2(src, dst_root)
    print("Copied successfully to Desktop and Root!")
else:
    print("Source APK not found:", src)
