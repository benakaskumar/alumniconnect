@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

set "JAVAC_CMD=javac"
set "JAR_CMD=jar"

where javac >nul 2>nul
if errorlevel 1 (
    if exist "C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot\bin\javac.exe" (
        set "JAVAC_CMD=C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot\bin\javac.exe"
        set "JAR_CMD=C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot\bin\jar.exe"
    )
)

echo [1/4] Compiling Java source files...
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

echo [2/4] Preparing distribution directory...
if not exist dist mkdir dist
if not exist dist\data mkdir dist\data
copy /y data\* dist\data\ >nul 2>&1

echo [3/4] Creating manifest and packaging executable JAR...
echo Main-Class: app.Main> dist\manifest.txt
echo Class-Path: .>> dist\manifest.txt
"%JAR_CMD%" cfm dist\AlumniNetworkingSystem.jar dist\manifest.txt -C out .

echo [4/4] Creating deployment launcher...
(
echo @echo off
echo java -jar AlumniNetworkingSystem.jar
echo pause
) > dist\run-app.bat

echo ==============================================================
echo Build ^& Packaging Successful!
echo Executable JAR created at: dist\AlumniNetworkingSystem.jar
echo To run: double click dist\run-app.bat or run.bat
echo ==============================================================
pause
