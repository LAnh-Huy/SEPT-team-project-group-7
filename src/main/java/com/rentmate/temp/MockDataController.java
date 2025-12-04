package com.rentmate.temp;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.user.UserRepository;

/**
 * =============================================================================
 * MOCK DATA CONTROLLER - For Testing and Development
 * =============================================================================
 * 
 * This controller provides endpoints to:
 * 1. Create all database tables (schema)
 * 2. Insert mock data for testing
 * 3. Remove all mock data
 * 4. Check database status
 * 
 * ENDPOINTS:
 * - GET  /api/mock/status      - Check database and table status
 * - POST /api/mock/schema      - Create all tables from schema.sql
 * - POST /api/mock/data        - Insert mock data for all tables
 * - DELETE /api/mock/data      - Remove all data from all tables
 * 
 * MOCK USER CREDENTIALS (password: "password123"):
 * - landlord@test.com (Landlord)
 * - tenant@test.com (Tenant)
 * - manager@test.com (Property Manager)
 * 
 * WARNING: These endpoints should be disabled in production!
 * 
 * =============================================================================
 */
@RestController
@RequestMapping("/api/mock")
public class MockDataController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * Check database status and table counts
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        
        try {
            // Check connection
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            status.put("database", "connected");
            status.put("databaseName", "rentmate_db");
            
            // Get table counts
            Map<String, Integer> tableCounts = new HashMap<>();
            String[] tables = {"users", "properties", "property_images", "property_amenities",
                              "lease_agreements", "payments", "maintenance_requests", 
                              "maintenance_images", "messages", "documents", 
                              "notifications", "favorites"};
            
            for (String table : tables) {
                try {
                    Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM " + table, Integer.class);
                    tableCounts.put(table, count);
                } catch (Exception e) {
                    tableCounts.put(table, -1); // Table doesn't exist
                }
            }
            
            status.put("tables", tableCounts);
            status.put("status", "OK");
            
        } catch (Exception e) {
            status.put("database", "error");
            status.put("error", e.getMessage());
            status.put("status", "ERROR");
        }
        
        return ResponseEntity.ok(status);
    }

    /**
     * Create all database tables from schema.sql
     */
    @PostMapping("/schema")
    public ResponseEntity<Map<String, Object>> createSchema() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Read and execute schema.sql
            ClassPathResource resource = new ClassPathResource("db/schema.sql");
            String sql = new BufferedReader(new InputStreamReader(resource.getInputStream()))
                    .lines().collect(Collectors.joining("\n"));
            
            // Split by semicolon and execute each statement
            String[] statements = sql.split(";");
            int executed = 0;
            
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try {
                        jdbcTemplate.execute(trimmed);
                        executed++;
                    } catch (Exception e) {
                        // Ignore errors for "IF NOT EXISTS" statements
                        if (!e.getMessage().contains("already exists")) {
                            throw e;
                        }
                    }
                }
            }
            
            result.put("status", "success");
            result.put("message", "Schema created successfully");
            result.put("statementsExecuted", executed);
            
        } catch (Exception e) {
            result.put("status", "error");
            result.put("error", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * Insert mock data using Java code (more reliable than SQL file)
     */
    @PostMapping("/data")
    public ResponseEntity<Map<String, Object>> insertMockData() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Check if data already exists
            Integer userCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email LIKE '%@test.com'", Integer.class);
            
            if (userCount != null && userCount > 0) {
                result.put("status", "skipped");
                result.put("message", "Mock data already exists. Delete first to re-insert.");
                return ResponseEntity.ok(result);
            }
            
            // Password hash for "password123"
            String passwordHash = passwordEncoder.encode("password123");
            
            // Insert Users and get their IDs
            jdbcTemplate.update(
                "INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, profile_image_url, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                "landlord@test.com", passwordHash, "John", "Smith", "+1-555-0101", "LANDLORD", "https://ui-avatars.com/api/?name=John+Smith", true);
            Long landlord1Id = jdbcTemplate.queryForObject("SELECT user_id FROM users WHERE email = 'landlord@test.com'", Long.class);
            
            jdbcTemplate.update(
                "INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, profile_image_url, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                "landlord2@test.com", passwordHash, "Sarah", "Johnson", "+1-555-0102", "LANDLORD", "https://ui-avatars.com/api/?name=Sarah+Johnson", true);
            Long landlord2Id = jdbcTemplate.queryForObject("SELECT user_id FROM users WHERE email = 'landlord2@test.com'", Long.class);
            
            jdbcTemplate.update(
                "INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, profile_image_url, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                "tenant@test.com", passwordHash, "Mike", "Davis", "+1-555-0201", "TENANT", "https://ui-avatars.com/api/?name=Mike+Davis", true);
            Long tenant1Id = jdbcTemplate.queryForObject("SELECT user_id FROM users WHERE email = 'tenant@test.com'", Long.class);
            
            jdbcTemplate.update(
                "INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, profile_image_url, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                "tenant2@test.com", passwordHash, "Emily", "Wilson", "+1-555-0202", "TENANT", "https://ui-avatars.com/api/?name=Emily+Wilson", true);
            Long tenant2Id = jdbcTemplate.queryForObject("SELECT user_id FROM users WHERE email = 'tenant2@test.com'", Long.class);
            
            jdbcTemplate.update(
                "INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, profile_image_url, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                "tenant3@test.com", passwordHash, "David", "Brown", "+1-555-0203", "TENANT", "https://ui-avatars.com/api/?name=David+Brown", true);
            Long tenant3Id = jdbcTemplate.queryForObject("SELECT user_id FROM users WHERE email = 'tenant3@test.com'", Long.class);
            
            jdbcTemplate.update(
                "INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, profile_image_url, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                "manager@test.com", passwordHash, "Lisa", "Anderson", "+1-555-0301", "PROPERTY_MANAGER", "https://ui-avatars.com/api/?name=Lisa+Anderson", true);
            Long managerId = jdbcTemplate.queryForObject("SELECT user_id FROM users WHERE email = 'manager@test.com'", Long.class);
            
            // Insert Admin User
            jdbcTemplate.update(
                "INSERT INTO users (email, password_hash, first_name, last_name, phone_number, user_type, profile_image_url, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                "admin@test.com", passwordHash, "Admin", "User", "+1-555-0401", "ADMIN", "https://ui-avatars.com/api/?name=Admin+User", true);
            Long adminId = jdbcTemplate.queryForObject("SELECT user_id FROM users WHERE email = 'admin@test.com'", Long.class);
            
            // Insert Properties using actual landlord IDs
            jdbcTemplate.update(
                "INSERT INTO properties (landlord_id, property_name, property_type, address_line1, city, state_province, postal_code, country, description, number_of_bedrooms, number_of_bathrooms, square_footage, monthly_rent, security_deposit, availability_status, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                landlord1Id, "Sunny Downtown Apartment", "APARTMENT", "123 Main Street", "New York", "NY", "10001", "USA", "Beautiful sunny apartment in downtown.", 2, 1.0, 850.00, 2500.00, 5000.00, "AVAILABLE", true);
            Long property1Id = jdbcTemplate.queryForObject("SELECT property_id FROM properties WHERE property_name = 'Sunny Downtown Apartment'", Long.class);
            
            jdbcTemplate.update(
                "INSERT INTO properties (landlord_id, property_name, property_type, address_line1, city, state_province, postal_code, country, description, number_of_bedrooms, number_of_bathrooms, square_footage, monthly_rent, security_deposit, availability_status, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                landlord1Id, "Cozy Studio Loft", "STUDIO", "456 Oak Avenue", "New York", "NY", "10002", "USA", "Charming studio loft with exposed brick.", 0, 1.0, 500.00, 1800.00, 3600.00, "RENTED", true);
            Long property2Id = jdbcTemplate.queryForObject("SELECT property_id FROM properties WHERE property_name = 'Cozy Studio Loft'", Long.class);
            
            jdbcTemplate.update(
                "INSERT INTO properties (landlord_id, property_name, property_type, address_line1, city, state_province, postal_code, country, description, number_of_bedrooms, number_of_bathrooms, square_footage, monthly_rent, security_deposit, availability_status, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                landlord2Id, "Luxury Condo", "CONDO", "100 Park Avenue", "Manhattan", "NY", "10016", "USA", "Stunning penthouse with city views.", 3, 2.0, 2200.00, 6500.00, 13000.00, "AVAILABLE", true);
            Long property3Id = jdbcTemplate.queryForObject("SELECT property_id FROM properties WHERE property_name = 'Luxury Condo'", Long.class);
            
            // Insert Lease Agreements using actual IDs
            jdbcTemplate.update(
                "INSERT INTO lease_agreements (property_id, tenant_id, landlord_id, start_date, end_date, monthly_rent, security_deposit, payment_due_day, lease_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                property2Id, tenant1Id, landlord1Id, LocalDate.of(2024, 6, 1), LocalDate.of(2025, 5, 31), 1800.00, 3600.00, 1, "ACTIVE");
            Long lease1Id = jdbcTemplate.queryForObject("SELECT lease_id FROM lease_agreements WHERE property_id = ?", Long.class, property2Id);
            
            // Insert Payments using actual IDs
            jdbcTemplate.update(
                "INSERT INTO payments (lease_id, tenant_id, landlord_id, payment_amount, payment_date, payment_due_date, payment_method, payment_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                lease1Id, tenant1Id, landlord1Id, 1800.00, LocalDate.of(2024, 12, 1), LocalDate.of(2024, 12, 1), "BANK_TRANSFER", "PAID");
            
            jdbcTemplate.update(
                "INSERT INTO payments (lease_id, tenant_id, landlord_id, payment_amount, payment_date, payment_due_date, payment_method, payment_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                lease1Id, tenant1Id, landlord1Id, 1800.00, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 1), "BANK_TRANSFER", "PENDING");
            
            // Insert Maintenance Requests using actual IDs
            jdbcTemplate.update(
                "INSERT INTO maintenance_requests (property_id, tenant_id, landlord_id, title, description, priority, category, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                property2Id, tenant1Id, landlord1Id, "Leaky Faucet", "Kitchen faucet is dripping constantly.", "MEDIUM", "PLUMBING", "SUBMITTED");
            
            // Insert Messages using actual IDs
            jdbcTemplate.update(
                "INSERT INTO messages (sender_id, receiver_id, property_id, subject, message_body, is_read) VALUES (?, ?, ?, ?, ?, ?)",
                tenant1Id, landlord1Id, property2Id, "Question about lease", "Hi, I have a question about my lease renewal.", false);
            
            jdbcTemplate.update(
                "INSERT INTO messages (sender_id, receiver_id, property_id, subject, message_body, is_read) VALUES (?, ?, ?, ?, ?, ?)",
                tenant3Id, landlord1Id, property1Id, "Property Inquiry", "Hello, I am interested in the Downtown Apartment. Is it available?", false);
            
            // Insert Notifications using actual IDs
            jdbcTemplate.update(
                "INSERT INTO notifications (user_id, notification_type, title, message, is_read) VALUES (?, ?, ?, ?, ?)",
                tenant1Id, "PAYMENT_DUE", "Rent Due", "Your rent of $1,800 is due on January 1st.", false);
            
            // Insert Favorites using actual IDs
            jdbcTemplate.update("INSERT INTO favorites (user_id, property_id) VALUES (?, ?)", tenant1Id, property1Id);
            jdbcTemplate.update("INSERT INTO favorites (user_id, property_id) VALUES (?, ?)", tenant3Id, property1Id);
            jdbcTemplate.update("INSERT INTO favorites (user_id, property_id) VALUES (?, ?)", tenant3Id, property3Id);
            
            result.put("status", "success");
            result.put("message", "Mock data inserted successfully");
            result.put("mockUsers", new String[]{"landlord@test.com", "landlord2@test.com", "tenant@test.com", "tenant2@test.com", "tenant3@test.com", "manager@test.com", "admin@test.com"});
            result.put("password", "password123");
            
        } catch (Exception e) {
            result.put("status", "error");
            result.put("error", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(result);
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * Remove all mock data from all tables
     */
    @DeleteMapping("/data")
    public ResponseEntity<Map<String, Object>> deleteMockData() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Disable foreign key checks
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");
            
            // Delete from all tables
            String[] tables = {"favorites", "notifications", "documents", "messages", 
                              "maintenance_images", "maintenance_requests", "payments",
                              "lease_agreements", "property_amenities", "property_images",
                              "properties", "users"};
            
            Map<String, Integer> deletedCounts = new HashMap<>();
            for (String table : tables) {
                try {
                    int deleted = jdbcTemplate.update("DELETE FROM " + table);
                    jdbcTemplate.execute("ALTER TABLE " + table + " AUTO_INCREMENT = 1");
                    deletedCounts.put(table, deleted);
                } catch (Exception e) {
                    deletedCounts.put(table, -1);
                }
            }
            
            // Re-enable foreign key checks
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
            
            result.put("status", "success");
            result.put("message", "All mock data deleted successfully");
            result.put("deletedCounts", deletedCounts);
            
        } catch (Exception e) {
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
            result.put("status", "error");
            result.put("error", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
        
        return ResponseEntity.ok(result);
    }
}
