-- ===============================================================================
-- RENTMATE - MySQL Database Schema
-- Smart Rental Property Management System
-- ===============================================================================
-- 
-- HOW TO USE:
-- Run this script in MySQL to create all tables:
--   mysql -u root -p rentmate_db < schema.sql
-- 
-- Or copy and paste into MySQL Workbench
-- ===============================================================================

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS rentmate_db;
USE rentmate_db;

-- ===============================================================================
-- TABLE 1: users
-- ===============================================================================
-- Purpose: Store all user accounts (landlords, tenants, property managers)

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    user_type ENUM('LANDLORD', 'TENANT', 'PROPERTY_MANAGER', 'ADMIN') NOT NULL,
    profile_image_url VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_email (email),
    INDEX idx_user_type (user_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 2: properties
-- ===============================================================================
-- Purpose: Store property listings information

CREATE TABLE IF NOT EXISTS properties (
    property_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    landlord_id BIGINT NOT NULL,
    property_manager_id BIGINT NULL COMMENT 'Optional property manager assigned to this property',
    property_name VARCHAR(200) NOT NULL,
    property_type ENUM('APARTMENT', 'HOUSE', 'CONDO', 'STUDIO', 'TOWNHOUSE') NOT NULL,
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state_province VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    country VARCHAR(100) NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    description TEXT,
    number_of_bedrooms INT,
    number_of_bathrooms DECIMAL(3,1),
    square_footage DECIMAL(10,2),
    monthly_rent DECIMAL(10,2) NOT NULL,
    security_deposit DECIMAL(10,2),
    availability_status ENUM('AVAILABLE', 'RENTED', 'MAINTENANCE', 'UNAVAILABLE') DEFAULT 'AVAILABLE',
    available_from DATE,
    is_active BOOLEAN DEFAULT TRUE,
    primary_image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_landlord FOREIGN KEY (landlord_id) REFERENCES users(user_id),
    CONSTRAINT fk_property_manager FOREIGN KEY (property_manager_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_availability (availability_status),
    INDEX idx_location (city, state_province),
    INDEX idx_rent_range (monthly_rent)    CONSTRAINT fk_landlord FOREIGN KEY (landlord_id) REFERENCES users(user_id),
    CONSTRAINT fk_property_manager FOREIGN KEY (manager_id) REFERENCES users(user_id),
    INDEX idx_availability (availability_status),
    INDEX idx_location (city, state_province),
    INDEX idx_rent_range (monthly_rent),
    INDEX idx_manager (manager_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 3: property_images
-- ===============================================================================
-- Purpose: Store multiple images for each property

CREATE TABLE IF NOT EXISTS property_images (
    image_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    image_description VARCHAR(255),
    display_order INT DEFAULT 0,
    is_primary BOOLEAN DEFAULT FALSE,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_property_images FOREIGN KEY (property_id) REFERENCES properties(property_id) ON DELETE CASCADE,
    INDEX idx_property_images (property_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 4: lease_agreements
-- ===============================================================================
-- Purpose: Store lease/rental agreement information

CREATE TABLE IF NOT EXISTS lease_agreements (
    lease_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    monthly_rent DECIMAL(10,2) NOT NULL,
    security_deposit DECIMAL(10,2) NOT NULL,
    payment_due_day INT NOT NULL,
    lease_status ENUM('ACTIVE', 'EXPIRED', 'TERMINATED', 'PENDING') DEFAULT 'PENDING',
    terms_and_conditions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_lease_property FOREIGN KEY (property_id) REFERENCES properties(property_id),
    CONSTRAINT fk_lease_tenant FOREIGN KEY (tenant_id) REFERENCES users(user_id),
    CONSTRAINT fk_lease_landlord FOREIGN KEY (landlord_id) REFERENCES users(user_id),
    INDEX idx_lease_status (lease_status),
    INDEX idx_lease_dates (start_date, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 5: payments
-- ===============================================================================
-- Purpose: Track rent payments and transaction history

CREATE TABLE IF NOT EXISTS payments (
    payment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    lease_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    payment_amount DECIMAL(10,2) NOT NULL,
    payment_date DATE,
    payment_due_date DATE NOT NULL,
    payment_method ENUM('CASH', 'BANK_TRANSFER', 'CREDIT_CARD', 'CHECK', 'OTHER'),
    payment_status ENUM('PAID', 'PENDING', 'LATE', 'FAILED') DEFAULT 'PENDING',
    transaction_reference VARCHAR(100),
    notes TEXT,
    proof_of_payment_url VARCHAR(512),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_payment_lease FOREIGN KEY (lease_id) REFERENCES lease_agreements(lease_id),
    CONSTRAINT fk_payment_tenant FOREIGN KEY (tenant_id) REFERENCES users(user_id),
    CONSTRAINT fk_payment_landlord FOREIGN KEY (landlord_id) REFERENCES users(user_id),
    INDEX idx_payment_status (payment_status),
    INDEX idx_payment_dates (payment_due_date, payment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 6: maintenance_requests
-- ===============================================================================
-- Purpose: Track maintenance and repair requests

CREATE TABLE IF NOT EXISTS maintenance_requests (
    request_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    assigned_to BIGINT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    priority ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') DEFAULT 'MEDIUM',
    category ENUM('PLUMBING', 'ELECTRICAL', 'HVAC', 'APPLIANCE', 'STRUCTURAL', 'OTHER'),
    status ENUM('SUBMITTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'SUBMITTED',
    submitted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_date TIMESTAMP NULL,
    completed_date TIMESTAMP NULL,
    estimated_cost DECIMAL(10,2),
    actual_cost DECIMAL(10,2),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_maintenance_property FOREIGN KEY (property_id) REFERENCES properties(property_id),
    CONSTRAINT fk_maintenance_tenant FOREIGN KEY (tenant_id) REFERENCES users(user_id),
    CONSTRAINT fk_maintenance_landlord FOREIGN KEY (landlord_id) REFERENCES users(user_id),
    CONSTRAINT fk_maintenance_assigned FOREIGN KEY (assigned_to) REFERENCES users(user_id),
    INDEX idx_maintenance_status (status),
    INDEX idx_maintenance_priority (priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 5.5: maintenance_reminders
-- ===============================================================================
-- Purpose: Store reminders for maintenance requests

CREATE TABLE IF NOT EXISTS maintenance_reminders (
    reminder_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    created_by BIGINT NOT NULL,
    request_id BIGINT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    reminder_date TIMESTAMP NOT NULL,
    is_sent BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_reminder_user FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_reminder_request FOREIGN KEY (request_id) REFERENCES maintenance_requests(request_id) ON DELETE SET NULL,
    INDEX idx_reminder_user (created_by),
    INDEX idx_reminder_active (is_active, is_sent, reminder_date),
    INDEX idx_reminder_request (request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 7: maintenance_images
-- ===============================================================================
-- Purpose: Store images attached to maintenance requests

CREATE TABLE IF NOT EXISTS maintenance_images (
    image_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    image_description VARCHAR(255),
    uploaded_by BIGINT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_maintenance_image_request FOREIGN KEY (request_id) REFERENCES maintenance_requests(request_id) ON DELETE CASCADE,
    CONSTRAINT fk_maintenance_image_user FOREIGN KEY (uploaded_by) REFERENCES users(user_id),
    INDEX idx_request_images (request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 8: messages
-- ===============================================================================
-- Purpose: Store in-app messages between users

CREATE TABLE IF NOT EXISTS messages (
    message_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    property_id BIGINT NULL COMMENT 'Optional context',
    subject VARCHAR(255) NOT NULL,
    message_body TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    has_attachment BOOLEAN DEFAULT FALSE,
    deleted_by_sender BOOLEAN DEFAULT FALSE,
    deleted_by_receiver BOOLEAN DEFAULT FALSE,
    
    CONSTRAINT fk_message_sender FOREIGN KEY (sender_id) REFERENCES users(user_id),
    CONSTRAINT fk_message_receiver FOREIGN KEY (receiver_id) REFERENCES users(user_id),
    CONSTRAINT fk_message_property FOREIGN KEY (property_id) REFERENCES properties(property_id),
    INDEX idx_message_receiver (receiver_id, is_read),
    INDEX idx_message_conversation (sender_id, receiver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 8.1: message_attachments
-- ===============================================================================
-- Purpose: Store file attachments for messages (images and documents)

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

-- ===============================================================================
-- TABLE 8.2: message_notifications
-- ===============================================================================
-- Purpose: Store notification records for messages

CREATE TABLE IF NOT EXISTS message_notifications (
    notification_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    message_id BIGINT NOT NULL,
    notification_type ENUM('IN_APP', 'EMAIL') NOT NULL,
    is_sent BOOLEAN DEFAULT FALSE,
    sent_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_msg_notification_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_msg_notification_message FOREIGN KEY (message_id) REFERENCES messages(message_id) ON DELETE CASCADE,
    INDEX idx_notification_user (user_id, is_sent),
    INDEX idx_notification_message (message_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 9: documents
-- ===============================================================================
-- Purpose: Store rental documents (lease agreements, invoices, etc.)

CREATE TABLE IF NOT EXISTS documents (
    document_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    lease_id BIGINT NULL,
    property_id BIGINT NULL,
    uploaded_by BIGINT NOT NULL,
    document_name VARCHAR(255) NOT NULL,
    document_type ENUM('LEASE_AGREEMENT', 'INVOICE', 'RECEIPT', 'INSPECTION_REPORT', 'OTHER') NOT NULL,
    document_url VARCHAR(500) NOT NULL,
    file_size BIGINT,
    mime_type VARCHAR(100),
    description TEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_document_lease FOREIGN KEY (lease_id) REFERENCES lease_agreements(lease_id),
    CONSTRAINT fk_document_property FOREIGN KEY (property_id) REFERENCES properties(property_id),
    CONSTRAINT fk_document_uploader FOREIGN KEY (uploaded_by) REFERENCES users(user_id),
    INDEX idx_document_type (document_type),
    INDEX idx_document_lease (lease_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 10: property_amenities
-- ===============================================================================
-- Purpose: Store amenities/features for properties

CREATE TABLE IF NOT EXISTS property_amenities (
    amenity_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    amenity_name VARCHAR(100) NOT NULL,
    amenity_category ENUM('UTILITY', 'APPLIANCE', 'FACILITY', 'OUTDOOR', 'OTHER'),
    
    CONSTRAINT fk_amenity_property FOREIGN KEY (property_id) REFERENCES properties(property_id) ON DELETE CASCADE,
    INDEX idx_property_amenities (property_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 11: notifications
-- ===============================================================================
-- Purpose: Store system notifications for users

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    related_id BIGINT,
    related_type VARCHAR(100),
BIGINT NULL,
    property_id BIGINT NULL,
    uploaded_by BIGINT NOT NULL,
    document_name VARCHAR(255) NOT NULL,
    document_type ENUM('LEASE_AGREEMENT', 'INVOICE', 'RECEIPT', 'INSPECTION_REPORT', 'OTHER') NOT NULL,
    document_url VARCHAR(500) NOT NULL,
    file_size BIGINT,
    mime_type VARCHAR(100),
    description TEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_document_lease FOREIGN KEY (lease_id) REFERENCES lease_agreements(lease_id),
    CONSTRAINT fk_document_property FOREIGN KEY (property_id) REFERENCES properties(property_id),
    CONSTRAINT fk_document_uploader FOREIGN KEY (uploaded_by) REFERENCES users(user_id),
    INDEX idx_document_type (document_type),
    INDEX idx_document_lease (lease_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 10: property_amenities
-- ===============================================================================
-- Purpose: Store amenities/features for properties

CREATE TABLE IF NOT EXISTS property_amenities (
    amenity_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    amenity_name VARCHAR(100) NOT NULL,
    amenity_category ENUM('UTILITY', 'APPLIANCE', 'FACILITY', 'OUTDOOR', 'OTHER'),
    
    CONSTRAINT fk_amenity_property FOREIGN KEY (property_id) REFERENCES properties(property_id) ON DELETE CASCADE,
    INDEX idx_property_amenities (property_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 11: notifications
-- ===============================================================================
-- Purpose: Store system notifications for users

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    notification_type ENUM('PAYMENT_DUE', 'PAYMENT_RECEIVED', 'MAINTENANCE_UPDATE', 'MESSAGE', 'LEASE_EXPIRING', 'OTHER'),
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    related_id BIGINT,
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_notifications (user_id, is_read),
    INDEX idx_notification_type (notification_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- TABLE 12: favorites
-- ===============================================================================
-- Purpose: Store user's favorite/saved properties

CREATE TABLE IF NOT EXISTS favorites (
    favorite_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_favorite_property FOREIGN KEY (property_id) REFERENCES properties(property_id) ON DELETE CASCADE,
    UNIQUE INDEX idx_user_property_favorite (user_id, property_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===============================================================================
-- Schema creation complete!
-- ===============================================================================
