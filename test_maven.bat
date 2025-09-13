@echo off
cd /d "%~dp0"
mvn -v
echo.
echo Testing Maven build...
mvn clean install -N
pause
