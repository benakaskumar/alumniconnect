# PowerShell Runner for Java Servlets Web Engine
Set-Location $PSScriptRoot

$targetDir = "$PSScriptRoot\AlumniNetworkingSystem\Phase3_Web_HTML_CSS_XML"
if (-not (Test-Path $targetDir)) {
    $targetDir = "$PSScriptRoot\Phase3_Web_HTML_CSS_XML"
}

if (Test-Path "$targetDir\run_servlets.bat") {
    Set-Location $targetDir
    cmd.exe /c "run_servlets.bat"
} else {
    Write-Host "Error: Could not locate Phase3_Web_HTML_CSS_XML\run_servlets.bat" -ForegroundColor Red
}

