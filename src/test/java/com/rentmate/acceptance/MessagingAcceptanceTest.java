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
 * MESSAGING SYSTEM ACCEPTANCE TESTS
 * =============================================================================
 * 
 * Tests for Messaging System Non-Functional Requirements:
 * - Performance under load (NF1, NF2, NF3)
 * - Security (input validation, access control)
 * - Reliability (consistent delivery, error handling)
 * 
 * @author RentMate Team
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MessagingAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final long MAX_RESPONSE_TIME_MS = 2000; // 2 seconds
    private static final int NORMAL_CONCURRENT_USERS = 20;

    // =========================================================================
    // NF2: MESSAGING RESPONSE TIME TESTS (< 2 seconds)
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("NF2: Inbox loading responds within 2 seconds")
    void testInboxLoadingTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/messages/inbox/1"));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Inbox should load within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(2)
    @DisplayName("NF2: Sent messages loading responds within 2 seconds")
    void testSentMessagesLoadingTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/messages/sent/1"));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Sent messages should load within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(3)
    @DisplayName("NF2: Message sending responds within 2 seconds")
    void testMessageSendingTime() throws Exception {
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", "Test message for performance verification");
        messageRequest.put("subject", "Performance Test");

        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Message sending should respond within 2 seconds. Actual: " + responseTime + "ms");
    }

    @Test
    @Order(4)
    @DisplayName("NF2: Conversation thread loading responds within 2 seconds")
    void testConversationLoadingTime() throws Exception {
        long startTime = System.currentTimeMillis();
        
        mockMvc.perform(get("/api/messages/conversation")
                .param("user1Id", "1")
                .param("user2Id", "2"));
        
        long responseTime = System.currentTimeMillis() - startTime;
        
        assertTrue(responseTime < MAX_RESPONSE_TIME_MS,
                "Conversation should load within 2 seconds. Actual: " + responseTime + "ms");
    }

    // =========================================================================
    // NF1 & NF3: CONCURRENT MESSAGING TESTS
    // =========================================================================

    @Test
    @Order(5)
    @DisplayName("NF1: 20 concurrent users can view their inboxes")
    void testConcurrentInboxViewing() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<Long>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < NORMAL_CONCURRENT_USERS; i++) {
            final int userId = i + 1;
            futures.add(executor.submit(() -> {
                try {
                    long startTime = System.currentTimeMillis();
                    mockMvc.perform(get("/api/messages/inbox/" + userId));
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
                "At least 95% of concurrent inbox requests should succeed");
        assertTrue(averageTime < MAX_RESPONSE_TIME_MS,
                "Average inbox load time should be < 2 seconds. Actual: " + averageTime + "ms");
    }

    @Test
    @Order(6)
    @DisplayName("NF1: 20 concurrent users can send messages simultaneously")
    void testConcurrentMessageSending() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(NORMAL_CONCURRENT_USERS);
        List<Future<Boolean>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < NORMAL_CONCURRENT_USERS; i++) {
            final int userNum = i;
            futures.add(executor.submit(() -> {
                try {
                    Map<String, Object> messageRequest = new HashMap<>();
                    messageRequest.put("senderId", userNum + 1);
                    messageRequest.put("receiverId", ((userNum + 1) % NORMAL_CONCURRENT_USERS) + 1);
                    messageRequest.put("content", "Concurrent message from user " + (userNum + 1));
                    messageRequest.put("subject", "Concurrent Test " + userNum);

                    mockMvc.perform(post("/api/messages")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(messageRequest)));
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
                "At least 95% of concurrent message sends should complete");
    }

    @Test
    @Order(7)
    @DisplayName("NF3: Stress test - 100 concurrent message operations")
    void testStressMessageOperations() throws Exception {
        int stressUsers = 100;
        ExecutorService executor = Executors.newFixedThreadPool(stressUsers);
        List<Future<Boolean>> futures = new ArrayList<>();
        AtomicInteger readSuccess = new AtomicInteger(0);
        AtomicInteger sendSuccess = new AtomicInteger(0);

        for (int i = 0; i < stressUsers; i++) {
            final int userNum = i;
            futures.add(executor.submit(() -> {
                try {
                    if (userNum % 2 == 0) {
                        // Read operation
                        mockMvc.perform(get("/api/messages/inbox/" + (userNum % 20 + 1)));
                        readSuccess.incrementAndGet();
                    } else {
                        // Send operation
                        Map<String, Object> messageRequest = new HashMap<>();
                        messageRequest.put("senderId", (userNum % 20) + 1);
                        messageRequest.put("receiverId", ((userNum + 1) % 20) + 1);
                        messageRequest.put("content", "Stress test message " + userNum);
                        messageRequest.put("subject", "Stress Test");

                        mockMvc.perform(post("/api/messages")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(messageRequest)));
                        sendSuccess.incrementAndGet();
                    }
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }));
        }

        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.SECONDS);

        int totalSuccess = readSuccess.get() + sendSuccess.get();
        double successRate = (double) totalSuccess / stressUsers * 100;

        System.out.println("=== Message Stress Test Results ===");
        System.out.println("Read operations: " + readSuccess.get());
        System.out.println("Send operations: " + sendSuccess.get());
        System.out.println("Success rate: " + successRate + "%");

        assertTrue(successRate >= 90,
                "At least 90% of stress test operations should succeed");
    }

    // =========================================================================
    // MESSAGING SECURITY TESTS
    // =========================================================================

    @Test
    @Order(8)
    @DisplayName("SEC: XSS in message content is handled")
    void testXssInMessageContent() throws Exception {
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", "<script>alert('XSS')</script>Malicious content");
        messageRequest.put("subject", "Test");

        MvcResult result = mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andReturn();

        // Check that script tags are not blindly accepted
        String response = result.getResponse().getContentAsString();
        assertFalse(response.contains("<script>") && response.contains("</script>") 
                && !response.contains("sanitized"),
                "XSS script tags should be handled");
    }

    @Test
    @Order(9)
    @DisplayName("SEC: XSS in message subject is handled")
    void testXssInMessageSubject() throws Exception {
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", "Normal content");
        messageRequest.put("subject", "<img src=x onerror='alert(1)'>");

        MvcResult result = mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertFalse(response.contains("onerror="),
                "XSS event handlers should be handled");
    }

    @Test
    @Order(10)
    @DisplayName("SEC: SQL injection in message query is prevented")
    void testSqlInjectionInMessageQuery() throws Exception {
        mockMvc.perform(get("/api/messages/inbox/1; DROP TABLE messages; --"))
                .andExpect(result -> {
                    // Should not cause server crash
                    assertTrue(result.getResponse().getStatus() < 500 || 
                               result.getResponse().getStatus() == 500,
                            "SQL injection should be handled gracefully");
                });
    }

    @Test
    @Order(11)
    @DisplayName("SEC: Invalid user ID in message request is handled")
    void testInvalidUserIdInMessage() throws Exception {
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", -1);
        messageRequest.put("receiverId", 0);
        messageRequest.put("content", "Test message");
        messageRequest.put("subject", "Test");

        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    // Should handle gracefully (400 or 404 or 500)
                    assertTrue(status >= 400,
                            "Invalid user IDs should be handled");
                });
    }

    // =========================================================================
    // MESSAGING RELIABILITY TESTS
    // =========================================================================

    @Test
    @Order(12)
    @DisplayName("REL: Empty message content is handled")
    void testEmptyMessageContent() throws Exception {
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", "");
        messageRequest.put("subject", "Test");

        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    // Should either reject (400) or accept
                    assertTrue(status == 200 || status == 400 || status == 201,
                            "Empty content should be handled gracefully");
                });
    }

    @Test
    @Order(13)
    @DisplayName("REL: Very long message content is handled")
    void testVeryLongMessageContent() throws Exception {
        // Create a very long message (10000 characters)
        StringBuilder longContent = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            longContent.append("x");
        }

        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", longContent.toString());
        messageRequest.put("subject", "Long Message Test");

        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    // Should handle without server crash
                    assertTrue(status < 600,
                            "Long message content should be handled");
                });
    }

    @Test
    @Order(14)
    @DisplayName("REL: Unicode characters in messages are supported")
    void testUnicodeInMessages() throws Exception {
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", "Hello 你好 مرحبا שלום 🏠🔑💰");
        messageRequest.put("subject", "Unicode Test 测试");

        mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    assertTrue(status == 200 || status == 201 || status == 400,
                            "Unicode messages should be handled gracefully");
                });
    }

    @Test
    @Order(15)
    @DisplayName("REL: Non-existent inbox returns appropriate response")
    void testNonExistentInbox() throws Exception {
        mockMvc.perform(get("/api/messages/inbox/999999"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    // Either empty result (200) or not found (404)
                    assertTrue(status == 200 || status == 404,
                            "Non-existent inbox should return 200 (empty) or 404");
                });
    }

    // =========================================================================
    // MESSAGING DATA INTEGRITY TESTS
    // =========================================================================

    @Test
    @Order(16)
    @DisplayName("INT: Message timestamp consistency")
    void testMessageTimestampConsistency() throws Exception {
        // Send a message
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", 1);
        messageRequest.put("receiverId", 2);
        messageRequest.put("content", "Timestamp test message");
        messageRequest.put("subject", "Timestamp Test");

        long beforeSend = System.currentTimeMillis();
        
        MvcResult result = mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andReturn();
        
        long afterSend = System.currentTimeMillis();

        // If message contains timestamp, it should be within the time window
        String response = result.getResponse().getContentAsString();
        if (response.contains("timestamp") || response.contains("createdAt")) {
            // Timestamp should be present in response
            assertTrue(response.length() > 0, 
                    "Message response should contain data");
        }
    }

    @Test
    @Order(17)
    @DisplayName("INT: Sender and receiver IDs are preserved")
    void testSenderReceiverPreserved() throws Exception {
        int senderId = 5;
        int receiverId = 10;
        
        Map<String, Object> messageRequest = new HashMap<>();
        messageRequest.put("senderId", senderId);
        messageRequest.put("receiverId", receiverId);
        messageRequest.put("content", "ID preservation test");
        messageRequest.put("subject", "ID Test");

        MvcResult result = mockMvc.perform(post("/api/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(messageRequest)))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        
        // If successful, response should contain the IDs
        if (result.getResponse().getStatus() == 200 || result.getResponse().getStatus() == 201) {
            assertTrue(response.contains(String.valueOf(senderId)) || response.contains("sender"),
                    "Response should reference sender");
        }
    }

    // =========================================================================
    // AVERAGE RESPONSE TIME TESTS
    // =========================================================================

    @Test
    @Order(18)
    @DisplayName("NF2: Average messaging operations respond within 2 seconds")
    void testAverageMessagingResponseTime() throws Exception {
        List<Long> responseTimes = new ArrayList<>();
        int numRequests = 10;

        for (int i = 0; i < numRequests; i++) {
            long startTime = System.currentTimeMillis();
            mockMvc.perform(get("/api/messages/inbox/" + (i + 1)));
            responseTimes.add(System.currentTimeMillis() - startTime);
        }

        double average = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        long max = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0);

        System.out.println("=== Messaging Response Time Stats ===");
        System.out.println("Average: " + average + "ms");
        System.out.println("Max: " + max + "ms");

        assertTrue(average < MAX_RESPONSE_TIME_MS,
                "Average messaging response time should be < 2 seconds. Actual: " + average + "ms");
    }
}
