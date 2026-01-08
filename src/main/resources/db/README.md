# RentMate Database Management

This directory contains SQL scripts for managing the RentMate database schema and test data.

## Files Overview

- **`schema.sql`** - Complete database schema definition with all tables, relationships, and constraints
- **`mock_data.sql`** - Comprehensive test data for development and testing
- **`cleanup_mock_data.sql`** - Script to remove all mock data from database

## Quick Start

### 1. Create Database and Schema

```bash
# Create database and tables
mysql -u root -pSept2025! < src/main/resources/db/schema.sql
```

### 2. Insert Mock Data

```bash
# Populate with test data
mysql -u root -pSept2025! rentmate_db < src/main/resources/db/mock_data.sql
```

### 3. Clean Up Mock Data

```bash
# Remove all test data (keeps schema intact)
mysql -u root -pSept2025! rentmate_db < src/main/resources/db/cleanup_mock_data.sql
```

## Test User Credentials

All test users have the password: **`password123`**

### Landlords
- `john.landlord@rentmate.com`
- `sarah.landlord@rentmate.com`
- `mike.landlord@rentmate.com`

### Tenants
- `alice.tenant@rentmate.com`
- `bob.tenant@rentmate.com`
- `emma.tenant@rentmate.com`
- `david.tenant@rentmate.com`

### Property Managers
- `lisa.manager@rentmate.com`
- `tom.manager@rentmate.com`

### Admin
- `admin@rentmate.com`

## Mock Data Contents

The mock data includes:

- **10 users** across all roles (landlords, tenants, property managers, admin)
- **12 properties** in Ho Chi Minh City with real GPS coordinates
  - District 1 (Downtown): Premium apartments and studios
  - District 2 (Thao Dien): Expat-friendly condos and houses
  - District 3 (Student area): Affordable apartments
  - District 7 (Phu My Hung): Modern planned community
  - Binh Thanh, District 10, Tan Binh: Various residential areas
- **Property images** for visualization
- **Property amenities** (WiFi, AC, parking, pools, etc.)
- **3 lease agreements** (2 active, 1 pending)
- **7 payment records** with different statuses
- **4 maintenance requests** (submitted, in progress, completed)
- **Maintenance images** for requests
- **Message threads** between users
- **System notifications** for all user types
- **User favorites** (saved properties)
- **Documents** (lease agreements, receipts, inspection reports)
- **Maintenance reminders** for property managers

## Database Schema Highlights

### Key Features

1. **Multi-role User System**
   - Landlords, Tenants, Property Managers, Admins
   - BCrypt password encryption

2. **Property Management**
   - GPS coordinates (latitude/longitude) for map functionality
   - Multiple property types (Apartment, House, Condo, Studio, Townhouse)
   - Image galleries and amenities
   - Property manager assignment

3. **Lease Management**
   - Comprehensive lease tracking
   - Payment schedules and history
   - Document storage

4. **Maintenance System**
   - Request tracking with priority levels
   - Image attachments
   - Assignment to property managers
   - Reminder system

5. **Communication**
   - In-app messaging between users
   - File attachments support
   - Notification system

## Map-Related Schema

Properties table includes GPS coordinates for map functionality:

```sql
latitude DECIMAL(10, 8)   -- e.g., 10.77523700 (District 1, HCMC)
longitude DECIMAL(11, 8)   -- e.g., 106.70424300 (District 1, HCMC)
```

All mock properties have real coordinates in Ho Chi Minh City, Vietnam, enabling:
- Property location display on maps
- Distance-based search (radius filtering)
- GPS location-based queries

## Common Operations

### View All Properties with Locations

```sql
SELECT property_id, property_name, city, state_province, 
       latitude, longitude, availability_status
FROM properties
WHERE latitude IS NOT NULL AND longitude IS NOT NULL;
```

### Find Properties Near a Location (within radius)

```sql
-- Example: Find properties within 5km of District 1 center (10.7756, 106.7019)
SELECT property_id, property_name, 
       (6371 * acos(cos(radians(10.7756)) * cos(radians(latitude)) 
       * cos(radians(longitude) - radians(106.7019)) 
       + sin(radians(10.7756)) * sin(radians(latitude)))) AS distance_km
FROM properties
HAVING distance_km < 5
ORDER BY distance_km;
```

### Check Active Leases and Payments

```sql
SELECT l.lease_id, p.property_name, 
       CONCAT(t.first_name, ' ', t.last_name) AS tenant_name,
       l.monthly_rent, l.lease_status,
       COUNT(pay.payment_id) AS total_payments
FROM lease_agreements l
JOIN properties p ON l.property_id = p.property_id
JOIN users t ON l.tenant_id = t.user_id
LEFT JOIN payments pay ON l.lease_id = pay.lease_id
WHERE l.lease_status = 'ACTIVE'
GROUP BY l.lease_id;
```

## Development Workflow

1. **Initial Setup**
   ```bash
   mysql -u root -pSept2025! < src/main/resources/db/schema.sql
   mysql -u root -pSept2025! rentmate_db < src/main/resources/db/mock_data.sql
   ```

2. **Testing Features**
   - Use mock user accounts to test different user roles
   - All properties have realistic data for comprehensive testing

3. **Reset Data**
   ```bash
   # Clean up and re-insert fresh data
   mysql -u root -pSept2025! rentmate_db < src/main/resources/db/cleanup_mock_data.sql
   mysql -u root -pSept2025! rentmate_db < src/main/resources/db/mock_data.sql
   ```

4. **Schema Updates**
   - Modify `schema.sql` as needed
   - Drop and recreate database
   - Re-run schema and mock data scripts

## Backup and Restore

### Create Backup

```bash
# Full backup (schema + data)
mysqldump -u root -pSept2025! rentmate_db > backup_$(date +%Y%m%d_%H%M%S).sql

# Schema only
mysqldump -u root -pSept2025! --no-data rentmate_db > schema_backup.sql

# Data only
mysqldump -u root -pSept2025! --no-create-info rentmate_db > data_backup.sql
```

### Restore from Backup

```bash
mysql -u root -pSept2025! rentmate_db < backup_file.sql
```

## Notes

- All timestamps use `CURRENT_TIMESTAMP` defaults
- Foreign key constraints ensure data integrity
- Indexes optimize common queries (user lookup, property search, payment tracking)
- Mock data uses realistic Vietnamese phone numbers and Ho Chi Minh City addresses
- GPS coordinates are accurate for actual locations in HCMC

## Support

For questions or issues with the database setup, please refer to:
- Main project README.md
- DATABASE_SETUP.md for detailed configuration
- ARCHITECTURE.md for system design overview
