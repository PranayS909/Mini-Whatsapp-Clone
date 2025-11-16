# Java Version Compatibility Fix

## Problem

If you see this error:
```
UnsupportedClassVersionError: com/messaging/ui/MessagingApp has been compiled by a more recent version of the Java Runtime (class file version 68.0), this version of the Java Runtime only recognizes class file versions up to 67.0
```

This means:
- **Device 1** compiled the code with Java 24 (class file version 68.0)
- **Device 2** is running Java 23 or earlier (only supports up to version 67.0)

## Solution

### Option 1: Rebuild on Device 1 (Recommended)

The build scripts have been updated to target Java 17 for compatibility. Rebuild the project:

**On Device 1** (the one that compiled it):
```bash
# Windows
build.bat

# Linux/Mac
./build.sh
```

Then **copy the entire `out` folder** from Device 1 to Device 2:
```bash
# Copy out folder to Device 2
# Replace paths as needed
```

### Option 2: Rebuild on Device 2

**On Device 2**, rebuild the project:
```bash
# Windows
build.bat

# Linux/Mac
./build.sh
```

This will compile the code with Device 2's Java version.

### Option 3: Update Java on Device 2

If Device 2 has Java 23 or earlier, update it to Java 24 or later:
- Download from: https://www.oracle.com/java/technologies/downloads/
- Or use OpenJDK: https://adoptium.net/

## Java Version Compatibility

| Java Version | Class File Version | Supported By |
|--------------|-------------------|--------------|
| Java 17 | 61.0 | Java 17+ |
| Java 21 | 65.0 | Java 21+ |
| Java 23 | 67.0 | Java 23+ |
| Java 24 | 68.0 | Java 24+ |

The updated build scripts now target **Java 17** (class file version 61.0), which is compatible with:
- Java 17
- Java 21
- Java 23
- Java 24+

This ensures maximum compatibility across devices.

## Verification

Check your Java version on both devices:
```bash
java -version
javac -version
```

Both should show Java 17 or higher for compatibility.

## Notes

- The `--release 17` flag ensures the compiled code works on Java 17+ runtimes
- If you need to support older Java versions, change `--release 17` to the appropriate version
- Both devices should ideally have Java 17 or higher installed

