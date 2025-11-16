@echo off
echo Starting Encrypted Messaging System...

REM Check if compiled
if not exist "out\com\messaging\ui\MessagingApp.class" (
    echo Application not compiled. Running build...
    call build.bat
)

REM Check for JavaFX
set JAVAFX_PATH=
if exist "javafx\lib\javafx.controls.jar" (
    set JAVAFX_PATH=javafx\lib\*
    echo JavaFX found in javafx\lib\
) else (
    echo ERROR: JavaFX not found!
    echo.
    echo Please download JavaFX SDK from https://openjfx.io/
    echo Extract it and place the lib folder in javafx\lib\
    echo See JAVAFX_SETUP.md for detailed instructions
    echo.
    pause
    exit /b 1
)

REM Build classpath
set CP=out;lib\*;%JAVAFX_PATH%

REM Check for JavaFX bin folder (native libraries)
set JAVAFX_BIN=
if exist "javafx\bin" (
    set JAVAFX_BIN=javafx\bin
    echo JavaFX native libraries found in javafx\bin\
)

REM Usage: run.bat [your_name] [other_name] [supabase_url] [supabase_key]
REM Examples:
REM   run.bat Alice Bob https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
REM   run.bat Bob Alice https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
REM   run.bat (will show dialogs to enter names and Supabase credentials)

REM Run the application with JavaFX modules
REM Add javafx.graphics module and enable native access
if defined JAVAFX_BIN (
    java --module-path "javafx\lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics --enable-native-access=javafx.graphics -Djava.library.path="%JAVAFX_BIN%" -cp "%CP%" com.messaging.ui.MessagingApp %*
) else (
    java --module-path "javafx\lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics --enable-native-access=javafx.graphics -cp "%CP%" com.messaging.ui.MessagingApp %*
)

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application failed to start. Check the error messages above.
    pause
)

