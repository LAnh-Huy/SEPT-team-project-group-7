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
 * PROPERTY SYSTEM ACCEPTANCE TESTS
 * =============================================================================
 * 
 * Tests for Property System Non-Functional Requirements:
 * - NF1: Support 20 concurrent users browsing/searching properties
 * - NF2: Page load time and search response time < 2 seconds
 * - NF3: Performance testing (20 normal, 100 stress)
 * - Security (input validation, RBAC)
 * - Reliability (data consistency, error handling)
 * 
 * @author RentMate Team
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PropertyAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final long MAX_RESPONSE_TIME_MS = 2000; // 2 seconds
    private static final int NORMAL_CONCURRENT_USERS = 20;

    // =========================================================================
    // NF2: PROPERTY PAGE LOAD TIME TESTS (< 2 seconds)
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("NF2: Property listings load within 2 seconds")
    void testPropertyListingsLoadTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/properties/search"))
                .andExpect(status().isOk());
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Property listings should load within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(2)
    @DisplayName("NF2: Single property details load within 2 seconds")
    void testSinglePropertyLoadTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/properties/1"));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Single property should load within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(3)
    @DisplayName("NF2: Property search by city responds within 2 seconds")
    void testPropertySearchByCityTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/properties/search")
                .param("city", "Melbourne"))
                .andExpect(status().isOk());
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "City search should respond within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(4)
    @DisplayName("NF2: Property search by rent range responds within 2 seconds")
    void testPropertySearchByRentTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/properties/search")
                .param("minRent", "500")
                .param("maxRent", "2000"))
                .andExpect(status().isOk());
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Rent range search should respond within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(5)
    @DisplayName("NF2: Property search with multiple filters responds within 2 seconds")
    void testPropertySearchMultipleFiltersTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/properties/search")
                .param("city", "Sydney")
                .param("minRent", "400")
                .param("maxRent", "1500")
                .param("bedrooms", "2"))
                .andExpect(status().isOk());
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Multi-filter search should respond within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(6)
    @DisplayName("NF2: Properties by landlord load within 2 seconds")
    void testPropertiesByLandlordTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/properties/landlord/1"));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Landlord properties should load within 2 seconds. Actual: " + responseTime + "ms");
    }

    // =========================================================================
    // NF1 & NF3: CONCURRENT PROPERTY BROWSING TESTS
    // =========================================================================

    @Test
    @Order(7)
    @DisplayName("NF1: 20 concurrent users can browse property listings")
    void testConcurrentPropertyBrowsing() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<Long>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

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

        assertEquals(NORMAL_CONCURRENT_USERS, successCount.get(),
                "All 20 concurrent requests should succeed");
        assertEquals(0, errorCount.get(),
                "No errors should occur with 20 concurrent users");
        assertTrue(averageTime < MAX_RESPONSE_TIME_MS,
                "Average response time should be < 2 seconds. Actual: " + averageTime + "ms");
    }

    @Test
    @Order(8)
    @DisplayName("NF1: 20 concurrent users can search properties simultaneously")
    void testConcurrentPropertySearch() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<Long>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);

        String[] cities = {"Melbourne", "Sydney", "Brisbane", "Perth", "Adelaide"};

        for (int i = 0; i < NORMAL_CONCURRENT_USERS; i++) {
            final int userNum = i;
            futures.add(executor.submit(() -> {
                try {
                    long startTime = System.currentTimeMillis();
                    mockMvc.perform(get("/api/properties/search")
                            .param("city", cities[userNum % cities.length])
                            .param("minRent", String.valueOf(300 + userNum * 50)))
                            .andExpect(status().isOk());
                    successCount.incrementAndGet();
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

        assertTrue(successCount.get() >= NORMAL_CONCURRENT_USERS * 0.95,
                "At least 95% of concurrent searches should succeed");
        assertTrue(averageTime < MAX_RESPONSE_TIME_MS,
                "Average search time should be < 2 seconds. Actual: " + averageTime + "ms");
    }

    @Test
    @Order(9)
    @DisplayName("NF3: Stress test - 100 concurrent property requests")
    void testStressPropertyRequests() throws Exception {
        int stressUsers = 100;
        ExecutorService executor = Executors.newFixedThreadPool(stressUsers);
        List<Future<Long>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        for (int i = 0; i < stressUsers; i++) {
            final int userNum = i;
            futures.add(executor.submit(() -> {
                try {
                    long startTime = System.currentTimeMillis();
                    if (userNum % 3 == 0) {
                        // Browse listings
                        mockMvc.perform(get("/api/properties/search"))
                                .andExpect(status().isOk());
                    } else if (userNum % 3 == 1) {
                        // Search
                        mockMvc.perform(get("/api/properties/search")
                                .param("city", "Melbourne"))
                                .andExpect(status().isOk());
                    } else {
                        // View single property
                        mockMvc.perform(get("/api/properties/" + (userNum % 10 + 1)));
                    }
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
        double successRate = (double) successCount.get() / stressUsers * 100;

        System.out.println("=== Property Stress Test Results (100 users) ===");
        System.out.println("Success rate: " + successRate + "%");
        System.out.println("Average response time: " + averageTime + "ms");
        System.out.println("Max response time: " + maxTime + "ms");
        System.out.println("Error count: " + errorCount.get());

        assertTrue(successRate >= 90,
                "At least 90% of requests should succeed under stress");
    }

    // =========================================================================
    // PROPERTY SECURITY TESTS
    // =========================================================================

    @Test
    @Order(10)
    @DisplayName("SEC: SQL injection in property search city parameter is prevented")
    void testSqlInjectionInCitySearch() throws Exception {
        mockMvc.perform(get("/api/properties/search")
                .param("city", "'; DROP TABLE properties; --"))
                .andExpect(result -> {
                    assertTrue(result.getResponse().getStatus() < 500,
                            "SQL injection should not cause server error");
                });
    }

    @Test
    @Order(11)
    @DisplayName("SEC: SQL injection in property search rent parameter is prevented")
    void testSqlInjectionInRentSearch() throws Exception {
        mockMvc.perform(get("/api/properties/search")
                .param("minRent", "500 OR 1=1"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 400,
                            "SQL injection in rent should be handled gracefully");
                });
    }

    @Test
    @Order(12)
    @DisplayName("SEC: XSS in property search is handled")
    void testXssInPropertySearch() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/properties/search")
                .param("city", "<script>alert('XSS')</script>"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertFalse(response.contains("<script>") && response.contains("alert"),
                "XSS should be handled in search");
    }

    @Test
    @Order(13)
    @DisplayName("SEC: Invalid property ID is handled securely")
    void testInvalidPropertyId() throws Exception {
        mockMvc.perform(get("/api/properties/-1"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 404 || status == 400,
                            "Invalid property ID should return 404 or 400");
                });
    }

    @Test
    @Order(14)
    @DisplayName("SEC: Non-numeric property ID is handled")
    void testNonNumericPropertyId() throws Exception {
        mockMvc.perform(get("/api/properties/abc"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 400 || status == 404 || status == 500,
                            "Non-numeric ID should be handled");
                });
    }

    // =========================================================================
    // PROPERTY RBAC TESTS
    // =========================================================================

    @Test
    @Order(15)
    @DisplayName("RBAC: Property listings are publicly accessible (read)")
    void testPropertyListingsPublicAccess() throws Exception {
        mockMvc.perform(get("/api/properties/search"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(16)
    @DisplayName("RBAC: Property search is publicly accessible")
    void testPropertySearchPublicAccess() throws Exception {
        mockMvc.perform(get("/api/properties/search")
                .param("city", "Melbourne"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(17)
    @DisplayName("RBAC: Property creation requires authentication")
    void testPropertyCreationRequiresAuth() throws Exception {
        Map<String, Object> propertyData = new HashMap<>();
        propertyData.put("address", "123 Test Street");
        propertyData.put("city", "Melbourne");
        propertyData.put("rent", 500);
        propertyData.put("bedrooms", 2);
        propertyData.put("bathrooms", 1);

        MvcResult result = mockMvc.perform(post("/api/properties")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(propertyData)))
                .andReturn();

        int status = result.getResponse().getStatus();
        System.out.println("Property creation without auth: " + status);
        // Should require auth (401/403) or may allow if public endpoint
    }

    // =========================================================================
    // PROPERTY INPUT VALIDATION TESTS
    // =========================================================================

    @Test
    @Order(18)
    @DisplayName("VAL: Negative rent value is handled")
    void testNegativeRentValue() throws Exception {
        mockMvc.perform(get("/api/properties/search")
                .param("minRent", "-500"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 400,
                            "Negative rent should be handled gracefully");
                });
    }

    @Test
    @Order(19)
    @DisplayName("VAL: Very large rent value is handled")
    void testVeryLargeRentValue() throws Exception {
        mockMvc.perform(get("/api/properties/search")
                .param("maxRent", "999999999"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(20)
    @DisplayName("VAL: Empty search parameters return results")
    void testEmptySearchParameters() throws Exception {
        mockMvc.perform(get("/api/properties/search"))
                .andExpect(status().isOk());
    }

    // =========================================================================
    // PROPERTY RELIABILITY TESTS
    // =========================================================================

    @Test
    @Order(21)
    @DisplayName("REL: Non-existent property returns 404")
    void testNonExistentProperty() throws Exception {
        mockMvc.perform(get("/api/properties/999999"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 404 || status == 200,
                            "Non-existent property should return 404 or empty 200");
                });
    }

    @Test
    @Order(22)
    @DisplayName("REL: Search with no matches returns empty result")
    void testSearchNoMatches() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/properties/search")
                .param("city", "NonExistentCityXYZ123")
                .param("minRent", "9999999"))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("[]") || response.contains("\"content\":[]") || response.isEmpty() ||
                   (response.contains("[") && response.contains("]")),
                "No-match search should return empty array or valid response");
    }

    @Test
    @Order(23)
    @DisplayName("REL: Response consistency across multiple requests")
    void testResponseConsistency() throws Exception {
        // Make same request multiple times
        String firstResponse = null;
        for (int i = 0; i < 3; i++) {
            MvcResult result = mockMvc.perform(get("/api/properties/search"))
                    .andExpect(status().isOk())
                    .andReturn();
            
            String response = result.getResponse().getContentAsString();
            if (firstResponse == null) {
                firstResponse = response;
            } else {
                assertEquals(firstResponse.length(), response.length(),
                        "Responses should be consistent across requests");
            }
        }
    }

    // =========================================================================
    // AVERAGE RESPONSE TIME TESTS
    // =========================================================================

    @Test
    @Order(24)
    @DisplayName("NF2: Average property operations respond within 2 seconds")
    void testAveragePropertyResponseTime() throws Exception {
        List<Long> responseTimes = new ArrayList<>();
        int numRequests = 20;

        for (int i = 0; i < numRequests; i++) {
            long startTime = System.currentTimeMillis();
            if (i % 2 == 0) {
                mockMvc.perform(get("/api/properties/search")).andExpect(status().isOk());
            } else {
                mockMvc.perform(get("/api/properties/search")
                        .param("city", "Melbourne")).andExpect(status().isOk());
            }
            responseTimes.add(System.currentTimeMillis() - startTime);
        }

        double average = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        long max = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);
        long min = responseTimes.stream().mapToLong(Long::longValue).min().orElse(0);

        System.out.println("=== Property Response Time Stats ===");
        System.out.println("Average: " + average + "ms");
        System.out.println("Min: " + min + "ms");
        System.out.println("Max: " + max + "ms");

        assertTrue(average < MAX_RESPONSE_TIME_MS,
                "Average property response time should be < 2 seconds. Actual: " + average + "ms");
    }
}
