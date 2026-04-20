@echo off
REM Create office supply management project directory structure

cd C:\Users\AnchalDubey\Desktop\GenAI

REM Create the main base directory
mkdir office-supply-mgmt

REM Create Java source directories
mkdir office-supply-mgmt\src\main\java\com\officesupply\config
mkdir office-supply-mgmt\src\main\java\com\officesupply\model
mkdir office-supply-mgmt\src\main\java\com\officesupply\dto
mkdir office-supply-mgmt\src\main\java\com\officesupply\repository
mkdir office-supply-mgmt\src\main\java\com\officesupply\service
mkdir office-supply-mgmt\src\main\java\com\officesupply\controller
mkdir office-supply-mgmt\src\main\java\com\officesupply\exception
mkdir office-supply-mgmt\src\main\java\com\officesupply\factory

REM Create resources directories
mkdir office-supply-mgmt\src\main\resources\templates\admin
mkdir office-supply-mgmt\src\main\resources\templates\employee
mkdir office-supply-mgmt\src\main\resources\templates\fragments
mkdir office-supply-mgmt\src\main\resources\static\css

REM Create test directories
mkdir office-supply-mgmt\src\test\java\com\officesupply

echo Directory structure created successfully!
echo.
echo Directory tree:
tree office-supply-mgmt /A
