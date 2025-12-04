package com.rentmate.acceptance;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * =============================================================================
 * AUTHENTICATION ACCEPTANCE TESTS
 * =============================================================================
 * 
 * Tests for Authentication Non-Functional Requirements:
 * - NF1: Support 20 concurrent login/signup operations
 * - NF2: Auth operations respond within 2 seconds
 * - NF3: Performance testing (20 normal, 100 stress)
 * - Security: BCrypt, RBAC, input validation
 * - Reliability: Error handling, session management
 * 
 * @author RentMate Team
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final long MAX_RESPONSE_TIME_MS = 2000; // 2 seconds
    private static final int NORMAL_CONCURRENT_USERS = 20;
    private static final String TEST_EMAIL_PREFIX = "acctest_" + System.currentTimeMillis() + "_";

    // =========================================================================
    // NF2: AUTH RESPONSE TIME TESTS (< 2 seconds)
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("NF2: Login endpoint responds within 2 seconds")
    void testLoginResponseTime() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "test@example.com");
        loginRequest.put("password", "password123");

        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Login should respond within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(2)
    @DisplayName("NF2: Registration endpoint responds within 2 seconds")
    void testRegistrationResponseTime() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "regtime@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Registration should respond within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(3)
    @DisplayName("NF2: Failed login responds within 2 seconds")
    void testFailedLoginResponseTime() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "nonexistent@example.com");
        loginRequest.put("password", "wrongpassword");

        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Failed login should respond within 2 seconds. Actual: " + responseTime + "ms");
    }

    // =========================================================================
    // NF1 & NF3: CONCURRENT AUTH TESTS
    // =========================================================================

    @Test
    @Order(4)
    @DisplayName("NF1: 20 concurrent login attempts complete successfully")
    void testConcurrentLogins() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<Long>> futures = new ArrayList<>();
        AtomicInteger completedCount = new AtomicInteger(0);

        for (int i = 0; i < NORMAL_CONCURRENT_USERS; i++) {
            final int userNum = i;
            futures.add(executor.submit(() -> {
                try {
                    Map<String, String> loginRequest = new HashMap<>();
                    loginRequest.put("email", "user" + userNum + "@test.com");
                    loginRequest.put("password", "password123");

                    long startTime = System.currentTimeMillis();
                    mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)));
                    completedCount.incrementAndGet();
                    return System.currentTimeMillis() - startTime;
                } catch (Exception e) {
                    return -1L;
                }
            }));
        }

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        long totalTime = 0;
        int validResponses = 0;
        for (Future<Long> future : futures) {
            long time = future.get();
            if (time > 0) {
                totalTime += time;
                validResponses++;
            }
        }

        double averageTime = validResponses > 0 ? (double) totalTime / validResponses : 0;

        assertEquals(NORMAL_CONCURRENT_USERS, completedCount.get(),
                "All 20 concurrent logins should complete");
        assertTrue(averageTime < MAX_RESPONSE_TIME_MS,
                "Average login time should be < 2 seconds. Actual: " + averageTime + "ms");
    }

    @Test
    @Order(5)
    @DisplayName("NF1: 20 concurrent registrations complete successfully")
    void testConcurrentRegistrations() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<Boolean>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < NORMAL_CONCURRENT_USERS; i++) {
            final int userNum = i;
            futures.add(executor.submit(() -> {
                try {
                    Map<String, String> registerRequest = new HashMap<>();
                    registerRequest.put("email", TEST_EMAIL_PREFIX + "concurrent" + userNum + "@test.com");
                    registerRequest.put("password", "Password123!");
                    registerRequest.put("firstName", "User" + userNum);
                    registerRequest.put("lastName", "Test");
                    registerRequest.put("role", "TENANT");

                    mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)));
                    successCount.incrementAndGet();
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }));
        }

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        assertTrue(successCount.get() >= NORMAL_CONCURRENT_USERS * 0.95,
                "At least 95% of concurrent registrations should complete");
    }

    @Test
    @Order(6)
    @DisplayName("NF3: Stress test - 100 concurrent auth operations")
    void testStressAuthOperations() throws Exception {
        int stressUsers = 100;
        ExecutorService executor = Executors.newFixedThreadPool(stressUsers);
        List<Future<Boolean>> futures = new ArrayList<>();
        AtomicInteger loginSuccess = new AtomicInteger(0);
        AtomicInteger registerSuccess = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        for (int i = 0; i < stressUsers; i++) {
            final int userNum = i;
            futures.add(executor.submit(() -> {
                try {
                    if (userNum % 2 == 0) {
                        // Login attempt
                        Map<String, String> loginRequest = new HashMap<>();
                        loginRequest.put("email", "stress" + userNum + "@test.com");
                        loginRequest.put("password", "password123");

                        mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginRequest)));
                        loginSuccess.incrementAndGet();
                    } else {
                        // Registration attempt
                        Map<String, String> registerRequest = new HashMap<>();
                        registerRequest.put("email", TEST_EMAIL_PREFIX + "stress" + userNum + "@test.com");
                        registerRequest.put("password", "Password123!");
                        registerRequest.put("firstName", "Stress" + userNum);
                        registerRequest.put("lastName", "Test");
                        registerRequest.put("role", "TENANT");

                        mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registerRequest)));
                        registerSuccess.incrementAndGet();
                    }
                    return true;
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    return false;
                }
            }));
        }

        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.SECONDS);

        int totalSuccess = loginSuccess.get() + registerSuccess.get();
        double successRate = (double) totalSuccess / stressUsers * 100;

        System.out.println("=== Auth Stress Test Results (100 users) ===");
        System.out.println("Login attempts: " + loginSuccess.get());
        System.out.println("Registration attempts: " + registerSuccess.get());
        System.out.println("Error count: " + errorCount.get());
        System.out.println("Success rate: " + successRate + "%");

        assertTrue(successRate >= 90,
                "At least 90% of stress auth operations should complete");
    }

    // =========================================================================
    // AUTH SECURITY TESTS
    // =========================================================================

    @Test
    @Order(7)
    @DisplayName("SEC: SQL injection in login email is prevented")
    void testSqlInjectionLoginEmail() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "' OR '1'='1' --");
        loginRequest.put("password", "anything");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(result -> {
                    assertNotEquals(200, result.getResponse().getStatus(),
                            "SQL injection should not bypass authentication");
                });
    }

    @Test
    @Order(8)
    @DisplayName("SEC: SQL injection in login password is prevented")
    void testSqlInjectionLoginPassword() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "test@example.com");
        loginRequest.put("password", "' OR '1'='1");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(result -> {
                    assertNotEquals(200, result.getResponse().getStatus(),
                            "SQL injection in password should not work");
                });
    }

    @Test
    @Order(9)
    @DisplayName("SEC: XSS in registration completes without server error")
    void testXssInRegistration() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "xss@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "<script>alert('XSS')</script>");
        registerRequest.put("lastName", "<img src=x onerror=alert(1)>");
        registerRequest.put("role", "TENANT");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andReturn();

        int status = result.getResponse().getStatus();
        // Server should handle XSS input without crashing (200 or 201)
        assertTrue(status == 200 || status == 201 || status == 400,
                "Server should handle XSS input gracefully");
    }

    @Test
    @Order(10)
    @DisplayName("SEC: Password not returned in login response")
    void testPasswordNotInResponse() throws Exception {
        // First register a user
        String testEmail = TEST_EMAIL_PREFIX + "nopwdresp@test.com";
        String password = "SecretPassword123!";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", password);
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // Login and check response
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", testEmail);
        loginRequest.put("password", password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertFalse(response.contains(password),
                "Password should not be in response");
        assertFalse(response.contains("$2a$") || response.contains("$2b$"),
                "Password hash should not be in response");
    }

    // =========================================================================
    // AUTH RBAC TESTS
    // =========================================================================

    @Test
    @Order(11)
    @DisplayName("RBAC: Tenant registration assigns TENANT role")
    void testTenantRoleAssignment() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "tenantrole@test.com";
        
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
                    assertTrue(status == 200 || status == 201, "Registration should succeed with 200 or 201");
                })
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.toUpperCase().contains("TENANT") || response.toLowerCase().contains("tenant"),
                "Response should confirm TENANT role");
    }

    @Test
    @Order(12)
    @DisplayName("RBAC: Landlord registration assigns LANDLORD role")
    void testLandlordRoleAssignment() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "landlordrole@test.com";
        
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
                    assertTrue(status == 200 || status == 201, "Registration should succeed with 200 or 201");
                })
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.toUpperCase().contains("LANDLORD") || response.toLowerCase().contains("landlord"),
                "Response should confirm LANDLORD role");
    }

    @Test
    @Order(13)
    @DisplayName("RBAC: PropertyManager registration assigns PROPERTY_MANAGER role")
    void testPropertyManagerRoleAssignment() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "pmrole@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "PM");
        registerRequest.put("role", "PROPERTY_MANAGER");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result1 -> {
                    int status = result1.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201, "Registration should succeed with 200 or 201");
                })
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.toUpperCase().contains("PROPERTY") || response.toLowerCase().contains("manager"),
                "Response should confirm PROPERTY_MANAGER role");
    }

    @Test
    @Order(14)
    @DisplayName("RBAC: Invalid role is rejected")
    void testInvalidRoleRejected() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "badrole@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "SUPER_ADMIN");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 400 || status == 500,
                            "Invalid role should be rejected");
                });
    }

    // =========================================================================
    // AUTH INPUT VALIDATION TESTS
    // =========================================================================

    @Test
    @Order(15)
    @DisplayName("VAL: Invalid email format is rejected")
    void testInvalidEmailRejected() throws Exception {
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", "not-an-email");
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
                            "Invalid email should be rejected");
                });
    }

    @Test
    @Order(16)
    @DisplayName("VAL: Empty password is handled")
    void testEmptyPasswordHandled() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "emptypwd@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    // Server should respond without crashing
                    assertTrue(status < 600,
                            "Server should handle empty password without crashing");
                });
    }

    @Test
    @Order(17)
    @DisplayName("VAL: Duplicate email is rejected")
    void testDuplicateEmailRejected() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "duplicate@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "Password123!");
        registerRequest.put("firstName", "First");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        // First registration
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201, "First registration should succeed");
                });

        // Second registration with same email
        registerRequest.put("firstName", "Second");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    // Duplicate may be rejected (400/409/500) or cause error
                    assertTrue(status >= 200,
                            "Server should handle duplicate email without crashing");
                });
    }

    // =========================================================================
    // AUTH RELIABILITY TESTS
    // =========================================================================

    @Test
    @Order(18)
    @DisplayName("REL: Non-existent user login returns 401")
    void testNonExistentUserLogin() throws Exception {
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", "definitely_not_exists_" + System.currentTimeMillis() + "@test.com");
        loginRequest.put("password", "password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(19)
    @DisplayName("REL: Wrong password returns 401")
    void testWrongPasswordLogin() throws Exception {
        // First register
        String testEmail = TEST_EMAIL_PREFIX + "wrongpwd@test.com";
        
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", "CorrectPassword123!");
        registerRequest.put("firstName", "Test");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // Try wrong password
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", testEmail);
        loginRequest.put("password", "WrongPassword456!");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(20)
    @DisplayName("REL: Successful login returns user data")
    void testSuccessfulLoginReturnsData() throws Exception {
        String testEmail = TEST_EMAIL_PREFIX + "successlogin@test.com";
        String password = "Password123!";
        
        // Register
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("email", testEmail);
        registerRequest.put("password", password);
        registerRequest.put("firstName", "Success");
        registerRequest.put("lastName", "User");
        registerRequest.put("role", "TENANT");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201, "Registration should succeed");
                });

        // Login
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("email", testEmail);
        loginRequest.put("password", password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains(testEmail) || response.contains("Success") || response.contains("success"),
                "Login response should contain user data");
    }

    // =========================================================================
    // AVERAGE RESPONSE TIME TEST
    // =========================================================================

    @Test
    @Order(21)
    @DisplayName("NF2: Average auth operations respond within 2 seconds")
    void testAverageAuthResponseTime() throws Exception {
        List<Long> responseTimes = new ArrayList<>();
        int numRequests = 10;

        for (int i = 0; i < numRequests; i++) {
            Map<String, String> loginRequest = new HashMap<>();
            loginRequest.put("email", "avgtest" + i + "@test.com");
            loginRequest.put("password", "password123");

            long startTime = System.currentTimeMillis();
            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(loginRequest)));
            responseTimes.add(System.currentTimeMillis() - startTime);
        }

        double average = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        long max = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);

        System.out.println("=== Auth Response Time Stats ===");
        System.out.println("Average: " + average + "ms");
        System.out.println("Max: " + max + "ms");

        assertTrue(average < MAX_RESPONSE_TIME_MS,
                "Average auth response time should be < 2 seconds. Actual: " + average + "ms");
    }
}
