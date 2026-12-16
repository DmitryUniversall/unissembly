@echo off
setlocal
cd /d "%~dp0"
set "gradle=gradle"
if exist gradle\wrapper\gradle-wrapper.jar set "gradle=gradlew.bat"
call %gradle% -q installDist
if errorlevel 1 exit /b 1
call build\install\unissembly\bin\unissembly.bat %*
