@echo off
echo Starting Office Supply Management System...
echo.
cd /d "%~dp0"
call mvn spring-boot:run
pause
