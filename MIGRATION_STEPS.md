# Database Migration Steps

## Run these SQL commands in MySQL to add image upload and notification support

### Option 1: Using MySQL Command Line (Recommended)
```bash
mysql -u root -p
# Enter password: root

USE rentmate_db;

-- Add has_attachment column to messages table
ALTER TABLE messages 
ADD COLUMN has_attachment BOOLEAN DEFAULT FALSE AFTER sent_at;

-- Create message_attachments table
CREATE TABLE IF NOT EXISTS message_attachments (
    attachment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_attachment_message FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    INDEX idx_message_attachments (message_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create message_notifications table
CREATE TABLE IF NOT EXISTS message_notifications (
    notification_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    message_id BIGINT NOT NULL,
    notification_type ENUM('IN_APP', 'EMAIL') NOT NULL,
    is_sent BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_notification_message FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    INDEX idx_notification_user (user_id, is_sent),
    INDEX idx_notification_message (message_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

EXIT;
```

### Option 2: Using MySQL Workbench
1. Open MySQL Workbench
2. Connect to your rentmate_db database  
3. Open the file: `src/main/resources/db/migration_add_attachments_notifications.sql`
4. Execute the script

### Option 3: One-liner Commands
```powershell
# Add has_attachment column
mysql -u root -p -e "USE rentmate_db; ALTER TABLE messages ADD COLUMN has_attachment BOOLEAN DEFAULT FALSE AFTER sent_at;"

# Create message_attachments table
mysql -u root -p -e "USE rentmate_db; CREATE TABLE IF NOT EXISTS message_attachments (attachment_id BIGINT PRIMARY KEY AUTO_INCREMENT, message_id BIGINT NOT NULL, file_name VARCHAR(255) NOT NULL, file_path VARCHAR(500) NOT NULL, file_type VARCHAR(100) NOT NULL, file_size BIGINT NOT NULL, uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_attachment_message FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE, INDEX idx_message_attachments (message_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;"

# Create message_notifications table
mysql -u root -p -e "USE rentmate_db; CREATE TABLE IF NOT EXISTS message_notifications (notification_id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, message_id BIGINT NOT NULL, notification_type ENUM('IN_APP', 'EMAIL') NOT NULL, is_sent BOOLEAN DEFAULT FALSE, sent_at TIMESTAMP NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(user_id), CONSTRAINT fk_notification_message FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE, INDEX idx_notification_user (user_id, is_sent), INDEX idx_notification_message (message_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;"
```

## Verify Migration Success
```bash
mysql -u root -p -e "USE rentmate_db; SHOW COLUMNS FROM messages;"
mysql -u root -p -e "USE rentmate_db; SHOW TABLES;"
mysql -u root -p -e "USE rentmate_db; DESC message_attachments;"
mysql -u root -p -e "USE rentmate_db; DESC message_notifications;"
```

## After Migration
1. Create the uploads directory:
   ```powershell
   mkdir uploads\messages
   ```

2. Restart the backend:
   ```powershell
   ./mvnw spring-boot:run
   ```

3. Test image upload functionality in the messaging center
