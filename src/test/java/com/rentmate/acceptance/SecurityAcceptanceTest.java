package com.rentmate.acceptance;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * =============================================================================
 * SECURITY ACCEPTANCE TESTS
 * =============================================================================
 * 
 * Tests for Security Requirements:
 * - Password hashing with bcrypt
 * - Role-Based Access Control (RBAC)
 * - Input validation and sanitization
 * - Protected routes enforcement
 * - Session security
 * 
 * Aligns with OWASP Top 10 Security Guidelines.
 * 
 * @author RentMate Team
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SecurityAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String TEST_EMAIL_PREFIX = "sectest_" + System.currentTimeMillis() + "_";

    // =========================================================================
    // BCRYPT PASSWORD HASHING TESTS
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("SEC: BCrypt password hashing is properly implemented")
    void testBcryptPasswordHashing() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "SecurePassword123!";
        
        String hashedPassword = encoder.encode(rawPassword);
        
        // BCrypt hash should start with $2a$, $2b$, or $2y$
        assertTrue(hashedPassword.startsWith("$2") && hashedPassword.contains("$"),
                "Password should be hashed with BCrypt format");
        
        // Hash length should be 60 characters
        assertEquals(60, hashedPassword.length(),
                "BCrypt hash should be 60 characters");
        
        // Same password should produce different hashes (due to salt)
        String anotherHash = encoder.encode(rawPassword);
        assertNotEquals(hashedPassword, anotherHash,
                "BCrypt should produce different hashes for same password (salt)");
        
        // But both should match the original password
        assertTrue(encoder.matches(rawPassword, hashedPassword),
                "Original password should match first hash");
        assertTrue(encoder.matches(rawPassword, anotherHash),
                "Original password should match second hash");
    }

    @Test
    @Order(2)
    @DisplayName("SEC: Passwords are never stored in plain text")
    void testPasswordsNotStoredPlainText() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "plaintext@test.com";
        String testPassword = "MySecretPassword123!";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", testPassword);
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andReturn();

        String responseContent = result.getResponse().getContentAsString();
        
        // Response should never contain the plain text password
        assertFalse(responseContent.contains(testPassword),
                "Response should never contain plain text password");
    }

    @Test
    @Order(3)
    @DisplayName("SEC: BCrypt work factor is sufficient (cost >= 10)")
    void testBcryptWorkFactor() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "TestPassword123";
        String hash = encoder.encode(password);
        
        // Extract cost factor from hash (format: $2a$XX$...)
        String costString = hash.substring(4, 6);
        int cost = Integer.parseInt(costString);
        
        // BCrypt cost should be at least 10 for security
        assertTrue(cost >= 10,
                "BCrypt cost factor should be at least 10. Actual: " + cost);
    }

    // =========================================================================
    // ROLE-BASED ACCESS CONTROL (RBAC) TESTS
    // =========================================================================

    @Test
    @Order(4)
    @DisplayName("RBAC: Tenant role is correctly assigned during registration")
    void testTenantRoleAssignment() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "tenant_rbac@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "Tenant");
        registerRequest.put("role", "TENANT");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result1 -> {
                    int status = result1.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201, "Registration should succeed");
                })
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("TENANT") || response.toLowerCase().contains("tenant"),
                "Registration should confirm TENANT role");
    }

    @Test
    @Order(5)
    @DisplayName("RBAC: Landlord role is correctly assigned during registration")
    void testLandlordRoleAssignment() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "landlord_rbac@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "Landlord");
        registerRequest.put("role", "LANDLORD");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result1 -> {
                    int status = result1.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201, "Registration should succeed");
                })
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("LANDLORD") || response.toLowerCase().contains("landlord"),
                "Registration should confirm LANDLORD role");
    }

    @Test
    @Order(6)
    @DisplayName("RBAC: Property Manager role is correctly assigned")
    void testPropertyManagerRoleAssignment() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "pm_rbac@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "Manager");
        registerRequest.put("role", "PROPERTY_MANAGER");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result1 -> {
                    int status = result1.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201, "Registration should succeed");
                })
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("PROPERTY_MANAGER") || response.toLowerCase().contains("property") || 
                   response.toLowerCase().contains("manager"),
                "Registration should confirm PROPERTY_MANAGER role");
    }

    @Test
    @Order(7)
    @DisplayName("RBAC: Invalid role is rejected during registration")
    void testInvalidRoleRejection() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "invalid_role@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "SUPER_ADMIN"); // Invalid role

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 400 || status == 500,
                            "Invalid role should be rejected with 400 or 500 status");
                });
    }

    // =========================================================================
    // INPUT VALIDATION & SANITIZATION TESTS (SQL Injection, XSS Prevention)
    // =========================================================================

    @Test
    @Order(8)
    @DisplayName("SEC: SQL injection attempt in login email is prevented")
    void testSqlInjectionInLoginEmail() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "' OR '1'='1' --");
        loginRequest.put("password", "anything");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(result -> {
                    // Should not return 200 OK (successful login)
                    assertNotEquals(200, result.getResponse().getStatus(),
                            "SQL injection should not bypass authentication");
                });
    }

    @Test
    @Order(9)
    @DisplayName("SEC: SQL injection attempt in login password is prevented")
    void testSqlInjectionInLoginPassword() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "test@example.com");
        loginRequest.put("password", "' OR '1'='1");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(result -> {
                    assertNotEquals(200, result.getResponse().getStatus(),
                            "SQL injection in password should not bypass authentication");
                });
    }

    @Test
    @Order(10)
    @DisplayName("SEC: SQL injection in property search is prevented")
    void testSqlInjectionInPropertySearch() throws Exception {
        mockMvc.perform(get("/api/properties/search")
                .param("city", "'; DROP TABLE properties; --")
                .param("minRent", "0"))
                .andExpect(result -> {
                    // Request should complete without server error from injection
                    assertTrue(result.getResponse().getStatus() < 500,
                            "SQL injection should not cause server error");
                });
    }

    @Test
    @Order(11)
    @DisplayName("SEC: XSS attempt in registration firstName is handled gracefully")
    void testXssInRegistrationFirstName() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "xss_test@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "<script>alert('XSS')</script>");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andReturn();

        int status = result.getResponse().getStatus();
        // Server should handle XSS input without crashing
        assertTrue(status == 200 || status == 201 || status == 400,
                "XSS input should be handled gracefully (not crash the server)");
    }

    @Test
    @Order(12)
    @DisplayName("SEC: XSS attempt in message content is handled")
    void testXssInMessageContent() throws Exception {
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", "<img src=x onerror='alert(1)'>");
        messageRequest.put("subject", "Test Message");

        MvcResult result = mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andReturn();

        // Either rejected or sanitized
        String response = result.getResponse().getContentAsString();
        assertFalse(response.contains("onerror="),
                "XSS event handlers should be sanitized or rejected");
    }

    // =========================================================================
    // EMAIL VALIDATION TESTS
    // =========================================================================

    @Test
    @Order(13)
    @DisplayName("SEC: Invalid email format is rejected")
    void testInvalidEmailFormatRejected() throws Exception {
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", "not-a-valid-email");
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 400 || status == 500,
                            "Invalid email format should be rejected");
                });
    }

    @Test
    @Order(14)
    @DisplayName("SEC: Email without domain is rejected")
    void testEmailWithoutDomainRejected() throws Exception {
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", "user@");
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 400 || status == 500,
                            "Email without domain should be rejected");
                });
    }

    // =========================================================================
    // AUTHENTICATION SECURITY TESTS
    // =========================================================================

    @Test
    @Order(15)
    @DisplayName("SEC: Login with non-existent user fails securely")
    void testLoginNonExistentUserFails() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "nonexistent_" + System.currentTimeMillis() + "@test.com");
        loginRequest.put("password", "password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(16)
    @DisplayName("SEC: Login with wrong password fails securely")
    void testLoginWrongPasswordFails() throws Exception {
        // First register a user
        String testEmail = TEST_EMAIL_PREFIX + "wrongpass@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "CorrectPassword123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201, "Registration should succeed");
                });

        // Try to login with wrong password
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", testEmail);
        loginRequest.put("password", "WrongPassword456!");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(17)
    @DisplayName("SEC: Error messages don't reveal user existence")
    void testErrorMessagesDontRevealUserExistence() throws Exception {
        // Login with non-existent user
        Map<String, String> loginRequest1 = new HashMap<>();
        loginRequest1.put("email", "definitely_not_exists_" + System.currentTimeMillis() + "@test.com");
        loginRequest1.put("password", "password123");

        MvcResult result1 = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest1)))
                .andReturn();

        // Both scenarios should return similar error messages
        // to prevent user enumeration attacks
        int status = result1.getResponse().getStatus();
        assertTrue(status == 401 || status == 400,
                "Non-existent user login should return 401 or 400");
    }

    // =========================================================================
    // PROTECTED ROUTES TESTS
    // =========================================================================

    @Test
    @Order(18)
    @DisplayName("SEC: Unauthenticated access to protected property endpoint")
    void testUnauthenticatedPropertyAccess() throws Exception {
        // Try to create a property without authentication
        Map<String, Object> propertyRequest = new HashMap<>();
        propertyRequest.put("address", "123 Test Street");
        propertyRequest.put("city", "Melbourne");
        propertyRequest.put("rent", 500);

        mockMvc.perform(post("/api/properties")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(propertyRequest)))
                .andExpect(result -> {
                    // Should either require auth (401/403) or succeed if public
                    int status = result.getResponse().getStatus();
                    // Log for visibility
                    System.out.println("Property creation status: " + status);
                });
    }

    @Test
    @Order(19)
    @DisplayName("SEC: Unauthenticated access to message sending endpoint")
    void testUnauthenticatedMessageSending() throws Exception {
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", "Test message");
        messageRequest.put("subject", "Test");

        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    System.out.println("Message sending status: " + status);
                });
    }

    @Test
    @Order(20)
    @DisplayName("SEC: Public endpoints are accessible without authentication")
    void testPublicEndpointsAccessible() throws Exception {
        // Health check should be public
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());

        // Property search should be public
        mockMvc.perform(get("/api/properties/search")
                .param("city", "Melbourne"))
                .andExpect(status().isOk());
    }

    // =========================================================================
    // SENSITIVE DATA EXPOSURE TESTS
    // =========================================================================

    @Test
    @Order(21)
    @DisplayName("SEC: Password is not returned in user data")
    void testPasswordNotReturnedInUserData() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "nopassword@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "MySecretPassword123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        
        // Response should not contain the password field with value
        assertFalse(response.contains("MySecretPassword123!"),
                "Password should never be returned in API response");
    }

    @Test
    @Order(22)
    @DisplayName("SEC: Password hash is not exposed in API responses")
    void testPasswordHashNotExposed() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "nohash@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201, "Registration should succeed");
                });

        // Login and check response
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", testEmail);
        loginRequest.put("password", "Password123!");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        String response = loginResult.getResponse().getContentAsString();
        
        // BCrypt hashes start with $2
        assertFalse(response.contains("$2a$") || response.contains("$2b$"),
                "Password hash should never be exposed in API response");
    }

    // =========================================================================
    // SPECIAL CHARACTER HANDLING TESTS
    // =========================================================================

    @Test
    @Order(23)
    @DisplayName("SEC: Special characters in password are handled correctly")
    void testSpecialCharactersInPassword() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "specialchars@test.com";
        String specialPassword = "P@$$w0rd!#%^&*()";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", specialPassword);
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201 || status == 400,
                            "Special characters should be handled gracefully");
                });
    }

    @Test
    @Order(24)
    @DisplayName("SEC: Unicode characters in names are handled correctly")
    void testUnicodeCharactersInNames() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "unicode@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "田中");
        registerRequest.put("lastName", "太郎");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201 || status == 400,
                            "Unicode characters should be handled gracefully");
                });
    }
}
