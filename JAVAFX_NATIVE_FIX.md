# JavaFX Graphics Initialization Fix

## Problem
If you see the error:
```
Graphics Device initialization failed for :  d3d, sw
Error initializing QuantumRenderer: no suitable pipeline found
```

This means JavaFX cannot find its native graphics libraries.

## Solution

### Option 1: Add JavaFX Native Libraries (Recommended)

The JavaFX SDK includes a `bin` folder with native DLL files (Windows) or .so files (Linux/Mac). You need to copy this folder:

1. **Locate the `bin` folder** in your extracted JavaFX SDK
2. **Copy the entire `bin` folder** to your project:
   ```
   Messaging_JAVA/
   ├── javafx/
   │   ├── lib/        (already there)
   │   └── bin/        (copy this folder)
   │       ├── javafx_font.dll
   │       ├── javafx_graphics.dll
   │       └── ... (other DLL files)
   ```

3. **Run the application again** - the script will automatically detect and use the native libraries

### Option 2: Use Updated Run Script

The run scripts have been updated to:
- Add `javafx.graphics` module (required for rendering)
- Add `--enable-native-access=javafx.graphics` flag
- Automatically detect and use the `bin` folder if present

### Option 3: Alternative - Use JavaFX from Maven/Gradle

If you continue having issues, consider using a build tool like Maven or Gradle which handles JavaFX dependencies and native libraries automatically.

## Verification

After adding the `bin` folder, run:
```bash
run.bat
```

You should see:
```
JavaFX found in javafx\lib\
JavaFX native libraries found in javafx\bin\
```

And the application should start without graphics errors.

