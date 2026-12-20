@echo off
setlocal
set APP_HOME=%~dp0
set GRADLE_VERSION=8.7
if defined GRADLE_HOME if exist "%GRADLE_HOME%\bin\gradle.bat" (
  call "%GRADLE_HOME%\bin\gradle.bat" -p "%APP_HOME%" %*
  exit /b %ERRORLEVEL%
)
where gradle >nul 2>nul
if %ERRORLEVEL%==0 (
  call gradle -p "%APP_HOME%" %*
  exit /b %ERRORLEVEL%
)
set CACHE_DIR=%USERPROFILE%\.gradle\studyhq-gradle-%GRADLE_VERSION%
if not exist "%CACHE_DIR%\gradle-%GRADLE_VERSION%\bin\gradle.bat" (
  echo Downloading Gradle %GRADLE_VERSION% (one-time setup)...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; New-Item -ItemType Directory -Force -Path '%CACHE_DIR%' | Out-Null; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%CACHE_DIR%\gradle.zip'; Expand-Archive -Path '%CACHE_DIR%\gradle.zip' -DestinationPath '%CACHE_DIR%' -Force"
  if errorlevel 1 exit /b 1
)
call "%CACHE_DIR%\gradle-%GRADLE_VERSION%\bin\gradle.bat" -p "%APP_HOME%" %*
exit /b %ERRORLEVEL%
