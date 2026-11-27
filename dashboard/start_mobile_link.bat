@echo off
chcp 65001 > nul
title Ved Dindarshika Mobile Live Link
cd /d "%~dp0"
echo ========================================================
echo    वेद दिनदर्शिका - मोबाईल लाईव्ह लिंक (Cloudflare Tunnel)
echo ========================================================
echo.
netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo लोकल सर्व्हर सुरू करत आहे...
    start /b py -m http.server 8080 --directory "%~dp0"
    timeout /t 2 >nul
)
echo सुरक्षित HTTPS मोबाईल लिंक सुरू करत आहे...
echo खाली दिसणारी 'https://....trycloudflare.com' लिंक तुमच्या मोबाईलमध्ये उघडा!
echo.
"%~dp0cloudflared.exe" tunnel --url http://localhost:8080
pause
