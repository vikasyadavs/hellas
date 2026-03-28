@echo off
echo ========================================
echo Building Smart Todo Debug APK
echo ========================================
echo.

REM Check if JAVA_HOME is set
if "%JAVA_HOME%"=="" (
    echo ERROR: JAVA_HOME is not set.
    echo Please set JAVA_HOME to your JDK 17+ installation.
    pause
    exit /b 1
)

REM Check if Android SDK is configured
if not exist "local.properties" (
    echo WARNING: local.properties not found.
    echo Creating default local.properties...
    echo sdk.dir=C:\\Users\\ADMIN\\AppData\\Local\\Android\\Sdk > local.properties
    echo Please edit local.properties if your SDK is in a different location.
    echo.
)

echo Building APK...
call gradlew.bat clean assembleDebug

if %ERRORLEVEL% neq 0 (
    echo.
    echo Build failed! Check the errors above.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Build successful!
echo ========================================
echo Debug APK location: app\build\outputs\apk\debug\app-debug.apk
echo.
echo To install on your device:
echo 1. Transfer the APK to your phone
echo 2. Enable "Install unknown apps" for your file manager/browser
echo 3. Open the APK and tap Install
echo.
echo Or use ADB:
echo adb install app\build\outputs\apk\debug\app-debug.apk
echo.
pause
