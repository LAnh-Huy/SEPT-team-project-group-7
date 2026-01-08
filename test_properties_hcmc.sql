-- Test Properties around Ho Chi Minh City, Vietnam
-- Run this SQL to add test properties for map/radius search testing

-- First, ensure we have a landlord user (use an existing landlord or create one)
-- Assuming landlord with ID 2 exists, or update the landlord_id below

-- Properties in District 1 (City Center)
INSERT INTO properties (property_name, address_line1, city, state_province, postal_code, country, property_type, number_of_bedrooms, number_of_bathrooms, square_footage, monthly_rent, security_deposit, description, is_active, availability_status, landlord_id, latitude, longitude, created_at, updated_at)
VALUES 
('Luxury Apartment District 1', '123 Nguyen Hue Street, District 1', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'APARTMENT', 2, 2, 1200, 2500, 5000, 'Modern luxury apartment in the heart of District 1, walking distance to Ben Thanh Market.', true, 'AVAILABLE', 2, 10.7769, 106.7009, NOW(), NOW()),

('Saigon River View Condo', '88 Ton Duc Thang, District 1', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'CONDO', 3, 2, 1800, 3500, 7000, 'Stunning river views from this premium condo near Bitexco Tower.', true, 'AVAILABLE', 2, 10.7721, 106.7045, NOW(), NOW()),

('Cozy Studio Ben Thanh', '45 Le Loi Boulevard, District 1', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'STUDIO', 1, 1, 450, 800, 1600, 'Compact studio perfect for young professionals, 5 min walk to Ben Thanh Market.', true, 'AVAILABLE', 2, 10.7725, 106.6980, NOW(), NOW()),

-- Properties in District 3
('French Colonial Villa D3', '56 Vo Van Tan, District 3', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'HOUSE', 4, 3, 2500, 4500, 9000, 'Beautiful French colonial style villa with garden, quiet neighborhood.', true, 'AVAILABLE', 2, 10.7797, 106.6877, NOW(), NOW()),

('Modern Townhouse D3', '128 Truong Dinh, District 3', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'TOWNHOUSE', 3, 2, 1600, 2200, 4400, 'Contemporary townhouse with rooftop terrace, near Independence Palace.', true, 'AVAILABLE', 2, 10.7820, 106.6920, NOW(), NOW()),

-- Properties in District 7 (Phu My Hung)
('Phu My Hung Family Home', '789 Nguyen Van Linh, District 7', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'HOUSE', 5, 4, 3200, 5500, 11000, 'Spacious family home in expat-friendly Phu My Hung area with pool access.', true, 'AVAILABLE', 2, 10.7285, 106.7180, NOW(), NOW()),

('Crescent Mall Apartment', '101 Ton Dat Tien, District 7', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'APARTMENT', 2, 2, 1100, 1800, 3600, 'Modern apartment next to Crescent Mall, great amenities.', true, 'AVAILABLE', 2, 10.7295, 106.7215, NOW(), NOW()),

('Sky Garden Studio D7', '234 Pham Thai Buong, District 7', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'STUDIO', 1, 1, 500, 650, 1300, 'Affordable studio in Sky Garden complex with gym and pool.', true, 'AVAILABLE', 2, 10.7320, 106.7150, NOW(), NOW()),

-- Properties in Binh Thanh District
('Vinhomes Central Park 2BR', '208 Nguyen Huu Canh, Binh Thanh', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'APARTMENT', 2, 2, 1050, 1600, 3200, 'Premium apartment in Vinhomes Central Park with Landmark 81 view.', true, 'AVAILABLE', 2, 10.7945, 106.7210, NOW(), NOW()),

('Landmark 81 Luxury Suite', '720A Dien Bien Phu, Binh Thanh', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'CONDO', 3, 2, 1500, 4000, 8000, 'High-floor luxury suite in iconic Landmark 81 tower.', true, 'AVAILABLE', 2, 10.7950, 106.7220, NOW(), NOW()),

-- Properties in Thu Duc (Thao Dien)
('Thao Dien Expat Villa', '55 Quoc Huong, Thao Dien, Thu Duc', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'HOUSE', 4, 3, 2800, 4200, 8400, 'Charming villa in Thao Dien expat village with garden.', true, 'AVAILABLE', 2, 10.8030, 106.7380, NOW(), NOW()),

('Masteri Thao Dien 1BR', '159 Xa Lo Ha Noi, Thu Duc', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'APARTMENT', 1, 1, 700, 900, 1800, 'Stylish 1-bedroom in Masteri Thao Dien near Metro line.', true, 'AVAILABLE', 2, 10.8020, 106.7420, NOW(), NOW()),

-- Properties in Go Vap District
('Go Vap Modern Apartment', '456 Pham Van Dong, Go Vap', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'APARTMENT', 2, 1, 850, 700, 1400, 'Affordable modern apartment near Gigamall.', true, 'AVAILABLE', 2, 10.8380, 106.6750, NOW(), NOW()),

('Cityland Park Hills 2BR', '18 Phan Van Tri, Go Vap', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'APARTMENT', 2, 2, 950, 850, 1700, 'New apartment in Cityland Park Hills with full amenities.', true, 'AVAILABLE', 2, 10.8350, 106.6680, NOW(), NOW()),

-- Properties in Tan Binh (near Airport)
('Airport Convenience Apt', '234 Hoang Van Thu, Tan Binh', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'APARTMENT', 1, 1, 600, 550, 1100, 'Perfect for frequent travelers, 10 min to airport.', true, 'AVAILABLE', 2, 10.8120, 106.6620, NOW(), NOW()),

('Garden Gate Condo', '8 Hoang Minh Giam, Tan Binh', 'Ho Chi Minh City', 'Ho Chi Minh', '700000', 'Vietnam', 'CONDO', 2, 2, 1100, 1200, 2400, 'Green living in Garden Gate complex with park views.', true, 'AVAILABLE', 2, 10.8080, 106.6650, NOW(), NOW());

-- Print confirmation
SELECT 'Added 16 test properties around Ho Chi Minh City' AS result;
