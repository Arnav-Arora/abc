@echo off
setlocal
cd /d "%~dp0"
if not defined ANDROID_HOME set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk
if not defined ANDROID_SDK_ROOT set ANDROID_SDK_ROOT=%ANDROID_HOME%
if not exist "%ANDROID_HOME%\platforms\android-35" (
  echo Android SDK Platform 35 is missing.
  echo Open Android Studio ^> Tools ^> SDK Manager and install Android SDK Platform 35,
  echo then run this file again.
  pause
  exit /b 1
)
call gradlew.bat assembleDebug
if errorlevel 1 (
  echo APK build failed. Check Android Studio / Gradle setup and try again.
  pause
  exit /b 1
)
if not exist "%~dp0app\build\outputs\apk\debug\app-debug.apk" (
  echo Build finished but app-debug.apk was not found.
  pause
  exit /b 1
)
copy /y "%~dp0app\build\outputs\apk\debug\app-debug.apk" "%~dp0STUDYHQ-debug.apk" >nul
echo.
echo APK created:
echo %~dp0STUDYHQ-debug.apk
echo You can send this APK to your Android tablet using WhatsApp as a Document.
pause
