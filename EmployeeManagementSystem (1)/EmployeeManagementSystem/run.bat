@echo off
REM ---- Compile and run the Employee Management System (Windows) ----
cd /d "%~dp0"

if not exist out mkdir out

echo Compiling Java files...
javac -d out src\*.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Is the JDK installed? Type "javac -version" to check.
    pause
    exit /b 1
)

echo Starting server...
REM  lib\* adds the MySQL connector jar to the classpath
java -cp "out;lib\*" Main
pause
