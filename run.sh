#!/bin/bash

echo "Starting Encrypted Messaging System..."

# Check if compiled
if [ ! -f "out/com/messaging/ui/MessagingApp.class" ]; then
    echo "Application not compiled. Running build..."
    ./build.sh
fi

# Check for JavaFX
if [ ! -f "javafx/lib/javafx.controls.jar" ]; then
    echo "ERROR: JavaFX not found!"
    echo ""
    echo "Please download JavaFX SDK from https://openjfx.io/"
    echo "Extract it and place the lib folder in javafx/lib/"
    echo "See JAVAFX_SETUP.md for detailed instructions"
    echo ""
    exit 1
fi

echo "JavaFX found in javafx/lib/"

# Build classpath
CP="out:lib/*:javafx/lib/*"

# Usage: ./run.sh [your_name] [other_name] [supabase_url] [supabase_key]
# Examples:
#   ./run.sh Alice Bob https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
#   ./run.sh Bob Alice https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
#   ./run.sh (will show dialogs to enter names and Supabase credentials)

# Check for JavaFX bin folder (native libraries)
JAVAFX_BIN=""
if [ -d "javafx/bin" ]; then
    JAVAFX_BIN="javafx/bin"
    echo "JavaFX native libraries found in javafx/bin/"
    export LD_LIBRARY_PATH="$JAVAFX_BIN:$LD_LIBRARY_PATH"
    java --module-path "javafx/lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics --enable-native-access=javafx.graphics -Djava.library.path="$JAVAFX_BIN" -cp "$CP" com.messaging.ui.MessagingApp "$@"
else
    # Run without explicit native library path (may work if libraries are in system path)
    java --module-path "javafx/lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics --enable-native-access=javafx.graphics -cp "$CP" com.messaging.ui.MessagingApp "$@"
fi

if [ $? -ne 0 ]; then
    echo ""
    echo "Application failed to start. Check the error messages above."
    exit 1
fi

