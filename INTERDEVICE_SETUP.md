# Inter-Device Messaging Setup Guide

This application now supports messaging between different devices. Each device runs the app for one user, and they communicate through a shared MySQL database.

## Architecture

- **Single User Per Device**: Each device runs the app for either Person 1 or Person 2
- **Centralized Database**: Both devices connect to the same MySQL database server
- **Real-time Updates**: Messages refresh every 2 seconds by polling the database
- **Secure Encryption**: All messages are encrypted using AES with shared symmetric keys

## Prerequisites

1. **MySQL Server**: Must be accessible from both devices (can be on one device or a separate server)
2. **Network Access**: Both devices must be able to connect to the MySQL server over the network
3. **Database Setup**: The database schema must be set up on the MySQL server

## Setup Instructions

### Step 1: Configure MySQL for Network Access

On the device/server running MySQL:

1. **Ensure MySQL is listening on network interfaces** (not just localhost):
   - Edit MySQL configuration file (`my.ini` on Windows, `my.cnf` on Linux/Mac)
   - Find `bind-address` and set it to `0.0.0.0` or the server's IP address
   - Restart MySQL server

2. **Create/Verify Database User**:
   ```sql
   -- Connect to MySQL as root
   CREATE USER IF NOT EXISTS 'root'@'%' IDENTIFIED BY 'Polaris_99';
   GRANT ALL PRIVILEGES ON encrypted_messaging.* TO 'root'@'%';
   FLUSH PRIVILEGES;
   ```
   
   **Security Note**: For production, create a dedicated user with limited privileges instead of using root.

3. **Create Database and Tables**:
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
   Or manually execute the contents of `sql/schema.sql` in MySQL.

4. **Configure Firewall**:
   - Allow incoming connections on MySQL port (default: 3306)
   - Windows: Configure Windows Firewall
   - Linux: `sudo ufw allow 3306/tcp` or configure iptables

### Step 2: Find MySQL Server IP Address

On the device running MySQL:
- **Windows**: Open Command Prompt and run `ipconfig` - look for IPv4 address
- **Linux/Mac**: Run `ifconfig` or `ip addr` - look for IP address on your network interface

Common network IPs:
- `192.168.x.x` (home networks)
- `10.x.x.x` (corporate networks)
- `172.16.x.x` - `172.31.x.x` (private networks)

### Step 3: Configure Database Connection

The database host is configurable. Default is `localhost`. For inter-device messaging:

- **Device 1**: If MySQL is on Device 1, use `localhost` or the device's IP (e.g., `192.168.1.100`)
- **Device 2**: Use the IP address or hostname of the device running MySQL (e.g., `192.168.1.100`)

### Step 4: Run the Application on Each Device

#### Option A: Using Command Line (Recommended)

**On Device 1 (Person 1)**:
```bash
# Windows
run.bat person1 localhost

# Linux/Mac
./run.sh person1 localhost
```

**On Device 2 (Person 2)**:
```bash
# Windows
run.bat person2 192.168.1.100

# Linux/Mac  
./run.sh person2 192.168.1.100
```

Replace `192.168.1.100` with the actual IP address of the MySQL server.

#### Option B: Using Dialogs

If you run without arguments, the app will show dialogs:
```bash
# Windows
run.bat

# Linux/Mac
./run.sh
```

1. Select your user ID (person1 or person2)
2. Enter the database host (IP address or hostname)

### Step 5: Start Messaging!

Once both devices are running:
1. Each device will initialize its user and perform handshake
2. The handshake creates a shared encryption key (stored in database)
3. Messages sent from one device will appear on the other device within 2 seconds
4. All messages are encrypted before storage

## Usage Examples

### Example 1: Same Device (Local Testing)
Both users on the same machine:
```bash
# Terminal 1
run.bat person1 localhost

# Terminal 2  
run.bat person2 localhost
```

### Example 2: Two Devices on Same Network
MySQL on Device 1 (IP: 192.168.1.100):

**Device 1**:
```bash
run.bat person1 localhost
```

**Device 2**:
```bash
run.bat person2 192.168.1.100
```

### Example 3: MySQL on Separate Server
MySQL on Server (IP: 192.168.1.50):

**Device 1**:
```bash
run.bat person1 192.168.1.50
```

**Device 2**:
```bash
run.bat person2 192.168.1.50
```

## Troubleshooting

### Connection Errors

**Error: "Database Connection Failed"**

1. **Check MySQL is running**:
   ```bash
   # Windows
   net start MySQL
   
   # Linux/Mac
   sudo systemctl status mysql
   ```

2. **Verify network connectivity**:
   ```bash
   # From Device 2, test connection to Device 1
   telnet 192.168.1.100 3306
   # or
   ping 192.168.1.100
   ```

3. **Check MySQL bind address**:
   - Ensure MySQL is listening on `0.0.0.0` or the server IP, not just `127.0.0.1`

4. **Verify firewall rules**:
   - Allow port 3306 on the MySQL server

5. **Test MySQL connection manually**:
   ```bash
   mysql -h 192.168.1.100 -u root -p
   ```

### Messages Not Appearing

1. **Check both devices are connected to same database**:
   - Verify the database host shown in the top bar of each app
   - Both should point to the same MySQL server

2. **Verify handshake completed**:
   - Status should show "System initialized successfully - Ready to chat!"
   - If not, check database connectivity

3. **Check database directly**:
   ```sql
   SELECT * FROM person1_table WHERE encrypted_message IS NOT NULL;
   SELECT * FROM person2_table WHERE encrypted_message IS NOT NULL;
   ```

### Handshake Issues

If handshake fails:
1. Ensure both users have been initialized in the database
2. Check that shared_symmetric_key exists in both user tables
3. Restart both applications to retry handshake

## Security Considerations

⚠️ **Important**: This is a prototype/demonstration system. For production use:

1. **Change default passwords** in `DatabaseConnector.java`
2. **Use dedicated database user** with limited privileges
3. **Enable SSL/TLS** for MySQL connections
4. **Implement proper authentication** instead of hardcoded user IDs
5. **Consider using VPN** for remote connections
6. **Regular security audits** of encryption implementation

## Network Configuration Examples

### Windows Firewall (MySQL Server)

1. Open Windows Defender Firewall
2. Advanced Settings → Inbound Rules → New Rule
3. Port → TCP → 3306 → Allow connection
4. Apply to Domain, Private, and Public profiles

### Linux Firewall (MySQL Server)

```bash
# UFW
sudo ufw allow 3306/tcp

# FirewallD
sudo firewall-cmd --permanent --add-port=3306/tcp
sudo firewall-cmd --reload

# iptables
sudo iptables -A INPUT -p tcp --dport 3306 -j ACCEPT
```

## Testing Inter-Device Connection

1. **Test MySQL connection from Device 2**:
   ```bash
   mysql -h <server_ip> -u root -p encrypted_messaging
   ```
   
2. **Verify tables exist**:
   ```sql
   SHOW TABLES;
   -- Should show: person1_table, person2_table, server_table
   ```

3. **Test with both apps running**:
   - Send a message from Device 1
   - Check if it appears on Device 2 within 2-3 seconds
   - Send a reply from Device 2
   - Verify it appears on Device 1

## Additional Notes

- **Message Refresh Rate**: Messages refresh every 2 seconds automatically
- **Database Location**: MySQL can run on either device or a separate server
- **Offline Support**: Messages are stored in database, so messages sent while other user is offline will appear when they come online
- **Multiple Instances**: You can run multiple instances on the same device (different terminals) for testing

