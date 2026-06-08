@echo off
echo ==========================================
echo  Student Management System - Compiler
echo ==========================================
echo.

if not exist bin mkdir bin

echo Compiling models...
javac -d bin src\com\edutrack\models\*.java
if errorlevel 1 goto error

echo Compiling data...
javac -d bin src\com\edutrack\data\*.java
if errorlevel 1 goto error

echo Compiling utils...
javac -d bin src\com\edutrack\utils\*.java
if errorlevel 1 goto error

echo Compiling UI...
javac -d bin src\com\edutrack\ui\*.java
if errorlevel 1 goto error

echo Compiling main app...
javac -d bin -cp bin src\com\edutrack\App.java
if errorlevel 1 goto error

echo.
echo ==========================================
echo  Compilation Successful!
echo ==========================================
echo.
echo Run the application with:
echo   java -cp bin com.edutrack.App
echo.
pause
exit /b 0

:error
echo.
echo ==========================================
echo  COMPILATION FAILED
echo ==========================================
echo Make sure JDK is installed and 'javac' is in your PATH.
echo.
pause
exit /b 1
