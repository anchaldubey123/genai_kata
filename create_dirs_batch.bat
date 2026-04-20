@echo off
cd /d C:\Users\AnchalDubey\Desktop\GenAI

REM Create the base directory
if not exist office-supply-mgmt mkdir office-supply-mgmt
cd office-supply-mgmt

REM Create all subdirectories
mkdir src\main\java\com\officesupply\config
mkdir src\main\java\com\officesupply\model
mkdir src\main\java\com\officesupply\dto
mkdir src\main\java\com\officesupply\repository
mkdir src\main\java\com\officesupply\service
mkdir src\main\java\com\officesupply\controller
mkdir src\main\java\com\officesupply\exception
mkdir src\main\java\com\officesupply\factory
mkdir src\main\resources\templates\admin
mkdir src\main\resources\templates\employee
mkdir src\main\resources\templates\fragments
mkdir src\main\resources\static\css
mkdir src\test\java\com\officesupply

echo All directories created successfully!
