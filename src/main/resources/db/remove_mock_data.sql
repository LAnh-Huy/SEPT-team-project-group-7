-- ===============================================================================
-- RENTMATE - Remove All Mock Data
-- Smart Rental Property Management System
-- ===============================================================================
-- 
-- WARNING: This script will DELETE ALL DATA from all tables!
-- Use with caution in production environments.
-- 
-- HOW TO USE:
--   mysql -u root -p rentmate_db < remove_mock_data.sql
-- ===============================================================================

USE rentmate_db;

-- Disable foreign key checks temporarily
SET FOREIGN_KEY_CHECKS = 0;

-- Delete all data from tables (in reverse order of dependencies)
DELETE FROM favorites;
DELETE FROM notifications;
DELETE FROM documents;
DELETE FROM messages;
DELETE FROM maintenance_images;
DELETE FROM maintenance_requests;
DELETE FROM payments;
DELETE FROM lease_agreements;
DELETE FROM property_amenities;
DELETE FROM property_images;
DELETE FROM properties;
DELETE FROM users;

-- Reset auto-increment counters
ALTER TABLE favorites AUTO_INCREMENT = 1;
ALTER TABLE notifications AUTO_INCREMENT = 1;
ALTER TABLE documents AUTO_INCREMENT = 1;
ALTER TABLE messages AUTO_INCREMENT = 1;
ALTER TABLE maintenance_images AUTO_INCREMENT = 1;
ALTER TABLE maintenance_requests AUTO_INCREMENT = 1;
ALTER TABLE payments AUTO_INCREMENT = 1;
ALTER TABLE lease_agreements AUTO_INCREMENT = 1;
ALTER TABLE property_amenities AUTO_INCREMENT = 1;
ALTER TABLE property_images AUTO_INCREMENT = 1;
ALTER TABLE properties AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

SELECT 'All mock data removed successfully!' AS Status;
