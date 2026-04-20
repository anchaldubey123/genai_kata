@echo off
cd /d C:\Users\AnchalDubey\Desktop\GenAI
echo Attempting to generate Office Supply Management System project...
echo.
echo Method 1: Using Python directly...
python generate_project.py
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Project generated successfully!
    goto END
)
echo.
echo Method 2: Using py launcher...
py generate_project.py
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Project generated successfully!
    goto END
)
echo.
echo Method 3: Using Node.js setup script...
node setup-project.js
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ Project setup complete!
    goto END
)
echo.
echo ❌ All methods failed. Please ensure Python or Node.js is installed.
:END
pause
