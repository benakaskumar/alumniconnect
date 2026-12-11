@echo off
setlocal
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

"%JAVAC_CMD%" Alumni.java Validation.java Main.java
if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)
"%JAVA_CMD%" Main
pause
