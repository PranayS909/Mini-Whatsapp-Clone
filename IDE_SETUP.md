# IDE Setup for JavaFX

## If you see "The import javafx cannot be resolved" error:

### For VS Code / Cursor:

1. **Reload the IDE window:**
   - Press `Ctrl+Shift+P` (or `Cmd+Shift+P` on Mac)
   - Type "Reload Window" and select it
   - This will reload the Java extension with the new classpath settings

2. **Verify Java Extension is installed:**
   - Install "Extension Pack for Java" if not already installed
   - This includes the Java Language Support

3. **Check the configuration:**
   - The `.vscode/settings.json` file should reference JavaFX libraries
   - The `.classpath` file should list all JavaFX JARs

4. **If still not working:**
   - Open Command Palette (`Ctrl+Shift+P`)
   - Run "Java: Clean Java Language Server Workspace"
   - Reload the window again

### For IntelliJ IDEA:

1. Right-click on the project → "Open Module Settings"
2. Go to "Libraries"
3. Click "+" → "Java"
4. Navigate to `javafx/lib` and select all JAR files
5. Click "OK" and apply changes

### For Eclipse:

1. Right-click project → "Properties"
2. Go to "Java Build Path" → "Libraries"
3. Click "Add External JARs"
4. Select all JARs from `javafx/lib`
5. Click "Apply and Close"

## Note:

The build scripts (`build.bat` / `run.bat`) work independently of the IDE and will compile/run correctly even if the IDE shows errors. The IDE errors are just for code completion and don't affect the actual compilation.

