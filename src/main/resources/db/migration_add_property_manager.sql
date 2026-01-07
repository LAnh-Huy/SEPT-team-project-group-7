-- Migration: Add property_manager_id to properties table
-- This adds support for assigning property managers to properties
-- A property can have 0 or 1 manager, a manager can manage multiple properties

USE rentmate_db;

-- Add property_manager_id column if it doesn't exist
ALTER TABLE properties 
ADD COLUMN IF NOT EXISTS property_manager_id BIGINT NULL COMMENT 'Optional property manager assigned to this property' 
AFTER landlord_id;

-- Add foreign key constraint
ALTER TABLE properties 
ADD CONSTRAINT fk_property_manager 
FOREIGN KEY (property_manager_id) REFERENCES users(user_id) 
ON DELETE SET NULL;

-- Add index for faster lookups
ALTER TABLE properties 
ADD INDEX IF NOT EXISTS idx_property_manager (property_manager_id);

-- Verify the changes
DESCRIBE properties;
