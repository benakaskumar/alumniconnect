# PowerShell Runner for Alumni Networking System
Set-Location $PSScriptRoot

Write-Host "=============================================================" -ForegroundColor Cyan
Write-Host "     COLLEGE ALUMNI NETWORKING SYSTEM - MASTER LAUNCHER" -ForegroundColor Cyan
Write-Host "=============================================================" -ForegroundColor Cyan
Write-Host "  [1] Phase 1: Core Setup (Console Registration & Validation)"
Write-Host "  [2] Phase 2: Packages & Reliability (Interactive Console CLI)"
Write-Host "  [3] Phase 3: Web App (HTML5/CSS3/XML Web Server on :8080)"
Write-Host "  [4] Phase 4: Desktop GUI Application (Swing User Interface)"
Write-Host "  [5] Run Phase 4 Automated Test Suite (18 Tests)"
Write-Host "  [6] Build Phase 4 Standalone Executable JAR"
Write-Host "  [7] Run Java Servlets Web Engine"
Write-Host "  [0] Exit"
Write-Host "=============================================================" -ForegroundColor Cyan

$choice = Read-Host "Select an option (0-7)"

switch ($choice) {
    "1" { & "$PSScriptRoot\AlumniNetworkingSystem\Phase1_CoreSetup\run.bat" }
    "2" { & "$PSScriptRoot\AlumniNetworkingSystem\Phase2_Packages\run.bat" }
    "3" { & "$PSScriptRoot\AlumniNetworkingSystem\Phase3_Web_HTML_CSS_XML\run.bat" }
    "4" { & "$PSScriptRoot\AlumniNetworkingSystem\Phase4_Interface_Testing_Deployment\run.bat" }
    "5" { & "$PSScriptRoot\AlumniNetworkingSystem\Phase4_Interface_Testing_Deployment\test.bat" }
    "6" { & "$PSScriptRoot\AlumniNetworkingSystem\Phase4_Interface_Testing_Deployment\package.bat" }
    "7" { & "$PSScriptRoot\AlumniNetworkingSystem\Phase3_Web_HTML_CSS_XML\run_servlets.bat" }
    Default { Write-Host "Exiting." }
}

