-- ===============================================================================
-- RentMate Mock Data Cleanup Script
-- ===============================================================================
-- Purpose: Remove all mock data from the database
-- 
-- WARNING: This will delete ALL test data! Use with caution!
-- 
-- USAGE:
--   mysql -u root -pSept2025! rentmate_db < src/main/resources/db/cleanup_mock_data.sql
-- 
-- This script will:
--   1. Delete all mock data from all tables
--   2. Reset AUTO_INCREMENT counters to 1
--   3. Leave the table structure intact
-- 
-- ===============================================================================

USE rentmate_db;

-- Disable foreign key checks to allow deletion in any order
SET FOREIGN_KEY_CHECKS = 0;

-- ===============================================================================
-- DELETE ALL DATA FROM TABLES (in reverse dependency order)
-- ===============================================================================

SELECT 'Starting cleanup of mock data...' AS Status;

-- Dependent tables first
DELETE FROM maintenance_reminders WHERE reminder_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' maintenance reminders') AS Progress;

DELETE FROM documents WHERE document_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' documents') AS Progress;

DELETE FROM favorites WHERE favorite_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' favorites') AS Progress;

DELETE FROM notifications WHERE notification_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' notifications') AS Progress;

DELETE FROM message_attachments WHERE attachment_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' message attachments') AS Progress;

DELETE FROM message_notifications WHERE notification_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' message notifications') AS Progress;

DELETE FROM messages WHERE message_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' messages') AS Progress;

DELETE FROM maintenance_images WHERE image_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' maintenance images') AS Progress;

DELETE FROM maintenance_requests WHERE request_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' maintenance requests') AS Progress;

DELETE FROM payments WHERE payment_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' payments') AS Progress;

DELETE FROM lease_agreements WHERE lease_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' lease agreements') AS Progress;

DELETE FROM property_amenities WHERE amenity_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' property amenities') AS Progress;

DELETE FROM property_images WHERE image_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' property images') AS Progress;

DELETE FROM properties WHERE property_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' properties') AS Progress;

DELETE FROM users WHERE user_id > 0;
SELECT CONCAT('✓ Deleted ', ROW_COUNT(), ' users') AS Progress;

-- ===============================================================================
-- RESET AUTO_INCREMENT COUNTERS
-- ===============================================================================

SELECT '' AS Separator;
SELECT 'Resetting AUTO_INCREMENT counters...' AS Status;

ALTER TABLE maintenance_reminders AUTO_INCREMENT = 1;
ALTER TABLE documents AUTO_INCREMENT = 1;
ALTER TABLE favorites AUTO_INCREMENT = 1;
ALTER TABLE notifications AUTO_INCREMENT = 1;
ALTER TABLE messages AUTO_INCREMENT = 1;
ALTER TABLE message_attachments AUTO_INCREMENT = 1;
ALTER TABLE message_notifications AUTO_INCREMENT = 1;
ALTER TABLE maintenance_images AUTO_INCREMENT = 1;
ALTER TABLE maintenance_requests AUTO_INCREMENT = 1;
ALTER TABLE payments AUTO_INCREMENT = 1;
ALTER TABLE lease_agreements AUTO_INCREMENT = 1;
ALTER TABLE property_amenities AUTO_INCREMENT = 1;
ALTER TABLE property_images AUTO_INCREMENT = 1;
ALTER TABLE properties AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;

SELECT '✓ All AUTO_INCREMENT counters reset to 1' AS Progress;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- ===============================================================================
-- VERIFICATION - Show table counts (should all be 0)
-- ===============================================================================

SELECT '' AS Separator;
SELECT 'CLEANUP VERIFICATION:' AS Section;
SELECT COUNT(*) AS remaining_users FROM users;
SELECT COUNT(*) AS remaining_properties FROM properties;
SELECT COUNT(*) AS remaining_leases FROM lease_agreements;
SELECT COUNT(*) AS remaining_payments FROM payments;
SELECT COUNT(*) AS remaining_maintenance FROM maintenance_requests;
SELECT COUNT(*) AS remaining_messages FROM messages;
SELECT COUNT(*) AS remaining_notifications FROM notifications;

SELECT '' AS Separator;
SELECT '✅ Mock data cleanup completed successfully!' AS Status;
SELECT 'Database is now empty and ready for fresh data.' AS Info;

-- ===============================================================================
-- END OF CLEANUP SCRIPT
-- ===============================================================================
