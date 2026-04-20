@echo off
echo ============================================
echo  Office Supply Management System
echo  Complete Project Generator (All 4 Phases)
echo ============================================
echo.
cd /d "%~dp0"

echo [Phase 1] Design docs already created (design-document.md, sequence-diagram.md, api-contract.md)
echo.
echo [Phase 2+3] Generating backend code + test suite...
python generate_project.py
if errorlevel 1 (
    py generate_project.py
    if errorlevel 1 (
        python3 generate_project.py
    )
)

echo.
echo ============================================
echo [Phase 4] Building and running tests...
echo ============================================
cd office-supply-mgmt
echo.
echo Running: mvn clean test
call mvn clean test
echo.
echo ============================================
echo Generating test coverage report...
echo ============================================
call mvn jacoco:report
echo.
echo ============================================
echo  ALL PHASES COMPLETE!
echo  Test report: office-supply-mgmt\target\site\jacoco\index.html
echo  To start app: cd office-supply-mgmt ^&^& mvn spring-boot:run
echo  Then open: http://localhost:8080
echo ============================================
pause
