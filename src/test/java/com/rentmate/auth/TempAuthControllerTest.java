package com.rentmate.auth;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentmate.landlord.Landlord;
import com.rentmate.propertymanager.PropertyManager;
import com.rentmate.tenant.Tenant;
import com.rentmate.user.User;
import com.rentmate.user.UserRepository;

/**
 * Integration tests for TempAuthController (Authentication API).
 * 
 * Tests cover:
 * - Successful signup with different roles
 * - Successful login
 * - Invalid login attempts
 * - Duplicate email registration
 * - Invalid role registration
 * - Password hashing verification
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TempAuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // Test user data - use UUID to ensure unique emails per test run
    private static final String TEST_PASSWORD = "testPassword123";
    private static final String TEST_EMAIL_PREFIX = "authtest_" + System.currentTimeMillis() + "_";

    // =========================================================================
    // SUCCESSFUL SIGNUP TESTS
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("Successful Signup - Tenant role creates account and stores in database")
    void testSuccessfulSignupTenant() throws Exception {
        String email = TEST_EMAIL_PREFIX + "tenant@example.com";
        Map<String, String> request = createRegisterRequest(email, "TENANT");

        // Perform signup request
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.user.role").value("tenant"))
                .andReturn();

        // Verify user is stored in database
        Optional<User> savedUser = userRepository.findByEmail(email);
        assertTrue(savedUser.isPresent(), "User should be saved in database");
        assertEquals(email, savedUser.get().getEmail());
        assertEquals(User.UserType.TENANT, savedUser.get().getUserType());
        assertTrue(savedUser.get() instanceof Tenant, "User should be Tenant instance");
        
        // Verify password is hashed (not stored in plain text)
        assertNotEquals(TEST_PASSWORD, savedUser.get().getPasswordHash());
        assertTrue(passwordEncoder.matches(TEST_PASSWORD, savedUser.get().getPasswordHash()));
    }

    @Test
    @Order(2)
    @DisplayName("Successful Signup - Landlord role creates account")
    void testSuccessfulSignupLandlord() throws Exception {
        String email = TEST_EMAIL_PREFIX + "landlord@example.com";
        Map<String, String> request = createRegisterRequest(email, "LANDLORD");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.user.role").value("landlord"));

        // Verify correct entity type in database
        Optional<User> savedUser = userRepository.findByEmail(email);
        assertTrue(savedUser.isPresent());
        assertTrue(savedUser.get() instanceof Landlord, "User should be Landlord instance");
        assertEquals(User.UserType.LANDLORD, savedUser.get().getUserType());
    }

    @Test
    @Order(3)
    @DisplayName("Successful Signup - Property Manager role creates account")
    void testSuccessfulSignupPropertyManager() throws Exception {
        String email = TEST_EMAIL_PREFIX + "pm@example.com";
        Map<String, String> request = createRegisterRequest(email, "PROPERTY_MANAGER");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.user.role").value("property-manager"));

        // Verify correct entity type in database
        Optional<User> savedUser = userRepository.findByEmail(email);
        assertTrue(savedUser.isPresent());
        assertTrue(savedUser.get() instanceof PropertyManager, "User should be PropertyManager instance");
        assertEquals(User.UserType.PROPERTY_MANAGER, savedUser.get().getUserType());
    }

    @Test
    @Order(4)
    @DisplayName("Successful Signup - Alternative role format (property-manager) works")
    void testSuccessfulSignupAlternativeRoleFormat() throws Exception {
        String email = TEST_EMAIL_PREFIX + "pm2@example.com";
        Map<String, String> request = createRegisterRequest(email, "property-manager");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.user.role").value("property-manager"));
    }

    // =========================================================================
    // SUCCESSFUL LOGIN TESTS
    // =========================================================================

    @Test
    @Order(5)
    @DisplayName("Successful Login - Registered user with valid credentials gets user data")
    void testSuccessfulLogin() throws Exception {
        // First, register a user
        String email = TEST_EMAIL_PREFIX + "logintest@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // Now login with valid credentials
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.user").exists())
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.user.role").value("tenant"))
                .andExpect(jsonPath("$.user.name").value("Test User"))
                .andExpect(jsonPath("$.user.id").exists());
    }

    @Test
    @Order(6)
    @DisplayName("Successful Login - Landlord role returns correct role in response")
    void testSuccessfulLoginLandlordRole() throws Exception {
        String email = TEST_EMAIL_PREFIX + "landlordlogin@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "LANDLORD");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.user.role").value("landlord"));
    }

    // =========================================================================
    // INVALID LOGIN TESTS
    // =========================================================================

    @Test
    @Order(7)
    @DisplayName("Invalid Login - Wrong password returns 401 with error message")
    void testInvalidLoginWrongPassword() throws Exception {
        // First register a user
        String email = TEST_EMAIL_PREFIX + "wrongpwd@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // Try to login with wrong password
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", "wrongPassword123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    @Order(8)
    @DisplayName("Invalid Login - Non-existent email returns 401")
    void testInvalidLoginNonExistentEmail() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "nonexistent@example.com");
        loginRequest.put("password", TEST_PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    @Order(9)
    @DisplayName("Invalid Login - Empty password returns 401")
    void testInvalidLoginEmptyPassword() throws Exception {
        String email = TEST_EMAIL_PREFIX + "emptypwd@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", "");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(10)
    @DisplayName("Invalid Login - Null password returns 401")
    void testInvalidLoginNullPassword() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "test@example.com");
        // No password field

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    // =========================================================================
    // REGISTRATION ERROR TESTS
    // =========================================================================

    @Test
    @Order(11)
    @DisplayName("Signup Error - Duplicate email returns 400")
    void testSignupDuplicateEmail() throws Exception {
        String email = TEST_EMAIL_PREFIX + "duplicate@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        // First registration should succeed
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // Second registration with same email should fail
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    @Order(12)
    @DisplayName("Signup Error - Invalid role returns 400")
    void testSignupInvalidRole() throws Exception {
        String email = TEST_EMAIL_PREFIX + "invalidrole@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "ADMIN");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @Order(13)
    @DisplayName("Signup Error - Unknown role returns 400")
    void testSignupUnknownRole() throws Exception {
        String email = TEST_EMAIL_PREFIX + "unknownrole@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "SUPERUSER");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(14)
    @DisplayName("Signup Error - Null role returns 400")
    void testSignupNullRole() throws Exception {
        String email = TEST_EMAIL_PREFIX + "nullrole@example.com";
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", email);
        registerRequest.put("password", TEST_PASSWORD);
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        // No role field

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    // =========================================================================
    // PASSWORD SECURITY TESTS
    // =========================================================================

    @Test
    @Order(15)
    @DisplayName("Password is hashed using BCrypt and not stored in plain text")
    void testPasswordIsHashedNotPlainText() throws Exception {
        String email = TEST_EMAIL_PREFIX + "hashtest@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        Optional<User> savedUser = userRepository.findByEmail(email);
        assertTrue(savedUser.isPresent());
        
        String storedHash = savedUser.get().getPasswordHash();
        
        // Password should not be stored as plain text
        assertNotEquals(TEST_PASSWORD, storedHash);
        
        // Password should be a BCrypt hash (starts with $2a$, $2b$, or $2y$)
        assertTrue(storedHash.startsWith("$2"), "Password should be BCrypt hashed");
        
        // BCrypt encoder should verify the password
        assertTrue(passwordEncoder.matches(TEST_PASSWORD, storedHash));
    }

    @Test
    @Order(16)
    @DisplayName("Login response does not contain password hash")
    void testLoginResponseNoPasswordHash() throws Exception {
        String email = TEST_EMAIL_PREFIX + "nopwdhash@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        assertFalse(responseBody.contains("password"), "Response should not contain password field");
        assertFalse(responseBody.contains("passwordHash"), "Response should not contain passwordHash field");
    }

    // =========================================================================
    // USER DATA VERIFICATION TESTS
    // =========================================================================

    @Test
    @Order(17)
    @DisplayName("Signup stores all user fields correctly")
    void testSignupStoresAllFields() throws Exception {
        String email = TEST_EMAIL_PREFIX + "allfields@example.com";
        Map<String, String> request = new HashMap<>();
        request.put("email", email);
        request.put("password", TEST_PASSWORD);
        request.put("firstName", "John");
        request.put("lastName", "Doe");
        request.put("phoneNumber", "123-456-7890");
        request.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.name").value("John Doe"));

        Optional<User> savedUser = userRepository.findByEmail(email);
        assertTrue(savedUser.isPresent());
        assertEquals("John", savedUser.get().getFirstName());
        assertEquals("Doe", savedUser.get().getLastName());
        assertEquals("123-456-7890", savedUser.get().getPhoneNumber());
        assertTrue(savedUser.get().getIsActive());
        assertNotNull(savedUser.get().getCreatedAt());
    }

    @Test
    @Order(18)
    @DisplayName("Login returns correct user ID from database")
    void testLoginReturnsCorrectUserId() throws Exception {
        String email = TEST_EMAIL_PREFIX + "userid@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // Get the user ID from database
        Optional<User> savedUser = userRepository.findByEmail(email);
        assertTrue(savedUser.isPresent());
        String expectedId = savedUser.get().getUserId().toString();

        // Login and verify ID matches
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.id").value(expectedId));
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private Map<String, String> createRegisterRequest(String email, String role) {
        Map<String, String> request = new HashMap<>();
        request.put("email", email);
        request.put("password", TEST_PASSWORD);
        request.put("firstName", "Test");
        request.put("lastName", "User");
        request.put("role", role);
        return request;
    }
}
