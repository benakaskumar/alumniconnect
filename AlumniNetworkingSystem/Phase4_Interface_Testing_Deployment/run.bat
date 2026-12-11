@echo off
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

if exist "dist\AlumniNetworkingSystem.jar" (
    "%JAVA_CMD%" -jar dist\AlumniNetworkingSystem.jar
) else (
    if not exist out mkdir out
    (for /r src %%i in (*.java) do (
        set "f=%%i"
        set "f=!f:\=/!"
        echo "!f!"
    )) > sources.txt
    "%JAVAC_CMD%" -encoding UTF-8 -d out @sources.txt
    if errorlevel 1 (
        echo Compilation failed.
        pause
        exit /b 1
    )
    "%JAVA_CMD%" -cp out app.Main
)
pause
