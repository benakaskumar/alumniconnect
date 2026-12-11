@echo off
setlocal
setlocal EnableDelayedExpansion
cd /d "%~dp0"

set "JAVAC_CMD=javac"
set "JAVA_CMD=java"

where javac >nul 2>nul
if errorlevel 1 (
    if exist "C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot\bin\javac.exe" (
        set "JAVAC_CMD=C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot\bin\javac.exe"
        set "JAVA_CMD=C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot\bin\java.exe"
    )
)

echo [1/2] Compiling Servlets and Web application...
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
(for /r src %%i in (*.java) do (
    set "f=%%i"
    set "f=!f:\=/!"
    echo "!f!"
)) > sources.txt
"%JAVAC_CMD%" -encoding UTF-8 -cp "lib/*;." -d out @sources.txt
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

echo [2/2] Starting Servlet Engine (ServletRunner)...
"%JAVA_CMD%" -cp "lib/*;out;." servlet.ServletRunner 8080
pause
