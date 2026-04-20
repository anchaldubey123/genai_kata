@echo off
echo Running all tests with coverage...
echo.
cd /d "%~dp0"
call mvn clean test
echo.
echo Coverage report: target\site\jacoco\index.html
pause
