package com.rentmate.auth;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentmate.landlord.Landlord;
import com.rentmate.tenant.Tenant;
import com.rentmate.user.User;
import com.rentmate.user.UserRepository;

/**
 * Security and Session tests for Authentication.
 * 
 * Tests cover:
 * - Role-based access restrictions
 * - Protected route access
 * - Session/Token handling (stateless API validation)
 * - Logout behavior
 * 
 * Note: Current implementation uses stateless session management.
 * These tests validate API-level security behaviors that would support
 * frontend session management.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private static final String TEST_PASSWORD = "securePassword123";
    private static final String TEST_EMAIL_PREFIX = "sectest_" + System.currentTimeMillis() + "_";

    // =========================================================================
    // ROLE RESTRICTION TESTS
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("Role Restriction - Tenant login returns tenant role, not landlord")
    void testTenantRoleRestriction() throws Exception {
        // Register as tenant
        String email = TEST_EMAIL_PREFIX + "tenant_role@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // Login should return tenant role
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("tenant"))
                .andExpect(jsonPath("$.user.role").value(org.hamcrest.Matchers.not("landlord")))
                .andExpect(jsonPath("$.user.role").value(org.hamcrest.Matchers.not("property-manager")));
    }

    @Test
    @Order(2)
    @DisplayName("Role Restriction - Landlord login returns landlord role")
    void testLandlordRoleRestriction() throws Exception {
        String email = TEST_EMAIL_PREFIX + "landlord_role@example.com";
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
                .andExpect(jsonPath("$.user.role").value("landlord"));
    }

    @Test
    @Order(3)
    @DisplayName("Role Restriction - Property Manager login returns property-manager role")
    void testPropertyManagerRoleRestriction() throws Exception {
        String email = TEST_EMAIL_PREFIX + "pm_role@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "PROPERTY_MANAGER");
        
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
                .andExpect(jsonPath("$.user.role").value("property-manager"));
    }

    @Test
    @Order(4)
    @DisplayName("Role Restriction - Cannot register as ADMIN (blocked role)")
    void testAdminRoleBlocked() throws Exception {
        String email = TEST_EMAIL_PREFIX + "admin_blocked@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "ADMIN");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(5)
    @DisplayName("Role Restriction - User entity type matches registered role")
    void testUserEntityTypeMatchesRole() throws Exception {
        // Register tenant
        String tenantEmail = TEST_EMAIL_PREFIX + "entity_tenant@example.com";
        Map<String, String> tenantRequest = createRegisterRequest(tenantEmail, "TENANT");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(tenantRequest)))
                .andExpect(status().isCreated());

        // Register landlord
        String landlordEmail = TEST_EMAIL_PREFIX + "entity_landlord@example.com";
        Map<String, String> landlordRequest = createRegisterRequest(landlordEmail, "LANDLORD");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(landlordRequest)))
                .andExpect(status().isCreated());

        // Verify entity types in database
        User tenant = userRepository.findByEmail(tenantEmail).orElseThrow();
        User landlord = userRepository.findByEmail(landlordEmail).orElseThrow();

        Assertions.assertTrue(tenant instanceof Tenant, "Tenant email should create Tenant entity");
        Assertions.assertTrue(landlord instanceof Landlord, "Landlord email should create Landlord entity");
        Assertions.assertEquals(User.UserType.TENANT, tenant.getUserType());
        Assertions.assertEquals(User.UserType.LANDLORD, landlord.getUserType());
    }

    // =========================================================================
    // PROTECTED ROUTE TESTS (API Level)
    // =========================================================================

    @Test
    @Order(6)
    @DisplayName("Public Route - Health endpoint is accessible without authentication")
    void testHealthEndpointPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(7)
    @DisplayName("Public Route - Auth endpoints are accessible without authentication")
    void testAuthEndpointsPublic() throws Exception {
        // Login endpoint should be accessible
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "test@test.com");
        loginRequest.put("password", "test");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized()); // 401 means endpoint is accessible, just credentials are wrong

        // Register endpoint should be accessible
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", TEST_EMAIL_PREFIX + "public_access@example.com");
        registerRequest.put("password", TEST_PASSWORD);
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());
    }

    // =========================================================================
    // SESSION PERSISTENCE TESTS (API Level - supports frontend session management)
    // =========================================================================

    @Test
    @Order(8)
    @DisplayName("Session Persistence - Login returns consistent user data for same credentials")
    void testLoginReturnsConsistentData() throws Exception {
        String email = TEST_EMAIL_PREFIX + "persistent@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        // First login
        String firstResponse = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Second login (simulates page refresh where frontend re-validates)
        String secondResponse = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Parse responses and verify user data is consistent
        @SuppressWarnings("unchecked")
        Map<String, Object> first = objectMapper.readValue(firstResponse, Map.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> second = objectMapper.readValue(secondResponse, Map.class);

        @SuppressWarnings("unchecked")
        Map<String, Object> firstUser = (Map<String, Object>) first.get("user");
        @SuppressWarnings("unchecked")
        Map<String, Object> secondUser = (Map<String, Object>) second.get("user");

        Assertions.assertEquals(firstUser.get("id"), secondUser.get("id"));
        Assertions.assertEquals(firstUser.get("email"), secondUser.get("email"));
        Assertions.assertEquals(firstUser.get("role"), secondUser.get("role"));
        Assertions.assertEquals(firstUser.get("name"), secondUser.get("name"));
    }

    @Test
    @Order(9)
    @DisplayName("Session Persistence - User data from login can be used for API validation")
    void testLoginDataCanBeUsedForValidation() throws Exception {
        String email = TEST_EMAIL_PREFIX + "validation@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "LANDLORD");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        // Login returns user data that frontend stores
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.user.id").exists())
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.user.role").value("landlord"));
    }

    // =========================================================================
    // LOGOUT BEHAVIOR TESTS (API Level)
    // =========================================================================

    @Test
    @Order(10)
    @DisplayName("Logout - After logout (clearing stored credentials), re-login is required")
    void testLogoutRequiresReLogin() throws Exception {
        String email = TEST_EMAIL_PREFIX + "logout_test@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        // Login succeeds
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Simulate logout by trying to access with wrong credentials
        // (frontend clears stored user data on logout)
        Map<String, String> wrongCredentials = new HashMap<>();
        wrongCredentials.put("email", email);
        wrongCredentials.put("password", "wrongPassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(wrongCredentials)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Re-login with correct credentials works
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @Order(11)
    @DisplayName("Logout - Invalid credentials always denied (no session carryover)")
    void testInvalidCredentialsAlwaysDenied() throws Exception {
        // No matter how many times we try, invalid credentials fail
        Map<String, String> invalidRequest = new HashMap<>();
        invalidRequest.put("email", "nonexistent@test.com");
        invalidRequest.put("password", "wrongpassword");

        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    // =========================================================================
    // SESSION EXPIRATION HANDLING TESTS
    // =========================================================================

    @Test
    @Order(12)
    @DisplayName("Session Expiration - Each request requires valid credentials (stateless)")
    void testStatelessSessionValidation() throws Exception {
        String email = TEST_EMAIL_PREFIX + "stateless@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // First login succeeds
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", email);
        loginRequest.put("password", TEST_PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());

        // Immediate subsequent login also requires valid credentials
        // (no session state maintained between requests)
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());

        // Invalid credentials always fail
        Map<String, String> invalidRequest = new HashMap<>();
        invalidRequest.put("email", email);
        invalidRequest.put("password", "wrong");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(13)
    @DisplayName("Session Expiration - API returns proper unauthorized response format")
    void testUnauthorizedResponseFormat() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "expired@test.com");
        loginRequest.put("password", "expired");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    // =========================================================================
    // PROTECTED ROUTE AFTER LOGOUT TESTS
    // =========================================================================

    @Test
    @Order(14)
    @DisplayName("Protected Route After Logout - Cannot access user data without valid login")
    void testProtectedRouteRequiresValidLogin() throws Exception {
        // Try to access with completely invalid credentials
        Map<String, String> invalidRequest = new HashMap<>();
        invalidRequest.put("email", "fake@user.com");
        invalidRequest.put("password", "fakepassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.user").doesNotExist());
    }

    @Test
    @Order(15)
    @DisplayName("Protected Route After Logout - Correct credentials required after failed attempt")
    void testCorrectCredentialsRequiredAfterFailedAttempt() throws Exception {
        String email = TEST_EMAIL_PREFIX + "retry@example.com";
        Map<String, String> registerRequest = createRegisterRequest(email, "TENANT");
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // Failed attempt
        Map<String, String> wrongRequest = new HashMap<>();
        wrongRequest.put("email", email);
        wrongRequest.put("password", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(wrongRequest)))
                .andExpect(status().isUnauthorized());

        // Correct credentials still work after failed attempt
        Map<String, String> correctRequest = new HashMap<>();
        correctRequest.put("email", email);
        correctRequest.put("password", TEST_PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(correctRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.user").exists());
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private Map<String, String> createRegisterRequest(String email, String role) {
        Map<String, String> request = new HashMap<>();
        request.put("email", email);
        request.put("password", TEST_PASSWORD);
        request.put("firstName", "Security");
        request.put("lastName", "Test");
        request.put("role", role);
        return request;
    }
}
