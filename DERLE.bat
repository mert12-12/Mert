@echo off
cd /d "%~dp0"
java -version >nul 2>&1
if errorlevel 1 (
  echo Java bulunamadi. Once JDK 21 kur: https://adoptium.net
  pause
  exit /b 1
)
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo DERLEME BASARISIZ. Yukaridaki hatayi Claude'a gonder.
  pause
  exit /b 1
)
echo.
echo Hazir: build\libs\light-1.0.0.jar
start "" "build\libs"
pause
