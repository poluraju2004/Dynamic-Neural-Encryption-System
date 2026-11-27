@echo off
setlocal
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven was not found. Install Apache Maven 3.9+ and add it to PATH.
  pause
  exit /b 1
)
mvn clean package
if errorlevel 1 (
  echo Build failed. Check the messages above.
  pause
  exit /b 1
)
java -jar target\DyNES-Java-3.0.0.jar
