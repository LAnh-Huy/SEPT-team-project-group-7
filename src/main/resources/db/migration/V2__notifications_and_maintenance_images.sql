-- =========================================================================
-- RentMate Database Migration - Notifications and Maintenance Images
-- Version: 2.0.0
-- Purpose: Add tables for notification system and maintenance enhancements
-- =========================================================================

-- -------------------------------------------------------------------------
-- NOTIFICATIONS TABLE
-- Stores all system notifications for users
-- -------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    related_id BIGINT,
    related_type VARCHAR(100),
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_notification_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE,
    
    INDEX idx_notification_user (user_id),
    INDEX idx_notification_unread (user_id, is_read),
    INDEX idx_notification_type (user_id, notification_type),
    INDEX idx_notification_related (related_id, related_type)
);

-- -------------------------------------------------------------------------
-- MAINTENANCE_IMAGES TABLE
-- Stores images attached to maintenance requests (max 5 per request)
-- -------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS maintenance_images (
    image_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    image_description VARCHAR(500),
    uploaded_by BIGINT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_maintenance_image_request
        FOREIGN KEY (request_id) REFERENCES maintenance_requests(request_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_maintenance_image_user
        FOREIGN KEY (uploaded_by) REFERENCES users(user_id)
        ON DELETE CASCADE,
    
    INDEX idx_maintenance_image_request (request_id),
    INDEX idx_maintenance_image_user (uploaded_by)
);

-- -------------------------------------------------------------------------
-- MAINTENANCE_REMINDERS TABLE
-- Stores custom reminders created by landlords for maintenance tasks
-- -------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS maintenance_reminders (
    reminder_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_by BIGINT NOT NULL,
    request_id BIGINT,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    reminder_date TIMESTAMP NOT NULL,
    is_sent BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_reminder_user
        FOREIGN KEY (created_by) REFERENCES users(user_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_reminder_request
        FOREIGN KEY (request_id) REFERENCES maintenance_requests(request_id)
        ON DELETE SET NULL,
    
    INDEX idx_reminder_user (created_by),
    INDEX idx_reminder_active (is_active, is_sent, reminder_date),
    INDEX idx_reminder_request (request_id)
);

-- -------------------------------------------------------------------------
-- SAMPLE DATA (Optional - for testing)
-- -------------------------------------------------------------------------
-- Uncomment the following to insert test notifications

/*
INSERT INTO notifications (user_id, notification_type, title, message, related_type)
SELECT user_id, 'GENERAL', 'Welcome to RentMate!', 'Thank you for joining RentMate. We are excited to have you!', 'SYSTEM'
FROM users
WHERE NOT EXISTS (
    SELECT 1 FROM notifications WHERE title = 'Welcome to RentMate!' AND notifications.user_id = users.user_id
);
*/

-- =========================================================================
-- END OF MIGRATION
-- =========================================================================
