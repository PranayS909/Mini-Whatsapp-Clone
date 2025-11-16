# Quick Setup Checklist

Follow these steps to get the Encrypted Messaging System running:

## ✅ Prerequisites Check

- [ ] Java JDK 11 or higher installed (`java -version`)
- [ ] **JavaFX SDK downloaded** (REQUIRED - not included in JDK 11+)
- [ ] MySQL Server installed and running
- [ ] MySQL JDBC Driver downloaded

## ✅ Database Setup

1. [ ] Start MySQL server
2. [ ] Run the schema script:
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
   Or manually execute `sql/schema.sql` in MySQL Workbench

## ✅ Project Configuration

1. [ ] Create `lib` folder in project root
2. [ ] Download MySQL JDBC driver (mysql-connector-j-8.x.x.jar)
3. [ ] Place the JAR file in the `lib` folder
4. [ ] **Setup JavaFX** (MANDATORY):
   - Download JavaFX SDK from https://openjfx.io/
   - Extract the ZIP file
   - Create `javafx` folder in project root
   - Copy the `lib` folder from extracted JavaFX to `javafx/lib/`
   - Verify `javafx/lib/javafx.controls.jar` exists
5. [ ] (Optional) Edit `DatabaseConnector.java` if your MySQL credentials differ

## ✅ Build and Run

### Windows:
```bash
build.bat
run.bat
```

### Linux/Mac:
```bash
chmod +x build.sh run.sh
./build.sh
./run.sh
```

### Manual:
```bash
# Compile
javac -cp "lib/*" -d out src/main/java/com/messaging/**/*.java

# Run
java -cp "out;lib/*" com.messaging.ui.MessagingApp
# (Use : instead of ; on Linux/Mac)
```

## ✅ Verify

- [ ] Application window opens
- [ ] Status shows "System initialized successfully"
- [ ] Two chat panels visible (Person 1 and Person 2)
- [ ] Can send messages from both panels
- [ ] Messages appear on both sides

## Troubleshooting

- **Database connection failed**: Check MySQL is running and credentials in `DatabaseConnector.java`
- **JavaFX not found / "JavaFX runtime components are missing"**: 
  - JavaFX is NOT included in JDK 11+ - you MUST download it separately
  - Download from https://openjfx.io/ and place in `javafx/lib/`
  - See `JAVAFX_SETUP.md` for detailed instructions
- **Class not found**: Verify MySQL JDBC driver is in `lib` folder and included in classpath

