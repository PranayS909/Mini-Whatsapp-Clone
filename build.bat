@echo off
echo Building Encrypted Messaging System...

REM Create output directory
if not exist "out" mkdir out

REM Check for JavaFX
set JAVAFX_PATH=
if exist "javafx\lib\javafx.controls.jar" (
    set JAVAFX_PATH=javafx\lib\*
    echo JavaFX found in javafx\lib\
) else (
    echo Warning: JavaFX not found in javafx\lib\
    echo Please download JavaFX SDK from https://openjfx.io/
    echo See JAVAFX_SETUP.md for instructions
)

REM Build classpath
set CP=lib\*
if defined JAVAFX_PATH (
    set CP=%CP%;%JAVAFX_PATH%
)

REM Compile Java files with Java 17 target for compatibility
REM --release 17 ensures compatibility with Java 17+ runtimes
javac --release 17 -cp "%CP%" -d out src/main/java/com/messaging/database/*.java src/main/java/com/messaging/crypto/*.java src/main/java/com/messaging/message/*.java src/main/java/com/messaging/ui/*.java

if %ERRORLEVEL% EQU 0 (
    echo Build successful!
    echo Run the application with: run.bat
) else (
    echo Build failed!
    pause
)

