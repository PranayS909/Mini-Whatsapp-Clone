# JavaFX Setup Instructions

## Problem
JavaFX is not included in JDK 11+. You need to download and configure it separately.

## Solution

### Option 1: Download JavaFX SDK (Recommended)

1. **Download JavaFX SDK**
   - Go to: https://openjfx.io/
   - Download JavaFX SDK for your platform (Windows/Linux/Mac)
   - Choose a version compatible with your JDK (e.g., JavaFX 17 for JDK 17)

2. **Extract JavaFX**
   - Extract the downloaded ZIP file
   - Copy the `lib` folder from the extracted JavaFX SDK
   - Place it in your project as `javafx/lib/`
   
   Your structure should look like:
   ```
   Messaging_JAVA/
   ├── javafx/
   │   └── lib/
   │       ├── javafx.base.jar
   │       ├── javafx.controls.jar
   │       ├── javafx.fxml.jar
   │       ├── javafx.graphics.jar
   │       └── ... (other JavaFX JARs)
   ```

3. **Update Scripts**
   - The build and run scripts have been updated to automatically detect and use JavaFX
   - If JavaFX is in `javafx/lib/`, it will be used automatically

### Option 2: Use JavaFX via Maven (Alternative)

If you prefer using a build tool, you can add JavaFX dependencies via Maven or Gradle.

### Option 3: Use JDK with JavaFX Built-in

Some JDK distributions include JavaFX:
- **Azul Zulu JDK FX**: https://www.azul.com/downloads/?package=jdk-fx
- **BellSoft Liberica JDK Full**: https://bell-sw.com/pages/downloads/

## Verify Setup

After setting up JavaFX, run:
```bash
run.bat
```

The application should start without the "JavaFX runtime components are missing" error.

