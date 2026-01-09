-- ===============================================================================
-- RentMate Mock Data SQL
-- ===============================================================================
-- Purpose: Populate database with realistic test data for development and testing
-- 
-- USAGE INSTRUCTIONS:
-- 
-- To ADD mock data:
--   mysql -u root -pSept2025! rentmate_db < src/main/resources/db/mock_data.sql
-- 
-- To REMOVE mock data:
--   mysql -u root -pSept2025! rentmate_db < src/main/resources/db/cleanup_mock_data.sql
-- 
-- TEST USER CREDENTIALS (Password for all: "password123"):
--   Landlords:
--     - john.landlord@rentmate.com
--     - sarah.landlord@rentmate.com  
--     - mike.landlord@rentmate.com
--   
--   Tenants:
--     - alice.tenant@rentmate.com
--     - bob.tenant@rentmate.com
--     - emma.tenant@rentmate.com
--     - david.tenant@rentmate.com
--   
--   Property Managers:
--     - lisa.manager@rentmate.com
--     - tom.manager@rentmate.com
--   
--   Admin:
--     - admin@rentmate.com
-- 
-- ===============================================================================

USE rentmate_db;

-- Disable foreign key checks temporarily for easier insertion
SET FOREIGN_KEY_CHECKS = 0;

-- ===============================================================================
-- 1. USERS - Create test users for all roles
-- ===============================================================================

INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, is_active) VALUES
-- Landlords (user_id: 1, 2, 3)
('john.landlord@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'John', 'Smith', '0901234567', 'LANDLORD', 1),
('sarah.landlord@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'Sarah', 'Johnson', '0901234568', 'LANDLORD', 1),
('mike.landlord@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'Mike', 'Williams', '0901234569', 'LANDLORD', 1),

-- Tenants (user_id: 4, 5, 6, 7)
('alice.tenant@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'Alice', 'Brown', '0902234567', 'TENANT', 1),
('bob.tenant@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'Bob', 'Davis', '0902234568', 'TENANT', 1),
('emma.tenant@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'Emma', 'Wilson', '0902234569', 'TENANT', 1),
('david.tenant@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'David', 'Martinez', '0902234570', 'TENANT', 1),

-- Property Managers (user_id: 8, 9)
('lisa.manager@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'Lisa', 'Anderson', '0903234567', 'PROPERTY_MANAGER', 1),
('tom.manager@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'Tom', 'Taylor', '0903234568', 'PROPERTY_MANAGER', 1),

-- Admin (user_id: 10)
('admin@rentmate.com', '$2a$10$aWogebk4kJcokWskWC3AqO3mXadzX85aLl6GeLvy96ZPgT2BOcYiK', 'Admin', 'User', '0900000000', 'ADMIN', 1);

-- Password for all test users: "password123"

-- ===============================================================================
-- 2. PROPERTIES - Create diverse properties in Ho Chi Minh City with GPS coordinates
-- ===============================================================================

INSERT INTO properties (
    landlord_id, property_manager_id, property_name, property_type, 
    address_line1, address_line2, city, state_province, postal_code, country,
    latitude, longitude, description, number_of_bedrooms, number_of_bathrooms,
    square_footage, monthly_rent, security_deposit, availability_status, available_from
) VALUES
-- District 1 - Premium downtown properties
(1, 8, 'Skyline Apartment D1', 'APARTMENT', '123 Nguyen Hue Blvd', 'Floor 15', 'Ho Chi Minh City', 'District 1', '700000', 'Vietnam', 
 10.77523700, 106.70424300, 'Luxury apartment with stunning city views in the heart of District 1. Modern amenities, 24/7 security, gym access, and walking distance to Ben Thanh Market.', 
 2, 2.0, 850.00, 25000000, 50000000, 'AVAILABLE', '2025-02-01'),

(1, NULL, 'Central Park Studio', 'STUDIO', '456 Le Loi Street', NULL, 'Ho Chi Minh City', 'District 1', '700000', 'Vietnam',
 10.77286500, 106.69854900, 'Cozy studio perfect for young professionals. Walking distance to Ben Thanh Market and downtown attractions. Fully furnished with modern appliances.',
 1, 1.0, 400.00, 12000000, 24000000, 'AVAILABLE', '2025-01-20'),

-- District 2 - Modern residential area (expat-friendly Thao Dien)
(2, 8, 'Thao Dien Riverside Condo', 'CONDO', '789 Thao Dien Road', 'Building A, Unit 12', 'Ho Chi Minh City', 'District 2', '700000', 'Vietnam',
 10.80599700, 106.74012100, 'Beautiful riverside condo in expat-friendly Thao Dien. Swimming pool, tennis court, international schools nearby. Peaceful neighborhood with cafes and restaurants.',
 3, 2.5, 1200.00, 35000000, 70000000, 'RENTED', NULL),

(2, NULL, 'An Phu Garden House', 'HOUSE', '234 Xa Lo Ha Noi', NULL, 'Ho Chi Minh City', 'District 2', '700000', 'Vietnam',
 10.80190200, 106.74525800, 'Spacious house with private garden. Perfect for families. Quiet neighborhood with international amenities. Pet-friendly property with large backyard.',
 4, 3.0, 2000.00, 45000000, 90000000, 'AVAILABLE', '2025-03-01'),

-- District 3 - Student-friendly area near universities
(1, NULL, 'Student Apartment D3', 'APARTMENT', '567 Vo Van Tan Street', 'Floor 5', 'Ho Chi Minh City', 'District 3', '700000', 'Vietnam',
 10.78236400, 106.68529700, 'Affordable apartment near universities and colleges. Great for students and young professionals. Good public transport access. Internet included.',
 2, 1.5, 650.00, 10000000, 20000000, 'AVAILABLE', '2025-01-15'),

-- District 7 - Phu My Hung area (modern planned community)
(3, 9, 'Sunrise City Tower', 'APARTMENT', '234 Nguyen Huu Tho Blvd', 'Tower A, Floor 20', 'Ho Chi Minh City', 'District 7', '700000', 'Vietnam',
 10.72969300, 106.71889300, 'Premium apartment in Sunrise City complex. Stunning city views, shopping mall connected, international schools nearby. Modern facilities with 24/7 security.',
 3, 2.0, 1100.00, 32000000, 64000000, 'AVAILABLE', '2025-02-15'),

(3, 9, 'Phu My Hung Townhouse', 'TOWNHOUSE', '345 Nguyen Van Linh', NULL, 'Ho Chi Minh City', 'District 7', '700000', 'Vietnam',
 10.72597800, 106.71933700, 'Modern townhouse in gated community. 4 bedrooms with ensuite bathrooms, private parking, community pool and gym. Safe environment for families.',
 4, 3.5, 1800.00, 40000000, 80000000, 'RENTED', NULL),

-- Binh Thanh District - Near city center and Landmark 81
(2, NULL, 'Landmark 81 View Apartment', 'APARTMENT', '678 Dien Bien Phu Street', 'Floor 25', 'Ho Chi Minh City', 'Binh Thanh District', '700000', 'Vietnam',
 10.80412100, 106.71073400, 'Luxury high-rise apartment with panoramic views of Landmark 81 and Saigon River. Premium facilities, concierge service, infinity pool on rooftop.',
 2, 2.0, 900.00, 28000000, 56000000, 'AVAILABLE', '2025-02-01'),

-- District 10 - Budget-friendly area
(1, NULL, 'Compact Studio D10', 'STUDIO', '890 3 Thang 2 Street', NULL, 'Ho Chi Minh City', 'District 10', '700000', 'Vietnam',
 10.76897800, 106.66981200, 'Affordable studio for students and young professionals. Near markets and public transport. Includes basic furniture and kitchen appliances.',
 1, 1.0, 350.00, 8000000, 16000000, 'AVAILABLE', '2025-01-25'),

-- Tan Binh District - Near Tan Son Nhat Airport
(3, NULL, 'Airport Plaza Apartment', 'APARTMENT', '123 Hoang Van Thu Street', 'Floor 8', 'Ho Chi Minh City', 'Tan Binh District', '700000', 'Vietnam',
 10.79971700, 106.64787200, 'Convenient location near Tan Son Nhat Airport. Perfect for frequent travelers and flight crew. Shopping centers and restaurants nearby.',
 2, 1.5, 750.00, 15000000, 30000000, 'AVAILABLE', '2025-02-10'),

-- Additional properties for variety
(1, 8, 'Cozy Family House D3', 'HOUSE', '456 Nguyen Dinh Chieu', NULL, 'Ho Chi Minh City', 'District 3', '700000', 'Vietnam',
 10.77841200, 106.69128400, 'Traditional Vietnamese house with modern amenities. 3 floors with rooftop terrace. Quiet residential street perfect for families.',
 3, 2.5, 1500.00, 22000000, 44000000, 'MAINTENANCE', '2025-03-15'),

(2, 9, 'The Vista Verde', 'CONDO', '789 Dong Van Cong Street', 'Tower B, Unit 1502', 'Ho Chi Minh City', 'District 2', '700000', 'Vietnam',
 10.85132600, 106.76481900, 'Green living condo with eco-friendly design. Large balcony overlooking park, pet-friendly, excellent facilities including BBQ area and kids playground.',
 2, 2.0, 950.00, 30000000, 60000000, 'AVAILABLE', '2025-02-05');

-- ===============================================================================
-- 3. PROPERTY IMAGES - Add images for properties
-- ===============================================================================

INSERT INTO property_images (property_id, image_url, image_description, display_order, is_primary) VALUES
-- Property 1: Skyline Apartment D1
(1, '/uploads/properties/skyline_d1_living.jpg', 'Modern living room with city views', 1, 1),
(1, '/uploads/properties/skyline_d1_bedroom.jpg', 'Master bedroom with ensuite', 2, 0),
(1, '/uploads/properties/skyline_d1_kitchen.jpg', 'Fully equipped modern kitchen', 3, 0),

-- Property 2: Central Park Studio
(2, '/uploads/properties/studio_d1_main.jpg', 'Cozy studio layout', 1, 1),
(2, '/uploads/properties/studio_d1_bathroom.jpg', 'Modern bathroom', 2, 0),

-- Property 3: Thao Dien Riverside Condo
(3, '/uploads/properties/thaodien_exterior.jpg', 'Riverside view', 1, 1),
(3, '/uploads/properties/thaodien_living.jpg', 'Spacious living area', 2, 0),
(3, '/uploads/properties/thaodien_pool.jpg', 'Community swimming pool', 3, 0),

-- Property 4: An Phu Garden House
(4, '/uploads/properties/anphu_exterior.jpg', 'House exterior with garden', 1, 1),
(4, '/uploads/properties/anphu_garden.jpg', 'Private garden and patio', 2, 0),

-- Property 5: Student Apartment D3
(5, '/uploads/properties/student_d3_main.jpg', 'Living space', 1, 1);

-- ===============================================================================
-- 4. PROPERTY AMENITIES - Add amenities for properties
-- ===============================================================================

INSERT INTO property_amenities (property_id, amenity_name, amenity_category) VALUES
-- Property 1: Skyline Apartment D1
(1, 'Air Conditioning', 'UTILITY'),
(1, 'WiFi Internet', 'UTILITY'),
(1, 'Elevator', 'FACILITY'),
(1, 'Fitness Gym', 'FACILITY'),
(1, '24/7 Security', 'FACILITY'),
(1, 'Washing Machine', 'APPLIANCE'),
(1, 'Refrigerator', 'APPLIANCE'),
(1, 'Microwave', 'APPLIANCE'),

-- Property 2: Central Park Studio
(2, 'Air Conditioning', 'UTILITY'),
(2, 'WiFi Internet', 'UTILITY'),
(2, 'Refrigerator', 'APPLIANCE'),
(2, 'Desk & Chair', 'APPLIANCE'),

-- Property 3: Thao Dien Riverside Condo
(3, 'Air Conditioning', 'UTILITY'),
(3, 'WiFi Internet', 'UTILITY'),
(3, 'Swimming Pool', 'FACILITY'),
(3, 'Tennis Court', 'OUTDOOR'),
(3, 'Parking Space', 'FACILITY'),
(3, 'Playground', 'OUTDOOR'),
(3, 'BBQ Area', 'OUTDOOR'),

-- Property 4: An Phu Garden House
(4, 'Air Conditioning', 'UTILITY'),
(4, 'WiFi Internet', 'UTILITY'),
(4, 'Private Garden', 'OUTDOOR'),
(4, 'Parking Space', 'FACILITY'),
(4, 'Washing Machine', 'APPLIANCE'),
(4, 'Pet Friendly', 'OTHER'),

-- Property 5: Student Apartment D3
(5, 'Air Conditioning', 'UTILITY'),
(5, 'WiFi Internet', 'UTILITY'),
(5, 'Shared Laundry', 'FACILITY');

-- ===============================================================================
-- 5. LEASE AGREEMENTS - Create active and past leases with test scenarios
-- ===============================================================================

INSERT INTO lease_agreements (
    property_id, tenant_id, landlord_id, start_date, end_date, 
    monthly_rent, security_deposit, payment_due_day, lease_status, terms_and_conditions
) VALUES
-- Active lease 1 - Expiring in 14 days (test lease expiration reminder)
(3, 4, 2, '2025-01-23', '2026-01-23', 35000000.00, 70000000.00, 5, 'ACTIVE', 
 'Standard rental agreement. Tenant responsible for utilities (electricity, water, internet). No pets allowed. 2 months notice required for early termination. Security deposit refundable upon satisfactory property inspection at lease end.'),

-- Active lease 2 - Regular lease
(7, 5, 3, '2025-05-01', '2026-05-01', 40000000.00, 80000000.00, 1, 'ACTIVE',
 'Family rental agreement. Includes 2 parking spaces. Pet-friendly property (small to medium dogs allowed). 3 months notice required for termination. Property insurance required.'),

-- Pending lease (new tenant moving in soon)
(1, 6, 1, '2026-02-01', '2027-02-01', 25000000.00, 50000000.00, 5, 'PENDING',
 'New lease pending approval and move-in. Move-in date: February 1, 2026. First month rent and security deposit due before move-in.'),

-- Lease expiring in 7 days (test urgent notification)
(6, 7, 3, '2025-01-16', '2026-01-16', 32000000.00, 64000000.00, 10, 'ACTIVE',
 'Standard rental agreement. Monthly rent due on 10th of each month.');

-- ===============================================================================
-- 6. PAYMENTS - Create payment history with realistic dates for testing
-- ===============================================================================

INSERT INTO payments (
    lease_id, tenant_id, landlord_id, payment_amount, payment_date, payment_due_date,
    payment_method, payment_status, transaction_reference, notes
) VALUES
-- Lease 1 payments (Property 3 - Thao Dien) - Alice's payments
(1, 4, 2, 35000000.00, '2025-12-03', '2025-12-05', 'BANK_TRANSFER', 'PAID', 'TXN-2025-12-001', 'December 2025 rent - paid on time'),
(1, 4, 2, 35000000.00, '2026-01-04', '2026-01-05', 'BANK_TRANSFER', 'PAID', 'TXN-2026-01-001', 'January 2026 rent - paid on time'),
(1, 4, 2, 35000000.00, NULL, '2026-02-05', NULL, 'PENDING', NULL, 'February 2026 rent - payment due'),

-- Lease 2 payments (Property 7 - Phu My Hung) - Bob's payments
(2, 5, 3, 40000000.00, '2025-11-01', '2025-11-01', 'BANK_TRANSFER', 'PAID', 'TXN-2025-11-001', 'November 2025 rent - paid on time'),
(2, 5, 3, 40000000.00, '2025-12-02', '2025-12-01', 'BANK_TRANSFER', 'PAID', 'TXN-2025-12-002', 'December 2025 rent - paid 1 day late'),
(2, 5, 3, 40000000.00, '2026-01-01', '2026-01-01', 'BANK_TRANSFER', 'PAID', 'TXN-2026-01-002', 'January 2026 rent - paid on time'),
(2, 5, 3, 40000000.00, NULL, '2026-01-12', NULL, 'PENDING', NULL, 'February 2026 rent - due in 3 days (test reminder)'),

-- Test payment scenarios for notifications
(1, 4, 2, 35000000.00, NULL, '2026-01-10', NULL, 'PENDING', NULL, 'Extra payment - due tomorrow (test reminder)'),
(2, 5, 3, 40000000.00, NULL, '2026-01-05', NULL, 'PENDING', NULL, 'Overdue payment test - 4 days overdue'),

-- Lease 4 payments (Property 6 - Sunrise City) - David's payments
(4, 7, 3, 32000000.00, '2025-12-08', '2025-12-10', 'BANK_TRANSFER', 'PAID', 'TXN-2025-12-003', 'December 2025 rent'),
(4, 7, 3, 32000000.00, '2026-01-09', '2026-01-10', 'BANK_TRANSFER', 'PAID', 'TXN-2026-01-003', 'January 2026 rent'),
(4, 7, 3, 32000000.00, NULL, '2026-02-10', NULL, 'PENDING', NULL, 'February 2026 rent - upcoming');

-- ===============================================================================
-- 7. MAINTENANCE REQUESTS - Create various maintenance requests
-- ===============================================================================

INSERT INTO maintenance_requests (
    property_id, tenant_id, landlord_id, assigned_to, title, description,
    priority, category, status, submitted_date, estimated_cost, notes
) VALUES
-- Active requests
(3, 4, 2, 8, 'Leaking Kitchen Faucet', 'The kitchen faucet has been dripping continuously for 3 days. Water waste is concerning and creating puddle under sink.',
 'MEDIUM', 'PLUMBING', 'SUBMITTED', NOW(), 500000, 'Property manager notified. Plumber will be scheduled.'),

(7, 5, 3, 9, 'AC Not Cooling Properly', 'Air conditioning in master bedroom not cooling effectively. Temperature stays above 28°C even on coldest setting. May need refrigerant refill or compressor check.',
 'HIGH', 'HVAC', 'IN_PROGRESS', DATE_SUB(NOW(), INTERVAL 2 DAY), 1500000, 'HVAC technician scheduled for tomorrow morning'),

-- Completed requests
(3, 4, 2, 8, 'Broken Front Door Lock', 'Front door lock is jammed and very difficult to open/close. Security concern.',
 'URGENT', 'STRUCTURAL', 'COMPLETED', DATE_SUB(NOW(), INTERVAL 10 DAY), 800000, 'Lock replaced successfully with new high-security deadbolt'),

(7, 5, 3, NULL, 'Light Bulb Replacement', 'Living room ceiling light needs new bulbs. Current bulbs are burnt out.',
 'LOW', 'ELECTRICAL', 'COMPLETED', DATE_SUB(NOW(), INTERVAL 15 DAY), 100000, 'LED bulbs replaced by landlord during property visit');

-- ===============================================================================
-- 8. MAINTENANCE IMAGES - Add images to maintenance requests
-- ===============================================================================

INSERT INTO maintenance_images (request_id, image_url, image_description, uploaded_by) VALUES
(1, '/uploads/maintenance/req1_faucet_1.jpg', 'Dripping kitchen faucet', 4),
(1, '/uploads/maintenance/req1_faucet_2.jpg', 'Water pooling under sink', 4),
(2, '/uploads/maintenance/req2_ac_unit.jpg', 'AC unit not cooling', 5);

-- ===============================================================================
-- 9. MESSAGES - Create message threads between users
-- ===============================================================================

INSERT INTO messages (
    sender_id, receiver_id, property_id, subject, message_body, is_read, read_at, sent_at
) VALUES
-- Tenant to Landlord about Property 1
(6, 1, 1, 'Inquiry about Skyline Apartment D1', 
 'Hi John, I am very interested in viewing the Skyline Apartment in District 1. The location and amenities look perfect for my needs. Would it be possible to schedule a viewing this week? I am available on weekdays after 5pm or anytime on weekends. Looking forward to hearing from you!',
 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),

(1, 6, 1, 'RE: Inquiry about Skyline Apartment D1',
 'Hello Emma! Thank you for your interest in the Skyline Apartment. I would be happy to arrange a viewing for you. How about this Thursday at 6pm? I can meet you at the property entrance. Please confirm if this time works for you. Feel free to ask any questions!',
 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),

-- Tenant to Landlord maintenance follow-up
(4, 2, 3, 'Kitchen Faucet Repair Update',
 'Hi Sarah, just following up on the maintenance request I submitted for the leaking kitchen faucet. It has been 3 days now and the leak is getting worse. Could you provide an estimate of when the plumber will come to fix this? The water bill might increase if this continues. Thank you!',
 1, NOW(), DATE_SUB(NOW(), INTERVAL 1 HOUR)),

-- Landlord to Property Manager
(2, 8, 3, 'Property Inspection Needed - Thao Dien',
 'Hi Lisa, could you please conduct a routine inspection of the Thao Dien property (Unit 12) next week? The tenant Alice mentioned the faucet issue and I want to make sure everything else is in good condition. Please schedule with the tenant at her convenience. Thanks!',
 0, NULL, DATE_SUB(NOW(), INTERVAL 2 HOUR));

-- ===============================================================================
-- 10. NOTIFICATIONS - Create system notifications
-- ===============================================================================

INSERT INTO notifications (
    user_id, notification_type, title, message, related_id, related_type, is_read
) VALUES
-- Tenant notifications
(4, 'PAYMENT_DUE', 'Rent Payment Due Soon', 
 'Your rent payment of 35,000,000 VND is due on February 5, 2025. Please make payment on time to avoid late fees.', 3, 'PAYMENT', 0),

(4, 'MAINTENANCE_UPDATE', 'Maintenance Request Completed',
 'Your maintenance request "Broken Front Door Lock" has been marked as completed. Please verify that everything is working properly.', 3, 'MAINTENANCE_REQUEST', 1),

(5, 'MAINTENANCE_UPDATE', 'Maintenance Request In Progress',
 'Your maintenance request "AC Not Cooling Properly" is now in progress. Technician scheduled for tomorrow morning.', 2, 'MAINTENANCE_REQUEST', 0),

-- Landlord notifications
(2, 'NEW_MESSAGE', 'New Message from Tenant',
 'Alice Brown sent you a message about "Kitchen Faucet Repair Update"', 3, 'MESSAGE', 0),

(1, 'NEW_INQUIRY', 'Property Inquiry Received',
 'Emma Wilson is interested in viewing your property "Skyline Apartment D1".', 1, 'MESSAGE', 1),

(2, 'PAYMENT_RECEIVED', 'Payment Received',
 'Payment of 35,000,000 VND received from Alice Brown for January 2025 rent.', 2, 'PAYMENT', 1),

-- Property Manager notifications
(8, 'MAINTENANCE_ASSIGNED', 'New Maintenance Request Assigned',
 'You have been assigned to maintenance request "Leaking Kitchen Faucet" at Thao Dien Riverside Condo.', 1, 'MAINTENANCE_REQUEST', 0),

(8, 'PROPERTY_INSPECTION', 'Property Inspection Requested',
 'Landlord Sarah Johnson requested inspection of Thao Dien property.', 3, 'PROPERTY', 0);

-- ===============================================================================
-- 11. FAVORITES - Users save favorite properties
-- ===============================================================================

INSERT INTO favorites (user_id, property_id) VALUES
-- Alice's favorites
(4, 1),  -- Skyline Apartment D1
(4, 6),  -- Sunrise City Tower
(4, 8),  -- Landmark 81 View

-- Bob's favorites
(5, 4),  -- An Phu Garden House
(5, 12), -- Vista Verde

-- Emma's favorites
(6, 2),  -- Central Park Studio
(6, 5),  -- Student Apartment D3

-- David's favorites
(7, 1),  -- Skyline Apartment D1
(7, 8),  -- Landmark 81 View
(7, 10); -- Airport Plaza

-- ===============================================================================
-- 12. DOCUMENTS - Upload lease documents and receipts
-- ===============================================================================

INSERT INTO documents (
    display_name, document_type, stored_filename, original_filename, 
    content_type, size_bytes, uploaded_at, uploaded_by_email, property_id
) VALUES
-- Lease 1 documents (property_id 3 = Thao Dien Condo)
('Lease Agreement - Thao Dien Condo 2025-2026', 'LEASE_AGREEMENT',
 'lease_1_agreement.pdf', 'lease_1_agreement.pdf', 'application/pdf', 245678, NOW(), 'michael.chen@email.com', 3),

('December 2025 Rent Receipt', 'RECEIPT',
 'receipt_lease1_dec_2025.pdf', 'receipt_lease1_dec_2025.pdf', 'application/pdf', 45678, NOW(), 'linh.pham@email.com', 3),

('January 2026 Rent Receipt', 'RECEIPT',
 'receipt_lease1_jan_2026.pdf', 'receipt_lease1_jan_2026.pdf', 'application/pdf', 46234, NOW(), 'linh.pham@email.com', 3),

('Move-in Inspection Report', 'OTHER',
 'inspection_lease1_movein.pdf', 'inspection_lease1_movein.pdf', 'application/pdf', 892345, NOW(), 'hoa.nguyen@property.com', 3),

-- Lease 2 documents (property_id 7 = Phu My Hung Townhouse)
('Lease Agreement - Phu My Hung Townhouse 2025-2026', 'LEASE_AGREEMENT',
 'lease_2_agreement.pdf', 'lease_2_agreement.pdf', 'application/pdf', 198234, NOW(), 'sarah.johnson@email.com', 7),

('November 2025 Rent Receipt', 'RECEIPT',
 'receipt_lease2_nov_2025.pdf', 'receipt_lease2_nov_2025.pdf', 'application/pdf', 44567, NOW(), 'minh.hoang@email.com', 7);

-- ===============================================================================
-- 13. MAINTENANCE REMINDERS - Set up maintenance reminders
-- ===============================================================================

INSERT INTO maintenance_reminders (
    created_by, request_id, title, message, reminder_date, is_sent, is_active
) VALUES
-- Property manager reminders
(8, 1, 'Follow up on faucet repair', 
 'Check status of kitchen faucet repair at Thao Dien property. Schedule plumber if not yet done.', 
 DATE_ADD(NOW(), INTERVAL 2 DAY), 0, 1),

(9, 2, 'AC repair completion verification',
 'Verify AC repair has been completed satisfactorily. Follow up with tenant for feedback.',
 DATE_ADD(NOW(), INTERVAL 1 DAY), 0, 1),

-- Landlord reminders
(2, NULL, 'Annual property inspection - Thao Dien Condo',
 'Conduct annual inspection of Thao Dien Riverside Condo property.',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 0, 1),

(1, NULL, 'Annual property inspection - Skyline Apartment',
 'Conduct annual inspection of Skyline Apartment D1 property.',
 DATE_ADD(NOW(), INTERVAL 45 DAY), 0, 1);

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- ===============================================================================
-- SUMMARY REPORT
-- ===============================================================================

SELECT '✅ Mock data inserted successfully!' AS Status;
SELECT 'DATA SUMMARY:' AS Section;
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_properties FROM properties;
SELECT COUNT(*) AS total_property_images FROM property_images;
SELECT COUNT(*) AS total_amenities FROM property_amenities;
SELECT COUNT(*) AS total_leases FROM lease_agreements;
SELECT COUNT(*) AS total_payments FROM payments;
SELECT COUNT(*) AS total_maintenance_requests FROM maintenance_requests;
SELECT COUNT(*) AS total_messages FROM messages;
SELECT COUNT(*) AS total_notifications FROM notifications;
SELECT COUNT(*) AS total_favorites FROM favorites;
SELECT COUNT(*) AS total_documents FROM documents;

-- ===============================================================================
-- END OF MOCK DATA INSERTION
-- ===============================================================================
