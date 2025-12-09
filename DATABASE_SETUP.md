# RentMate Database Setup Guide

## Prerequisites
- **MySQL Server 8.0 or higher** installed and running
- **Java 17** or higher
- **Maven** 3.6+ or **Gradle** 7+
- MySQL Workbench (optional, for GUI management)

---

## Step 0: Add MySQL to PATH (First Time Setup)

### Issue: 'mysql' is not recognized
If you get this error:
```
'mysql' is not recognized as an internal or external command
```

You need to add MySQL to your system PATH.

### Quick Fix (Current Session Only)
```powershell
# For MySQL 9.5
$env:Path += ";C:\Program Files\MySQL\MySQL Server 9.5\bin"

# For MySQL 8.0
$env:Path += ";C:\Program Files\MySQL\MySQL Server 8.0\bin"

# Verify it works
mysql --version
```

### Permanent Fix (Recommended)

#### Method 1: Using PowerShell (Run as Administrator)
```powershell
# Check current MySQL installation path
Get-ChildItem "C:\Program Files\MySQL" -Recurse -Filter mysql.exe | Select-Object FullName

# Add to System PATH (requires admin rights)
$mysqlPath = "C:\Program Files\MySQL\MySQL Server 9.5\bin"
[Environment]::SetEnvironmentVariable("Path", $env:Path + ";$mysqlPath", [System.EnvironmentVariableTarget]::Machine)

# Restart PowerShell after this
```

#### Method 2: Using GUI (Easier)
1. Press `Win + R`, type `sysdm.cpl`, press Enter
2. Go to **Advanced** tab → **Environment Variables**
3. Under **System variables**, select **Path** → **Edit**
4. Click **New**
5. Add: `C:\Program Files\MySQL\MySQL Server 9.5\bin`
6. Click **OK** on all dialogs
7. **Restart PowerShell** (important!)

#### Method 3: Create PowerShell Function
```powershell
# Check if profile exists
if (!(Test-Path $PROFILE)) { 
    New-Item -Path $PROFILE -Type File -Force 
}

# Add MySQL function to profile
Add-Content $PROFILE @"
# MySQL aliases
function mysql { & 'C:\Program Files\MySQL\MySQL Server 9.5\bin\mysql.exe' @args }
function mysqldump { & 'C:\Program Files\MySQL\MySQL Server 9.5\bin\mysqldump.exe' @args }
"@

# Reload profile
. $PROFILE

# Now you can use: mysql -u admin -p
```

### Verify Setup
```powershell
# Check MySQL version
mysql --version

# Expected output:
# mysql  Ver 9.5.0 for Win64 on x86_64 (MySQL Community Server - GPL)
```

---

## Quick Setup (3 Steps)

### Step 1: Install MySQL
Download and install MySQL from [https://dev.mysql.com/downloads/mysql/](https://dev.mysql.com/downloads/mysql/)

**Default MySQL Credentials:**
- Username: `root` or `admin`
- Password: (the password you set during installation)

### Step 2: Run Database Schema

Navigate to your project directory:
```powershell
cd s:\GitHub\team-project-group-7
```

#### Option A: Using PowerShell (After PATH is set)
```powershell
# Method 1: Pipe content to mysql
Get-Content src\main\java\com\rentmate\models\schema.sql | mysql -u admin -p

# Method 2: Using -e flag
mysql -u admin -p -e "source team-project-group-7/src/main/java/com/rentmate/models/schema.sql"
```

#### Option B: Using Full Path (If PATH not set)
```powershell
# Login to MySQL
& "C:\Program Files\MySQL\MySQL Server 9.5\bin\mysql.exe" -u admin -p

# Then inside MySQL shell:
source team-project-group-7/src/main/java/com/rentmate/models/schema.sql
```

#### Option C: Using MySQL Command Line (Most Reliable)
```powershell
# Login to MySQL
mysql -u admin -p

# Inside MySQL shell:
source team-project-group-7/src/main/java/com/rentmate/models/schema.sql
```

#### Option D: Using MySQL Workbench (GUI)
1. Open MySQL Workbench
2. Connect to your MySQL server
3. Go to **File > Open SQL Script**
4. Navigate to: `team-project-group-7\src\main\java\com\rentmate\models\schema.sql`
5. Click **Execute** (⚡ icon)

### Step 3: Configure Application
Update your MySQL credentials in `src\main\resources\application.properties`:

```properties
spring.datasource.username=admin/root
spring.datasource.password=password in Teams
```

---

## Verify Installation

### Check Database Creation
```powershell
# Connect to MySQL
mysql -u admin -p
```

```sql
-- Inside MySQL shell:
SHOW DATABASES;

-- Should see 'rentmate_db' in the list
USE rentmate_db;

-- Verify all 12 tables exist
SHOW TABLES;
```

**Expected Output:**
```
+------------------------+
| Tables_in_rentmate_db  |
+------------------------+
| documents              |
| favorites              |
| lease_agreements       |
| maintenance_images     |
| maintenance_requests   |
| messages               |
| notifications          |
| payments               |
| properties             |
| property_amenities     |
| property_images        |
| users                  |
+------------------------+
12 rows in set
```

### Check Table Structure
```sql
-- Example: Check users table
DESCRIBE users;

-- Check relationships
SHOW CREATE TABLE properties;

-- Exit MySQL
EXIT;
```

---

## Running the Application

### Start Spring Boot Application
```powershell
# Using Maven
mvn spring-boot:run

# Using Maven Wrapper (if available)
.\mvnw spring-boot:run

# Using Gradle
gradle bootRun
```

### Expected Console Output
```
...
Hikari Connection Pool started
...
Started RentMateApplication in X.XXX seconds
```

### Test Database Connection
Visit: `http://localhost:8080`

---

## Troubleshooting

### Issue: 'mysql' is not recognized
**Error:**
```
'mysql' is not recognized as an internal or external command,
operable program or batch file.
```

**Solutions:**

1. **Use full path:**
```powershell
& "C:\Program Files\MySQL\MySQL Server 9.5\bin\mysql.exe" -u admin -p
```

2. **Add to PATH (see Step 0 above)**

3. **Find MySQL installation:**
```powershell
Get-ChildItem "C:\Program Files\MySQL" -Recurse -Filter mysql.exe
```

### Issue: PowerShell '<' operator error
**Error:**
```
The '<' operator is reserved for future use.
```

**Solution:**
```powershell
# Don't use: mysql -u admin -p < schema.sql
# Use this instead:
Get-Content src\main\java\com\rentmate\models\schema.sql | mysql -u admin -p
```

### Issue: "Access denied for user 'admin'"
**Solution:** Check your MySQL password
```sql
# Inside MySQL as root:
ALTER USER 'admin'@'localhost' IDENTIFIED BY 'new_password';
FLUSH PRIVILEGES;
```

### Issue: "Unknown database 'rentmate_db'"
**Solution:** Run the schema.sql file again

### Issue: "Communications link failure"
**Solution:** Ensure MySQL service is running
```powershell
# Check MySQL service status
Get-Service MySQL*

# Start MySQL service if stopped
Start-Service MySQL80  # or MySQL95
```

### Issue: Can't find MySQL installation
**Solution:**
```powershell
# Search for mysql.exe
Get-ChildItem "C:\Program Files" -Recurse -Filter mysql.exe -ErrorAction SilentlyContinue | Select-Object FullName

# Common locations:
# C:\Program Files\MySQL\MySQL Server 9.5\bin\mysql.exe
# C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe
# C:\Program Files (x86)\MySQL\MySQL Server 8.0\bin\mysql.exe
```

---

## Quick Reference Commands

### Find MySQL Path
```powershell
Get-ChildItem "C:\Program Files\MySQL" -Recurse -Filter mysql.exe
```

### Add MySQL to PATH (Temporary)
```powershell
$env:Path += ";C:\Program Files\MySQL\MySQL Server 9.5\bin"
```

### Connect to MySQL
```powershell
mysql -u admin -p
```

### Run Schema File
```powershell
# After PATH is set:
Get-Content src\main\java\com\rentmate\models\schema.sql | mysql -u admin -p

# Or using full path:
Get-Content src\main\java\com\rentmate\models\schema.sql | & "C:\Program Files\MySQL\MySQL Server 9.5\bin\mysql.exe" -u admin -p
```

### Check Database
```sql
SHOW DATABASES;
USE rentmate_db;
SHOW TABLES;
EXIT;
```

---

## Next Steps

1. ✅ MySQL installed
2. ✅ MySQL added to PATH
3. ✅ Database created and running
4. ⬜ Create JPA Entity classes
5. ⬜ Create Repository interfaces
6. ⬜ Create Service layer
7. ⬜ Create REST Controllers

---

**Database Schema Version:** 1.0  
**Last Updated:** 2025  
**Team:** RentMate Development Team
