-- ===============================================================================
-- RENTMATE - Mock Data for Testing
-- Smart Rental Property Management System
-- ===============================================================================
-- 
-- HOW TO USE:
-- 1. First run schema.sql to create tables
-- 2. Then run this script to insert mock data:
--    mysql -u root -p rentmate_db < mock_data.sql
-- 
-- MOCK USER CREDENTIALS (password for all: "password123"):
-- - landlord@test.com (Landlord)
-- - tenant@test.com (Tenant)
-- - manager@test.com (Property Manager)
-- - landlord2@test.com (Landlord 2)
-- - tenant2@test.com (Tenant 2)
-- 
-- Password hash is BCrypt encoded "password123"
-- ===============================================================================

USE rentmate_db;

-- ===============================================================================
-- MOCK USERS
-- ===============================================================================
-- Password: password123 (BCrypt hash)
-- $2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6

INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, profile_image_url, is_active)
VALUES
-- Landlords
('landlord@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6', 'John', 'Smith', '+1-555-0101', 'LANDLORD', 'https://ui-avatars.com/api/?name=John+Smith&background=random', TRUE),
('landlord2@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6', 'Sarah', 'Johnson', '+1-555-0102', 'LANDLORD', 'https://ui-avatars.com/api/?name=Sarah+Johnson&background=random', TRUE),

-- Tenants
('tenant@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6', 'Mike', 'Davis', '+1-555-0201', 'TENANT', 'https://ui-avatars.com/api/?name=Mike+Davis&background=random', TRUE),
('tenant2@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6', 'Emily', 'Wilson', '+1-555-0202', 'TENANT', 'https://ui-avatars.com/api/?name=Emily+Wilson&background=random', TRUE),
('tenant3@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6', 'David', 'Brown', '+1-555-0203', 'TENANT', 'https://ui-avatars.com/api/?name=David+Brown&background=random', TRUE),

-- Property Managers
('manager@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq4H0PIp4T9Gp1n5yYFSGnKqKm1vE6', 'Lisa', 'Anderson', '+1-555-0301', 'PROPERTY_MANAGER', 'https://ui-avatars.com/api/?name=Lisa+Anderson&background=random', TRUE);

-- ===============================================================================
-- MOCK PROPERTIES
-- ===============================================================================

INSERT INTO properties (landlord_id, property_name, property_type, address_line1, address_line2, city, state_province, postal_code, country, latitude, longitude, description, number_of_bedrooms, number_of_bathrooms, square_footage, monthly_rent, security_deposit, availability_status, available_from, is_active)
VALUES
-- Landlord 1's properties
(1, 'Sunny Downtown Apartment', 'APARTMENT', '123 Main Street', 'Apt 4B', 'New York', 'NY', '10001', 'USA', 40.7128, -74.0060, 'Beautiful sunny apartment in the heart of downtown. Modern finishes, great views, and close to public transportation.', 2, 1.0, 850.00, 2500.00, 5000.00, 'AVAILABLE', '2025-01-01', TRUE),
(1, 'Cozy Studio Loft', 'STUDIO', '456 Oak Avenue', 'Unit 12', 'New York', 'NY', '10002', 'USA', 40.7200, -73.9950, 'Charming studio loft with exposed brick and high ceilings. Perfect for young professionals.', 0, 1.0, 500.00, 1800.00, 3600.00, 'RENTED', '2024-06-01', TRUE),
(1, 'Modern Townhouse', 'TOWNHOUSE', '789 Elm Street', NULL, 'Brooklyn', 'NY', '11201', 'USA', 40.6892, -73.9857, 'Spacious townhouse with private backyard. Three floors of living space with modern kitchen.', 3, 2.5, 1800.00, 4500.00, 9000.00, 'AVAILABLE', '2025-02-01', TRUE),

-- Landlord 2's properties
(2, 'Luxury Condo with View', 'CONDO', '100 Park Avenue', 'PH 1', 'Manhattan', 'NY', '10016', 'USA', 40.7484, -73.9857, 'Stunning penthouse condo with panoramic city views. High-end finishes throughout.', 3, 2.0, 2200.00, 6500.00, 13000.00, 'AVAILABLE', '2025-01-15', TRUE),
(2, 'Family House with Garden', 'HOUSE', '555 Maple Drive', NULL, 'Queens', 'NY', '11375', 'USA', 40.7282, -73.8317, 'Perfect family home with large backyard, garage, and quiet neighborhood near good schools.', 4, 3.0, 2800.00, 5000.00, 10000.00, 'RENTED', '2024-09-01', TRUE);

-- ===============================================================================
-- MOCK PROPERTY IMAGES
-- ===============================================================================

INSERT INTO property_images (property_id, image_url, image_description, display_order, is_primary)
VALUES
(1, 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800', 'Living room with city view', 1, TRUE),
(1, 'https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=800', 'Modern kitchen', 2, FALSE),
(1, 'https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=800', 'Master bedroom', 3, FALSE),
(2, 'https://images.unsplash.com/photo-1536376072261-38c75010e6c9?w=800', 'Studio overview', 1, TRUE),
(3, 'https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?w=800', 'Townhouse exterior', 1, TRUE),
(4, 'https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?w=800', 'Luxury condo living area', 1, TRUE),
(5, 'https://images.unsplash.com/photo-1564013799919-ab600027ffc6?w=800', 'House front view', 1, TRUE);

-- ===============================================================================
-- MOCK PROPERTY AMENITIES
-- ===============================================================================

INSERT INTO property_amenities (property_id, amenity_name, amenity_category)
VALUES
-- Property 1 amenities
(1, 'Central Air Conditioning', 'UTILITY'),
(1, 'In-unit Washer/Dryer', 'APPLIANCE'),
(1, 'Dishwasher', 'APPLIANCE'),
(1, 'Gym Access', 'FACILITY'),
(1, 'Rooftop Deck', 'OUTDOOR'),

-- Property 2 amenities
(2, 'Window AC', 'UTILITY'),
(2, 'Shared Laundry', 'FACILITY'),
(2, 'Bike Storage', 'FACILITY'),

-- Property 3 amenities
(3, 'Central Heating', 'UTILITY'),
(3, 'Private Backyard', 'OUTDOOR'),
(3, 'Garage', 'FACILITY'),
(3, 'Modern Kitchen Appliances', 'APPLIANCE'),

-- Property 4 amenities
(4, 'Central HVAC', 'UTILITY'),
(4, 'Concierge Service', 'FACILITY'),
(4, 'Pool', 'FACILITY'),
(4, 'Balcony', 'OUTDOOR'),

-- Property 5 amenities
(5, 'Central Air', 'UTILITY'),
(5, 'Large Backyard', 'OUTDOOR'),
(5, 'Two-car Garage', 'FACILITY'),
(5, 'Full Appliance Package', 'APPLIANCE');

-- ===============================================================================
-- MOCK LEASE AGREEMENTS
-- ===============================================================================

INSERT INTO lease_agreements (property_id, tenant_id, landlord_id, start_date, end_date, monthly_rent, security_deposit, payment_due_day, lease_status, terms_and_conditions)
VALUES
-- Active lease for Property 2 (Studio) - Tenant Mike Davis
(2, 3, 1, '2024-06-01', '2025-05-31', 1800.00, 3600.00, 1, 'ACTIVE', 'Standard 12-month lease agreement. No pets allowed. Quiet hours 10pm-8am.'),

-- Active lease for Property 5 (House) - Tenant Emily Wilson
(5, 4, 2, '2024-09-01', '2025-08-31', 5000.00, 10000.00, 1, 'ACTIVE', 'Standard 12-month lease agreement. Up to 2 pets allowed with deposit. Tenant responsible for lawn maintenance.');

-- ===============================================================================
-- MOCK PAYMENTS
-- ===============================================================================

INSERT INTO payments (lease_id, tenant_id, landlord_id, payment_amount, payment_date, payment_due_date, payment_method, payment_status, transaction_reference, notes)
VALUES
-- Payments for Lease 1 (Studio - Mike Davis)
(1, 3, 1, 1800.00, '2024-06-01', '2024-06-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-06-001', 'First month rent'),
(1, 3, 1, 1800.00, '2024-07-01', '2024-07-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-07-001', NULL),
(1, 3, 1, 1800.00, '2024-08-02', '2024-08-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-08-001', 'Paid 1 day late'),
(1, 3, 1, 1800.00, '2024-09-01', '2024-09-01', 'CREDIT_CARD', 'PAID', 'TXN-2024-09-001', NULL),
(1, 3, 1, 1800.00, '2024-10-01', '2024-10-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-10-001', NULL),
(1, 3, 1, 1800.00, '2024-11-01', '2024-11-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-11-001', NULL),
(1, 3, 1, 1800.00, '2024-12-01', '2024-12-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-12-001', NULL),
(1, 3, 1, 1800.00, '2025-01-01', '2025-01-01', 'PENDING', 'PENDING', NULL, 'January 2025 rent'),

-- Payments for Lease 2 (House - Emily Wilson)
(2, 4, 2, 5000.00, '2024-09-01', '2024-09-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-09-002', 'First month rent'),
(2, 4, 2, 5000.00, '2024-10-01', '2024-10-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-10-002', NULL),
(2, 4, 2, 5000.00, '2024-11-01', '2024-11-01', 'CHECK', 'PAID', 'CHK-2024-11-002', NULL),
(2, 4, 2, 5000.00, '2024-12-01', '2024-12-01', 'BANK_TRANSFER', 'PAID', 'TXN-2024-12-002', NULL),
(2, 4, 2, 5000.00, '2025-01-01', '2025-01-01', 'PENDING', 'PENDING', NULL, 'January 2025 rent');

-- ===============================================================================
-- MOCK MAINTENANCE REQUESTS
-- ===============================================================================

INSERT INTO maintenance_requests (property_id, tenant_id, landlord_id, assigned_to, title, description, priority, category, status, submitted_date, started_date, completed_date, estimated_cost, actual_cost, notes)
VALUES
-- Maintenance for Property 2 (Studio)
(2, 3, 1, 6, 'Leaky Faucet in Kitchen', 'The kitchen faucet has been dripping constantly. Water is pooling under the sink.', 'MEDIUM', 'PLUMBING', 'COMPLETED', '2024-10-15 09:30:00', '2024-10-16 10:00:00', '2024-10-16 12:00:00', 150.00, 125.00, 'Replaced washer and tightened connections'),
(2, 3, 1, NULL, 'AC Not Cooling Properly', 'Air conditioner is running but not cooling the apartment effectively.', 'HIGH', 'HVAC', 'IN_PROGRESS', '2024-12-10 14:00:00', '2024-12-12 09:00:00', NULL, 300.00, NULL, 'Technician scheduled for inspection'),

-- Maintenance for Property 5 (House)
(5, 4, 2, 6, 'Garage Door Opener Broken', 'The automatic garage door opener stopped working. Door can only be opened manually.', 'LOW', 'OTHER', 'SUBMITTED', '2024-12-08 11:00:00', NULL, NULL, 200.00, NULL, NULL),
(5, 4, 2, 6, 'Dishwasher Not Draining', 'Dishwasher fills with water but does not drain properly after cycle.', 'MEDIUM', 'APPLIANCE', 'COMPLETED', '2024-11-20 16:30:00', '2024-11-22 10:00:00', '2024-11-22 11:30:00', 100.00, 75.00, 'Cleared drain blockage');

-- ===============================================================================
-- MOCK MAINTENANCE IMAGES
-- ===============================================================================

INSERT INTO maintenance_images (request_id, image_url, image_description, uploaded_by)
VALUES
(1, 'https://images.unsplash.com/photo-1585704032915-c3400ca199e7?w=400', 'Leaking faucet', 3),
(2, 'https://images.unsplash.com/photo-1631545308792-9f72c9d97b2d?w=400', 'AC unit', 3),
(3, 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400', 'Garage door', 4);

-- ===============================================================================
-- MOCK MESSAGES
-- ===============================================================================

INSERT INTO messages (sender_id, receiver_id, property_id, subject, message_body, is_read, read_at, sent_at)
VALUES
-- Conversation between Tenant (Mike) and Landlord (John)
(3, 1, 2, 'Question about lease renewal', 'Hi John, I wanted to ask about renewing my lease for another year. What would be the new monthly rent?', TRUE, '2024-12-01 10:30:00', '2024-12-01 10:00:00'),
(1, 3, 2, 'RE: Question about lease renewal', 'Hi Mike, Thanks for reaching out! I would be happy to renew your lease. The rent would increase by 3% to $1,854/month. Let me know if you are interested.', TRUE, '2024-12-01 15:00:00', '2024-12-01 14:00:00'),
(3, 1, 2, 'RE: Question about lease renewal', 'That sounds reasonable. Can we schedule a time to sign the new lease?', FALSE, NULL, '2024-12-02 09:00:00'),

-- Conversation between Tenant (Emily) and Landlord (Sarah)
(4, 2, 5, 'Holiday decorations', 'Hi Sarah, I wanted to check if it is okay to put up holiday lights on the front of the house?', TRUE, '2024-12-05 12:00:00', '2024-12-05 11:00:00'),
(2, 4, 5, 'RE: Holiday decorations', 'Hi Emily, Absolutely! Feel free to decorate. Just please remove them by mid-January. Happy holidays!', TRUE, '2024-12-05 15:00:00', '2024-12-05 14:30:00'),

-- Inquiry from potential tenant
(5, 1, 1, 'Inquiry about Downtown Apartment', 'Hello, I am interested in the Sunny Downtown Apartment. Is it still available? When can I schedule a viewing?', FALSE, NULL, '2024-12-10 16:00:00');

-- ===============================================================================
-- MOCK DOCUMENTS
-- ===============================================================================

INSERT INTO documents (lease_id, property_id, uploaded_by, document_name, document_type, document_url, file_size, mime_type, description)
VALUES
(1, 2, 1, 'Lease Agreement - Studio Loft - Mike Davis', 'LEASE_AGREEMENT', '/documents/leases/lease_001.pdf', 245000, 'application/pdf', 'Signed lease agreement for studio apartment'),
(1, 2, 1, 'Move-in Inspection Report', 'INSPECTION_REPORT', '/documents/inspections/inspection_001.pdf', 1250000, 'application/pdf', 'Property condition at move-in'),
(2, 5, 2, 'Lease Agreement - Family House - Emily Wilson', 'LEASE_AGREEMENT', '/documents/leases/lease_002.pdf', 268000, 'application/pdf', 'Signed lease agreement for house'),
(2, 5, 2, 'Pet Addendum', 'OTHER', '/documents/other/pet_addendum_002.pdf', 45000, 'application/pdf', 'Pet policy addendum for lease');

-- ===============================================================================
-- MOCK NOTIFICATIONS
-- ===============================================================================

INSERT INTO notifications (user_id, notification_type, title, message, related_id, is_read, read_at)
VALUES
-- Notifications for Mike (Tenant)
(3, 'PAYMENT_DUE', 'Rent Payment Due', 'Your rent payment of $1,800 is due on January 1st, 2025.', 8, FALSE, NULL),
(3, 'MAINTENANCE_UPDATE', 'Maintenance Request Update', 'Your maintenance request "AC Not Cooling Properly" is now in progress.', 2, TRUE, '2024-12-12 10:00:00'),

-- Notifications for Emily (Tenant)
(4, 'PAYMENT_DUE', 'Rent Payment Due', 'Your rent payment of $5,000 is due on January 1st, 2025.', 13, FALSE, NULL),
(4, 'MAINTENANCE_UPDATE', 'Maintenance Completed', 'Your maintenance request "Dishwasher Not Draining" has been completed.', 4, TRUE, '2024-11-22 12:00:00'),

-- Notifications for John (Landlord)
(1, 'MESSAGE', 'New Message', 'You have a new message from Mike Davis about lease renewal.', 3, FALSE, NULL),
(1, 'MESSAGE', 'New Inquiry', 'You have a new inquiry about Sunny Downtown Apartment from David Brown.', 6, FALSE, NULL),

-- Notifications for Sarah (Landlord)
(2, 'PAYMENT_RECEIVED', 'Payment Received', 'Emily Wilson has paid rent for December 2024.', 12, TRUE, '2024-12-01 10:00:00');

-- ===============================================================================
-- MOCK FAVORITES
-- ===============================================================================

INSERT INTO favorites (user_id, property_id)
VALUES
(3, 1),  -- Mike favorites Downtown Apartment
(3, 3),  -- Mike favorites Modern Townhouse
(4, 4),  -- Emily favorites Luxury Condo
(5, 1),  -- David favorites Downtown Apartment
(5, 3),  -- David favorites Modern Townhouse
(5, 4);  -- David favorites Luxury Condo

-- ===============================================================================
-- Mock data insertion complete!
-- ===============================================================================

SELECT 'Mock data inserted successfully!' AS Status;
SELECT CONCAT('Users: ', COUNT(*)) AS Count FROM users;
SELECT CONCAT('Properties: ', COUNT(*)) AS Count FROM properties;
SELECT CONCAT('Leases: ', COUNT(*)) AS Count FROM lease_agreements;
SELECT CONCAT('Payments: ', COUNT(*)) AS Count FROM payments;
SELECT CONCAT('Maintenance Requests: ', COUNT(*)) AS Count FROM maintenance_requests;
SELECT CONCAT('Messages: ', COUNT(*)) AS Count FROM messages;
