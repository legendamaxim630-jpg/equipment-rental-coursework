
@echo off
chcp 65001 > nul
title Equipment Rental System

echo ======================================
echo       EQUIPMENT RENTAL SYSTEM
echo ======================================
echo.

echo [1/2] Запуск сервера Tomcat...
set goy=%~dp0
start "Tomcat Server" cmd /k "cd /d %goy%apache-tomcat-9.0.124\bin && catalina.bat run"

echo Очікування запуску сервера...
timeout /t 8 /nobreak > nul

echo.
echo [2/2] Запуск JavaFX-клієнта...


cd /d "%goy%client"

call mvn javafx:run

echo.
echo Роботу клієнта завершено.
pause
