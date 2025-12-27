-- ===============================================================================
-- MIGRATION: Add Image Upload and Notification Support
-- ===============================================================================
-- Date: 2025-12-26
-- Description: Adds has_attachment column to messages table, creates
--              message_attachments and message_notifications tables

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
