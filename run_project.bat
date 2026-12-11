@echo off
setlocal
cd /d "%~dp0"

set "BASE_DIR=%~dp0"
if exist "%~dp0AlumniNetworkingSystem\Phase1_CoreSetup" (
    set "BASE_DIR=%~dp0AlumniNetworkingSystem\"
)

:MENU
cd /d "%~dp0"
cls
echo =============================================================
echo      COLLEGE ALUMNI NETWORKING SYSTEM - MASTER LAUNCHER
echo =============================================================
echo   [1] Phase 1: Core Setup (Console Registration ^& Validation)
echo   [2] Phase 2: Packages ^& Reliability (Interactive Console CLI)
echo   [3] Phase 3: Web App (HTML5/CSS3/XML Web Server on :8080)
echo   [4] Phase 4: Desktop GUI Application (Swing User Interface)
echo   [5] Run Phase 4 Automated Test Suite (18 Tests)
echo   [6] Build Phase 4 Standalone Executable JAR
echo   [7] Run Java Servlets Web Engine (ServletRunner)
echo   [0] Exit
echo =============================================================
set /p choice="Select an option (0-7): "

if "%choice%"=="1" (
    cd /d "%BASE_DIR%Phase1_CoreSetup"
    call run.bat
    goto MENU
)
if "%choice%"=="2" (
    cd /d "%BASE_DIR%Phase2_Packages"
    call run.bat
    goto MENU
)
if "%choice%"=="3" (
    cd /d "%BASE_DIR%Phase3_Web_HTML_CSS_XML"
    call run.bat
    goto MENU
)
if "%choice%"=="4" (
    cd /d "%BASE_DIR%Phase4_Interface_Testing_Deployment"
    call run.bat
    goto MENU
)
if "%choice%"=="5" (
    cd /d "%BASE_DIR%Phase4_Interface_Testing_Deployment"
    call test.bat
    goto MENU
)
if "%choice%"=="6" (
    cd /d "%BASE_DIR%Phase4_Interface_Testing_Deployment"
    call package.bat
    goto MENU
)
if "%choice%"=="7" (
    cd /d "%BASE_DIR%Phase3_Web_HTML_CSS_XML"
    call run_servlets.bat
    goto MENU
)
if "%choice%"=="0" exit /b 0

echo Invalid choice.
pause
goto MENU
