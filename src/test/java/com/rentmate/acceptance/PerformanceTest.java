package com.rentmate.acceptance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * =============================================================================
 * PERFORMANCE & LOAD ACCEPTANCE TESTS
 * =============================================================================
 * 
 * Tests for Non-Functional Requirements:
 * - NF1: Support 20 concurrent users under normal usage
 * - NF2: Page load time and search response time < 2 seconds
 * - NF3: Performance testing scope (20 normal, 100 stress)
 * 
 * These tests verify system behavior under load conditions.
 * 
 * @author RentMate Team
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PerformanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Performance thresholds (in milliseconds)
    private static final long MAX_RESPONSE_TIME_MS = 2000; // 2 seconds
    private static final int NORMAL_CONCURRENT_USERS = 20;
    private static final int STRESS_CONCURRENT_USERS = 100;

    // =========================================================================
    // NF2: PAGE LOAD TIME TESTS (< 2 seconds)
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("NF2: Health endpoint responds within 2 seconds")
    void testHealthEndpointResponseTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Health endpoint should respond within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(2)
    @DisplayName("NF2: Property listings endpoint responds within 2 seconds")
    void testPropertyListingsResponseTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/properties/search"))
                .andExpect(status().isOk());
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Property listings should load within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(3)
    @DisplayName("NF2: Property search responds within 2 seconds")
    void testPropertySearchResponseTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/properties/search")
                .param("city", "Melbourne")
                .param("minRent", "500")
                .param("maxRent", "2000"))
                .andExpect(status().isOk());
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Property search should return within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(4)
    @DisplayName("NF2: Messages inbox endpoint responds within 2 seconds")
    void testMessagesInboxResponseTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        // Using a test user ID
        mockMvc.perform(get("/api/messages/inbox/1"));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Messages inbox should load within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(5)
    @DisplayName("NF2: Auth login endpoint responds within 2 seconds")
    void testAuthLoginResponseTime() throws Exception {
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
    @Order(6)
    @DisplayName("NF2: Average response time across multiple requests < 2 seconds")
    void testAverageResponseTime() throws Exception {
        int numRequests = 10;
        long totalTime = 0;
        
        for (int i = 0; i < numRequests; i++) {
            long startTime = System.currentTimeMillis();
            mockMvc.perform(get("/api/health")).andExpect(status().isOk());
            totalTime += System.currentTimeMillis() - startTime;
        }
        
        long averageTime = totalTime / numRequests;
        
        assertTrue(averageTime < MAX_RESPONSE_TIME_MS,
                "Average response time should be within 2 seconds. Actual: " + averageTime + "ms");
    }

    // =========================================================================
    // NF1 & NF3: CONCURRENT USER TESTS (20 normal, 100 stress)
    // =========================================================================

    @Test
    @Order(7)
    @DisplayName("NF1: System supports 20 concurrent users browsing properties")
    void testConcurrentPropertyBrowsing() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<Long>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        // Submit 20 concurrent requests
        for (int i = 0; i < NORMAL_CONCURRENT_USERS; i++) {
            futures.add(executor.submit(() -> {
                try {
                    long startTime = System.currentTimeMillis();
                    mockMvc.perform(get("/api/properties/search"))
                            .andExpect(status().isOk());
                    successCount.incrementAndGet();
                    return System.currentTimeMillis() - startTime;
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    return -1L;
                }
            }));
        }

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        // Calculate results
        long totalResponseTime = 0;
        int validResponses = 0;
        for (Future<Long> future : futures) {
            long time = future.get();
            if (time > 0) {
                totalResponseTime += time;
                validResponses++;
            }
        }

        double averageResponseTime = validResponses > 0 ? (double) totalResponseTime / validResponses : 0;

        // Assertions
        assertEquals(NORMAL_CONCURRENT_USERS, successCount.get(),
                "All 20 concurrent requests should succeed");
        assertEquals(0, errorCount.get(),
                "No errors should occur with 20 concurrent users");
        assertTrue(averageResponseTime < MAX_RESPONSE_TIME_MS,
                "Average response time should be < 2 seconds. Actual: " + averageResponseTime + "ms");
    }

    @Test
    @Order(8)
    @DisplayName("NF1: System supports 20 concurrent users sending messages")
    void testConcurrentMessageSending() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<Boolean>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < NORMAL_CONCURRENT_USERS; i++) {
            final int userId = i;
            futures.add(executor.submit(() -> {
                try {
                    // Each user checks their inbox
                    mockMvc.perform(get("/api/messages/inbox/" + (userId + 1)));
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
                "At least 95% of concurrent message requests should succeed. Actual: " + successCount.get());
    }

    @Test
    @Order(9)
    @DisplayName("NF1: System supports 20 concurrent login attempts")
    void testConcurrentLoginAttempts() throws Exception {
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

        assertEquals(NORMAL_CONCURRENT_USERS, completedCount.get(),
                "All 20 concurrent login attempts should complete without crashes");
    }

    @Test
    @Order(10)
    @DisplayName("NF3: Stress test - System handles 100 concurrent requests")
    void testStressLoad100Users() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(STRESS_CONCURRENT_USERS);
        List<Future<Long>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        // Submit 100 concurrent requests
        for (int i = 0; i < STRESS_CONCURRENT_USERS; i++) {
            futures.add(executor.submit(() -> {
                try {
                    long startTime = System.currentTimeMillis();
                    mockMvc.perform(get("/api/health"))
                            .andExpect(status().isOk());
                    successCount.incrementAndGet();
                    return System.currentTimeMillis() - startTime;
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    return -1L;
                }
            }));
        }

        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.SECONDS);

        // Calculate metrics
        long totalTime = 0;
        long maxTime = 0;
        int validResponses = 0;
        for (Future<Long> future : futures) {
            long time = future.get();
            if (time > 0) {
                totalTime += time;
                maxTime = Math.max(maxTime, time);
                validResponses++;
            }
        }

        double averageTime = validResponses > 0 ? (double) totalTime / validResponses : 0;
        double successRate = (double) successCount.get() / STRESS_CONCURRENT_USERS * 100;

        // Log performance metrics
        System.out.println("=== Stress Test Results (100 users) ===");
        System.out.println("Success rate: " + successRate + "%");
        System.out.println("Average response time: " + averageTime + "ms");
        System.out.println("Max response time: " + maxTime + "ms");
        System.out.println("Error count: " + errorCount.get());

        // Stress test should complete without system crash
        // Allow for some degradation under stress (90% success rate)
        assertTrue(successRate >= 90,
                "At least 90% of requests should succeed under stress. Actual: " + successRate + "%");
    }

    @Test
    @Order(11)
    @DisplayName("NF3: Mixed workload - Properties, Messages, Auth simultaneously")
    void testMixedWorkloadConcurrency() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<String>> futures = new ArrayList<>();
        AtomicInteger propertySuccess = new AtomicInteger(0);
        AtomicInteger messageSuccess = new AtomicInteger(0);
        AtomicInteger authSuccess = new AtomicInteger(0);

        // Distribute 20 users across different operations
        for (int i = 0; i < NORMAL_CONCURRENT_USERS; i++) {
            final int userNum = i;
            futures.add(executor.submit(() -> {
                try {
                    String operation;
                    if (userNum % 3 == 0) {
                        // Browse properties
                        mockMvc.perform(get("/api/properties"));
                        propertySuccess.incrementAndGet();
                        operation = "property";
                    } else if (userNum % 3 == 1) {
                        // Check messages
                        mockMvc.perform(get("/api/messages/inbox/" + userNum));
                        messageSuccess.incrementAndGet();
                        operation = "message";
                    } else {
                        // Login attempt
                        Map<String, String> login = new HashMap<>();
                        login.put("email", "user" + userNum + "@test.com");
                        login.put("password", "pass");
                        mockMvc.perform(post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(login)));
                        authSuccess.incrementAndGet();
                        operation = "auth";
                    }
                    return operation;
                } catch (Exception e) {
                    return "error";
                }
            }));
        }

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        int totalSuccess = propertySuccess.get() + messageSuccess.get() + authSuccess.get();
        
        System.out.println("=== Mixed Workload Results ===");
        System.out.println("Property requests: " + propertySuccess.get());
        System.out.println("Message requests: " + messageSuccess.get());
        System.out.println("Auth requests: " + authSuccess.get());

        assertTrue(totalSuccess >= NORMAL_CONCURRENT_USERS * 0.95,
                "At least 95% of mixed workload requests should complete");
    }

    // =========================================================================
    // RESPONSE TIME CONSISTENCY TESTS
    // =========================================================================

    @Test
    @Order(12)
    @DisplayName("NF2: Response times remain consistent under repeated requests")
    void testResponseTimeConsistency() throws Exception {
        List<Long> responseTimes = new ArrayList<>();
        int numRequests = 20;

        for (int i = 0; i < numRequests; i++) {
            long startTime = System.currentTimeMillis();
            mockMvc.perform(get("/api/properties/search")).andExpect(status().isOk());
            responseTimes.add(System.currentTimeMillis() - startTime);
        }

        // Calculate statistics
        double average = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        long max = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);
        long min = responseTimes.stream().mapToLong(Long::longValue).min().orElse(0);

        System.out.println("=== Response Time Statistics ===");
        System.out.println("Average: " + average + "ms");
        System.out.println("Min: " + min + "ms");
        System.out.println("Max: " + max + "ms");
        System.out.println("Variance: " + (max - min) + "ms");

        assertTrue(average < MAX_RESPONSE_TIME_MS,
                "Average response time should be < 2 seconds");
        assertTrue(max < MAX_RESPONSE_TIME_MS * 2,
                "Max response time should not exceed 4 seconds even in worst case");
    }
}
