# Quick Fix: Database Connection Issue

## Most Common Issues (90% of cases)

### Issue 1: MySQL Bind-Address (Most Common!)

**Problem:** MySQL is only listening on localhost (127.0.0.1), not on the network interface.

**Fix on Device 1 (MySQL server):**

1. **Find MySQL config file:**
   - Windows: `C:\ProgramData\MySQL\MySQL Server X.X\my.ini`
   - Or: `C:\Program Files\MySQL\MySQL Server X.X\my.ini`
   - Linux: `/etc/mysql/my.cnf` or `/etc/mysql/mysql.conf.d/mysqld.cnf`

2. **Edit the file** (requires admin/sudo):
   - Find `[mysqld]` section
   - Find `bind-address = 127.0.0.1`
   - Change to: `bind-address = 0.0.0.0`
   - Save the file

3. **Restart MySQL:**
   ```bash
   # Windows (as Administrator)
   net stop MySQL
   net start MySQL
   
   # Linux/Mac
   sudo systemctl restart mysql
   ```

### Issue 2: Firewall Blocking Port 3306

**Fix on Device 1 (MySQL server):**

**Windows:**
```bash
# Run PowerShell as Administrator
New-NetFirewallRule -DisplayName "MySQL" -Direction Inbound -Protocol TCP -LocalPort 3306 -Action Allow
```

Or manually:
1. Windows Defender Firewall → Advanced Settings
2. Inbound Rules → New Rule
3. Port → TCP → 3306 → Allow

**Linux:**
```bash
sudo ufw allow 3306/tcp
```

### Issue 3: MySQL User Permissions

**Fix on Device 1:**

1. Connect to MySQL:
   ```bash
   mysql -u root -p
   ```

2. Run these commands:
   ```sql
   CREATE USER IF NOT EXISTS 'root'@'%' IDENTIFIED BY 'Polaris_99';
   GRANT ALL PRIVILEGES ON encrypted_messaging.* TO 'root'@'%';
   FLUSH PRIVILEGES;
   ```

3. Verify:
   ```sql
   SELECT User, Host FROM mysql.user WHERE User='root';
   ```
   Should show `root@%` (allows connection from any host)

## Quick Test

**On Device 2**, test connection manually:
```bash
mysql -h 192.168.1.100 -u root -p encrypted_messaging
```

Replace `192.168.1.100` with Device 1's IP address.

If this works, the app will work too!

## Still Not Working?

1. **Verify Device 1's IP:**
   ```bash
   # Windows
   ipconfig
   
   # Linux/Mac
   ifconfig
   ```
   Look for IPv4 address (usually `192.168.x.x`)

2. **Verify both devices can ping each other:**
   ```bash
   # On Device 2
   ping 192.168.1.100
   ```

3. **Check MySQL is running:**
   ```bash
   # Windows
   net start | findstr MySQL
   
   # Linux/Mac
   sudo systemctl status mysql
   ```

## Complete Checklist

- [ ] MySQL bind-address = 0.0.0.0 (not 127.0.0.1)
- [ ] MySQL restarted after config change
- [ ] Firewall allows port 3306
- [ ] User 'root'@'%' exists and has permissions
- [ ] Both devices on same network
- [ ] Correct IP address used
- [ ] Manual MySQL connection works from Device 2

If all checked and still not working, see `DATABASE_CONNECTION_TROUBLESHOOTING.md` for detailed troubleshooting.

