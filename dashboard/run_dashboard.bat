@echo off
chcp 65001 > nul
title Ved Dindarshika Admin Dashboard Server
cd /d "%~dp0"
echo ========================================================
echo    वेद दिनदर्शिका - ॲडमिन डॅशबोर्ड (Local Server)
echo ========================================================
echo.

netstat -ano | findstr ":8080 " | findstr "LISTENING" >nul 2>nul
if %ERRORLEVEL% equ 0 (
    echo [OK] लोकल सर्व्हर आधीच पोर्ट 8080 वर चालू आहे.
    echo ब्राउझर उघडत आहे: http://localhost:8080
    start http://localhost:8080
    echo कृपया हे विंडो बंद करू शकता किंवा तसेच ठेवू शकता.
    pause
    exit /b 0
)

echo सर्व्हर सुरू होत आहे: http://localhost:8080
echo कृपया ही विंडो बंद करू नका...
echo.
start http://localhost:8080

where py >nul 2>nul
if %ERRORLEVEL% equ 0 (
    py -m http.server 8080 --directory "%~dp0"
    goto end
)

where python >nul 2>nul
if %ERRORLEVEL% equ 0 (
    python -m http.server 8080 --directory "%~dp0"
    goto end
)

echo [टीप] Python आढळले नाही, थेट index.html उघडत आहे...
start "" "%~dp0index.html"

:end
pause
