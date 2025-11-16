# Encrypted Messaging Prototype

A simple encrypted messaging system built with Java, JavaFX, and Supabase. This prototype demonstrates encrypted communication between two fixed users (Person 1 and Person 2) using RSA key exchange and AES encryption.

**NEW: Supabase Cloud Backend!** The app now uses Supabase (PostgreSQL) as the cloud database backend, making it much easier to use across devices without network configuration or MySQL setup. See [SUPABASE_SETUP.md](SUPABASE_SETUP.md) for detailed setup instructions.

## Features

- **RSA Key Exchange**: Secure handshake for generating shared symmetric keys
- **AES Encryption**: All messages are encrypted before storage
- **Single User Interface**: Each device runs for one user (Person 1 or Person 2)
- **Inter-Device Messaging**: Communicate across different devices via Supabase cloud database
- **Real-time Updates**: Messages refresh automatically every 2 seconds
- **Supabase Backend**: Encrypted messages and keys stored in cloud PostgreSQL database
- **No Installation Required**: No MySQL setup needed - just Supabase credentials

## Prerequisites

1. **Java Development Kit (JDK) 11 or higher**
   - **Important**: JavaFX is NOT included in JDK 11+ and must be downloaded separately
   - See [JAVAFX_SETUP.md](JAVAFX_SETUP.md) for detailed JavaFX installation instructions

2. **JavaFX SDK** (Required)
   - Download from: https://openjfx.io/
   - Extract and place the `lib` folder in `javafx/lib/` in the project root
   - See [JAVAFX_SETUP.md](JAVAFX_SETUP.md) for step-by-step instructions

3. **Supabase Account** (Free tier available)
   - Sign up at https://supabase.com/
   - Create a new project
   - Get your Project URL and API key from Settings → API
   - No installation or local database setup required!

## Setup Instructions

### 1. Create Supabase Project

1. Go to https://supabase.com/ and sign up/login
2. Click "New Project"
3. Fill in project details and wait for it to be created
4. Go to **Settings** → **API**
5. Copy your **Project URL** and **anon public key**

### 2. Create Database Tables

1. In Supabase dashboard, go to **SQL Editor**
2. Click **New Query**
3. Copy and paste the contents of `sql/supabase_schema.sql`
4. Click **Run** (or press F5)
5. Tables will be created automatically

### 3. Configure Application

The app will ask for Supabase credentials when you run it, or you can provide them via command line:
```bash
run.bat person1 https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 4. Setup JavaFX (Required!)

**This step is mandatory!** JavaFX is not included in JDK 11+.

1. Download JavaFX SDK from: https://openjfx.io/
   - Choose the version matching your JDK (e.g., JavaFX 17 for JDK 17)
   - Download the Windows/Linux/Mac SDK (not the jmods)

2. Extract the downloaded ZIP file

3. Copy the `lib` folder from the extracted JavaFX SDK

4. Create `javafx` folder in your project root

5. Place the `lib` folder inside `javafx/` so you have:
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

6. See [JAVAFX_SETUP.md](JAVAFX_SETUP.md) for detailed instructions and alternatives

### 5. Compile and Run

#### Option A: Using Command Line

**Compile:**
```bash
# Windows
javac -cp "lib/*" -d out src/main/java/com/messaging/**/*.java

# Linux/Mac
javac -cp "lib/*" -d out src/main/java/com/messaging/**/*.java
```

**Run:**

**Single Device (Testing)**:
```bash
# Windows - Run two instances in separate terminals
run.bat person1 localhost
run.bat person2 localhost

# Linux/Mac
./run.sh person1 localhost
./run.sh person2 localhost
```

**Inter-Device (Production)**:
```bash
# Device 1 (Person 1) - replace with your Supabase URL and key
run.bat person1 https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

# Device 2 (Person 2) - use same Supabase URL and key
run.bat person2 https://xxxxx.supabase.co eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**With Dialogs (Interactive)**:
```bash
# Windows
run.bat

# Linux/Mac  
./run.sh
```

See [SUPABASE_SETUP.md](SUPABASE_SETUP.md) for detailed Supabase setup instructions.

#### Option B: Using an IDE (IntelliJ IDEA, Eclipse, etc.)

1. Import the project
2. Set the main class to `com.messaging.ui.MessagingApp`
3. Run the application (it will prompt for Supabase credentials)

## Project Structure

```
Messaging_JAVA/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── messaging/
│                   ├── database/
│                   │   └── DatabaseConnector.java
│                   ├── crypto/
│                   │   ├── RSAUtil.java
│                   │   └── AESUtil.java
│                   ├── handshake/
│                   │   └── HandshakeManager.java
│                   ├── message/
│                   │   └── MessageController.java
│                   └── ui/
│                       └── MessagingApp.java
├── sql/
│   └── schema.sql
├── lib/
│   └── mysql-connector-j-8.x.x.jar
└── README.md
```

## How It Works

### 1. Initialization
- On startup, the system:
  - Creates server RSA key pair (if not exists)
  - Creates RSA key pairs for Person 1 and Person 2 (if not exists)
  - Performs handshake to generate shared AES symmetric key
  - Stores all keys in the database

### 2. Sending Messages
- User types a message in their chat panel
- Message is encrypted using AES with the shared symmetric key
- Encrypted message is stored in both Person 1 and Person 2 tables (in Supabase)
- UI refreshes automatically to show new messages from both users
- Messages sent from one device appear on the other device within 2 seconds

### 3. Message Storage
- Messages are stored as encrypted text data in Supabase (PostgreSQL)
- Each message record includes:
  - `sender_id`: Who sent the message
  - `receiver_id`: Who received the message
  - `encrypted_message`: The encrypted message data
  - `timestamp`: When the message was sent

### 4. Security Model
- **Server**: Stores only its public key (never private keys)
- **Users**: Store their own public/private key pairs
- **Shared Key**: Generated during handshake, stored in both user tables
- **Messages**: Always encrypted before storage, decrypted only for display

## Database Schema

- **server_table**: Server's RSA public key
- **person1_table**: Person 1's keys, shared key, and messages
- **person2_table**: Person 2's keys, shared key, and messages

## Troubleshooting

### Supabase Connection Failed
- Check your internet connection
- Verify Supabase URL and API key are correct
- Ensure Supabase project is active (not paused)
- Check that tables were created (run `sql/supabase_schema.sql` in Supabase SQL Editor)

### JavaFX Not Found / "JavaFX runtime components are missing"
- **JavaFX is NOT included in JDK 11+** - you must download it separately
- Download JavaFX SDK from https://openjfx.io/
- Extract and place the `lib` folder in `javafx/lib/` in the project root
- See [JAVAFX_SETUP.md](JAVAFX_SETUP.md) for detailed instructions
- Alternative: Use a JDK distribution that includes JavaFX (e.g., Azul Zulu JDK FX)

### Compilation Errors
- Ensure all source files are in the correct package structure
- Check that you're using JDK 11 or higher
- Rebuild the project: `build.bat` (Windows) or `./build.sh` (Linux/Mac)

## Supabase Setup

For detailed Supabase setup instructions, see [SUPABASE_SETUP.md](SUPABASE_SETUP.md) for:
- Creating a Supabase project
- Setting up database tables
- Getting API credentials
- Troubleshooting connection issues

## Notes

- This is a **prototype** for demonstration purposes
- The handshake is simplified for educational use
- In production, use more sophisticated key exchange protocols
- Private keys are stored in the database (not recommended for production)
- Messages are stored in both user tables for simplicity
- Supabase free tier has rate limits (500 requests/minute) - sufficient for testing
- For production, implement proper Row Level Security (RLS) policies in Supabase
- Consider using Supabase Auth for user authentication in production

## License

This is a demonstration project for educational purposes.

