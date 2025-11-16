# Database Connection Troubleshooting Guide

If the other device cannot connect to your MySQL database, follow these steps to diagnose and fix the issue.

## Quick Diagnosis

### Step 1: Verify MySQL is Running

**On the device running MySQL**:

**Windows:**
```bash
# Check if MySQL service is running
net start | findstr MySQL

# Or check in Services (services.msc)
```

**Linux/Mac:**
```bash
# Check MySQL status
sudo systemctl status mysql
# or
sudo systemctl status mysqld

# If not running, start it:
sudo systemctl start mysql
```

### Step 2: Test Network Connectivity

**On Device 2** (the one trying to connect), test if it can reach Device 1:

```bash
# Ping Device 1 (replace IP with actual IP)
ping 192.168.1.100

# Test MySQL port (3306) - if available
telnet 192.168.1.100 3306

# Or use PowerShell (Windows)
Test-NetConnection -ComputerName 192.168.1.100 -Port 3306
```

If ping fails, check:
- Both devices are on the same network
- IP address is correct
- Firewall on Device 1 is blocking ping

### Step 3: Check MySQL Configuration

**On Device 1** (MySQL server), edit MySQL configuration:

**Windows:**
- File location: `C:\ProgramData\MySQL\MySQL Server X.X\my.ini`
- Or: `C:\Program Files\MySQL\MySQL Server X.X\my.ini`

**Linux:**
- File location: `/etc/mysql/my.cnf` or `/etc/my.cnf`
- Or: `/etc/mysql/mysql.conf.d/mysqld.cnf`

**Mac (Homebrew):**
- File location: `/opt/homebrew/etc/my.cnf` or `/usr/local/etc/my.cnf`

Find the `[mysqld]` section and check/update:

```ini
[mysqld]
# Change from:
# bind-address = 127.0.0.1

# To:
bind-address = 0.0.0.0
```

**Important:** After changing this, **restart MySQL service**:

**Windows:**
```bash
net stop MySQL
net start MySQL
```

**Linux/Mac:**
```bash
sudo systemctl restart mysql
```

### Step 4: Configure MySQL User Permissions

**On Device 1** (MySQL server), connect to MySQL:

```bash
mysql -u root -p
```

Then run these SQL commands:

```sql
-- Check current users
SELECT User, Host FROM mysql.user WHERE User='root';

-- Create/update user to allow connections from any host on local network
-- Option 1: Allow from any IP on local network (192.168.x.x)
CREATE USER IF NOT EXISTS 'root'@'192.168.%' IDENTIFIED BY 'Polaris_99';
GRANT ALL PRIVILEGES ON encrypted_messaging.* TO 'root'@'192.168.%';

-- Option 2: Allow from any host (less secure, for testing only)
CREATE USER IF NOT EXISTS 'root'@'%' IDENTIFIED BY 'Polaris_99';
GRANT ALL PRIVILEGES ON encrypted_messaging.* TO 'root'@'%';

-- Option 3: Allow from specific IP (most secure)
CREATE USER IF NOT EXISTS 'root'@'192.168.1.101' IDENTIFIED BY 'Polaris_99';
GRANT ALL PRIVILEGES ON encrypted_messaging.* TO 'root'@'192.168.1.101';

-- Apply changes
FLUSH PRIVILEGES;

-- Verify permissions
SHOW GRANTS FOR 'root'@'%';
```

**Security Note:** For production, use a dedicated user instead of root:
```sql
CREATE USER 'messaging_user'@'%' IDENTIFIED BY 'strong_password';
GRANT ALL PRIVILEGES ON encrypted_messaging.* TO 'messaging_user'@'%';
FLUSH PRIVILEGES;
```

Then update `DatabaseConnector.java` to use this user.

### Step 5: Configure Windows Firewall

**On Device 1** (MySQL server - Windows):

1. Open **Windows Defender Firewall** → **Advanced Settings**
2. Click **Inbound Rules** → **New Rule**
3. Select **Port** → **Next**
4. Select **TCP** → Enter **3306** in "Specific local ports" → **Next**
5. Select **Allow the connection** → **Next**
6. Check all profiles (Domain, Private, Public) → **Next**
7. Name it "MySQL" → **Finish**

**Or via Command Line (Run as Administrator):**
```bash
netsh advfirewall firewall add rule name="MySQL" dir=in action=allow protocol=TCP localport=3306
```

### Step 6: Configure Linux Firewall (UFW)

**On Device 1** (MySQL server - Linux with UFW):

```bash
# Allow MySQL port
sudo ufw allow 3306/tcp

# Or allow from specific IP
sudo ufw allow from 192.168.1.101 to any port 3306

# Verify
sudo ufw status
```

**For FirewallD:**
```bash
sudo firewall-cmd --permanent --add-port=3306/tcp
sudo firewall-cmd --reload
```

### Step 7: Verify Database Exists

**On Device 1**, connect to MySQL and verify:

```sql
mysql -u root -p

SHOW DATABASES;
USE encrypted_messaging;
SHOW TABLES;
-- Should show: person1_table, person2_table, server_table
```

If database doesn't exist, create it:
```bash
mysql -u root -p < sql/schema.sql
```

### Step 8: Test Connection from Device 2

**On Device 2**, test MySQL connection manually:

```bash
mysql -h 192.168.1.100 -u root -p encrypted_messaging
```

If this works, the database connection should work in the app too.

**If connection fails**, you'll see an error message that helps identify the issue:
- `Access denied`: User permissions issue (Step 4)
- `Can't connect`: Network/firewall issue (Steps 2, 5, 6) or bind-address issue (Step 3)
- `Unknown database`: Database doesn't exist (Step 7)

### Step 9: Verify IP Address

**On Device 1**, find your IP address:

**Windows:**
```bash
ipconfig
# Look for IPv4 Address under your active network adapter
```

**Linux/Mac:**
```bash
ifconfig
# or
ip addr
# Look for inet address on your network interface
```

**Common IP ranges:**
- `192.168.x.x` - Home networks
- `10.x.x.x` - Corporate networks  
- `172.16.x.x - 172.31.x.x` - Private networks

**On Device 2**, verify both devices are on the same network:
```bash
# Device 2's IP should be in the same subnet
ipconfig
```

### Step 10: Check App Configuration

Verify Device 2 is using the correct database host:

1. Run the app on Device 2
2. Check the database host shown in the top bar
3. It should show Device 1's IP address (e.g., `192.168.1.100`)
4. If it shows `localhost`, you need to specify the IP when running:
   ```bash
   run.bat person2 192.168.1.100
   ```

## Common Error Messages and Solutions

### Error: "Access denied for user 'root'@'192.168.1.101'"

**Solution:** Follow Step 4 to grant permissions to the user from that IP.

### Error: "Can't connect to MySQL server on '192.168.1.100'"

**Possible causes:**
1. MySQL bind-address is `127.0.0.1` → Fix in Step 3
2. Firewall blocking port 3306 → Fix in Step 5 or 6
3. MySQL service not running → Fix in Step 1
4. Wrong IP address → Verify in Step 9

### Error: "Unknown database 'encrypted_messaging'"

**Solution:** Create the database (Step 7)

### Error: "Connection timed out"

**Possible causes:**
1. Devices on different networks
2. Firewall blocking connection
3. MySQL not listening on network interface

## Quick Checklist

- [ ] MySQL service is running on Device 1
- [ ] `bind-address = 0.0.0.0` in MySQL config (Step 3)
- [ ] MySQL restarted after config change
- [ ] User has permissions from Device 2's IP (Step 4)
- [ ] Firewall allows port 3306 (Step 5 or 6)
- [ ] Both devices on same network
- [ ] Correct IP address used (Step 9)
- [ ] Database exists and has tables (Step 7)
- [ ] Manual MySQL connection works from Device 2 (Step 8)

## Alternative: Use MySQL Workbench to Test

1. Install MySQL Workbench on Device 2
2. Try to create a new connection:
   - Host: Device 1's IP (e.g., `192.168.1.100`)
   - Port: `3306`
   - Username: `root`
   - Password: `Polaris_99`
3. If connection works in Workbench, the app should work too
4. If it doesn't, the error in Workbench will help identify the issue

## Still Not Working?

1. **Check MySQL error log:**
   - Windows: `C:\ProgramData\MySQL\MySQL Server X.X\Data\*.err`
   - Linux: `/var/log/mysql/error.log`
   - Mac: `/usr/local/var/mysql/*.err`

2. **Temporarily disable firewall** on Device 1 to test if that's the issue

3. **Use Device 1's actual hostname** instead of IP (may require DNS configuration)

4. **Check router/network configuration** if devices are on different subnets

