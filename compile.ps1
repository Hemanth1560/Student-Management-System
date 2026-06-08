# Student Management System - PowerShell Compiler
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host " Student Management System - Compiler" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

# Create bin directory if it doesn't exist
if (-not (Test-Path "bin")) {
    New-Item -ItemType Directory -Path "bin" | Out-Null
}

# Compile all Java files
$sourceFiles = @(
    "src\com\edutrack\models\*.java",
    "src\com\edutrack\data\*.java",
    "src\com\edutrack\utils\*.java",
    "src\com\edutrack\ui\*.java",
    "src\com\edutrack\App.java"
)

Write-Host "Compiling Java files..." -ForegroundColor Yellow

# Use javac with all files at once
$allFiles = Get-ChildItem -Path $sourceFiles -Recurse | Select-Object -ExpandProperty FullName
& javac -d bin $allFiles

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "==========================================" -ForegroundColor Green
    Write-Host "  Compilation Successful!" -ForegroundColor Green
    Write-Host "==========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Run the application with:" -ForegroundColor White
    Write-Host "  java -cp bin com.edutrack.App" -ForegroundColor Cyan
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "==========================================" -ForegroundColor Red
    Write-Host "  COMPILATION FAILED" -ForegroundColor Red
    Write-Host "==========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "Make sure JDK is installed and 'javac' is in your PATH." -ForegroundColor Yellow
    Write-Host ""
}

Read-Host "Press Enter to exit"
