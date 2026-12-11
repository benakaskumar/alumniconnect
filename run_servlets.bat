@echo off
setlocal
cd /d "%~dp0"

if exist "AlumniNetworkingSystem\Phase3_Web_HTML_CSS_XML\run_servlets.bat" (
    cd AlumniNetworkingSystem\Phase3_Web_HTML_CSS_XML
    call run_servlets.bat
) else if exist "Phase3_Web_HTML_CSS_XML\run_servlets.bat" (
    cd Phase3_Web_HTML_CSS_XML
    call run_servlets.bat
) else (
    echo Error: Could not locate Phase3_Web_HTML_CSS_XML\run_servlets.bat
    pause
)
