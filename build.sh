#!/bin/bash

echo "Building Encrypted Messaging System..."

# Create output directory
mkdir -p out

# Check for JavaFX
JAVAFX_PATH=""
if [ -f "javafx/lib/javafx.controls.jar" ]; then
    JAVAFX_PATH="javafx/lib/*"
    echo "JavaFX found in javafx/lib/"
else
    echo "Warning: JavaFX not found in javafx/lib/"
    echo "Please download JavaFX SDK from https://openjfx.io/"
    echo "See JAVAFX_SETUP.md for instructions"
fi

# Build classpath
CP="lib/*"
if [ -n "$JAVAFX_PATH" ]; then
    CP="$CP:$JAVAFX_PATH"
fi

# Compile Java files with Java 17 target for compatibility
# --release 17 ensures compatibility with Java 17+ runtimes
javac --release 17 -cp "$CP" -d out src/main/java/com/messaging/database/*.java \
    src/main/java/com/messaging/crypto/*.java \
    src/main/java/com/messaging/message/*.java \
    src/main/java/com/messaging/ui/*.java

if [ $? -eq 0 ]; then
    echo "Build successful!"
    echo "Run the application with: ./run.sh"
else
    echo "Build failed!"
    exit 1
fi

