@echo off
setlocal
cd /d "%~dp0"
set "DEMO_JAVA=java"
if defined JAVA_HOME set "DEMO_JAVA=%JAVA_HOME%\bin\java.exe"
if exist "C:\Program Files\Java\jdk-22\bin\java.exe" set "DEMO_JAVA=C:\Program Files\Java\jdk-22\bin\java.exe"
if not exist "target\saigonbite-0.2.0.jar" (
 echo Build first using Build.ps1, or mvn package.
 pause
 exit /b 1
)
echo Open http://localhost:8080 in your browser after startup.
echo Press Ctrl+C to stop SaigonBite.
"%DEMO_JAVA%" -jar target\saigonbite-0.2.0.jar
pause
