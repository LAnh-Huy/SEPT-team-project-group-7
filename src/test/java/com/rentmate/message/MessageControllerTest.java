package com.rentmate.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for MessageController REST API
 * Tests all messaging endpoints and error handling
 */
@SpringBootTest
@AutoConfigureMockMvc
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MessageService messageService;

    private MessageDTO sampleMessage;
    private SendMessageRequest validRequest;
    private List<MessageDTO> messageList;
    private List<ConversationDTO> conversationList;

    @BeforeEach
    void setUp() {
        // Create sample message DTO
        sampleMessage = new MessageDTO();
        sampleMessage.setMessageId(1L);
        sampleMessage.setSenderId(1L);
        sampleMessage.setSenderName("Mike Davis");
        sampleMessage.setSenderEmail("tenant@test.com");
        sampleMessage.setSenderType("TENANT");
        sampleMessage.setReceiverId(2L);
        sampleMessage.setReceiverName("John Smith");
        sampleMessage.setReceiverEmail("landlord@test.com");
        sampleMessage.setReceiverType("LANDLORD");
        sampleMessage.setSubject("Test Subject");
        sampleMessage.setMessageBody("Test message body");
        sampleMessage.setIsRead(false);
        sampleMessage.setSentAt(LocalDateTime.now());

        // Create valid request
        validRequest = new SendMessageRequest();
        validRequest.setReceiverEmail("landlord@test.com");
        validRequest.setSubject("Test Subject");
        validRequest.setMessageBody("Test message body");

        // Create message list
        messageList = new ArrayList<>();
        messageList.add(sampleMessage);

        // Create conversation list
        ConversationDTO conversation = new ConversationDTO();
        conversation.setPartnerId(2L);
        conversation.setPartnerName("John Smith");
        conversation.setPartnerEmail("landlord@test.com");
        conversation.setPartnerType("LANDLORD");
        conversation.setLastMessageSubject("Test Subject");
        conversation.setLastMessagePreview("Test message body");
        conversation.setLastMessageAt(LocalDateTime.now());
        conversation.setUnreadCount(1);
        conversation.setHasUnread(true);
        conversationList = new ArrayList<>();
        conversationList.add(conversation);
    }

    // =========================================================================
    // SEND MESSAGE TESTS
    // =========================================================================

    @Test
    @WithMockUser
    @DisplayName("When tenant sends a valid text message, it should be created successfully")
    void testSendValidMessage() throws Exception {
        when(messageService.sendMessage(anyString(), any(SendMessageRequest.class)))
                .thenReturn(sampleMessage);

        mockMvc.perform(post("/api/messages")
                        .param("senderEmail", "tenant@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.messageId").value(1))
                .andExpect(jsonPath("$.senderEmail").value("tenant@test.com"))
                .andExpect(jsonPath("$.receiverEmail").value("landlord@test.com"))
                .andExpect(jsonPath("$.subject").value("Test Subject"))
                .andExpect(jsonPath("$.messageBody").value("Test message body"));
    }

    @Test
    @WithMockUser
    @DisplayName("When tenant sends message with empty body, system should handle it")
    void testSendEmptyMessage() throws Exception {
        SendMessageRequest emptyRequest = new SendMessageRequest();
        emptyRequest.setReceiverEmail("landlord@test.com");
        emptyRequest.setSubject("Subject");
        emptyRequest.setMessageBody(""); // Empty message

        when(messageService.sendMessage(anyString(), any(SendMessageRequest.class)))
                .thenThrow(new IllegalArgumentException("Message body cannot be empty"));

        mockMvc.perform(post("/api/messages")
                        .param("senderEmail", "tenant@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser
    @DisplayName("When server fails during message sending, system should show error")
    void testSendMessageServerError() throws Exception {
        when(messageService.sendMessage(anyString(), any(SendMessageRequest.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(post("/api/messages")
                        .param("senderEmail", "tenant@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    @WithMockUser
    @DisplayName("When receiver not found, system should return 404")
    void testSendMessageReceiverNotFound() throws Exception {
        when(messageService.sendMessage(anyString(), any(SendMessageRequest.class)))
                .thenThrow(new EntityNotFoundException("User not found"));

        mockMvc.perform(post("/api/messages")
                        .param("senderEmail", "tenant@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found"));
    }

    // =========================================================================
    // GET MESSAGES TESTS (History, Ordering, Empty State)
    // =========================================================================

    @Test
    @WithMockUser
    @DisplayName("When opening chat page, full message history should load correctly")
    void testGetAllMessages() throws Exception {
        when(messageService.getAllMessagesForUser(anyString())).thenReturn(messageList);

        mockMvc.perform(get("/api/messages/all")
                        .param("email", "tenant@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].messageId").value(1))
                .andExpect(jsonPath("$[0].sentAt").exists());
    }

    @Test
    @WithMockUser
    @DisplayName("When tenant refreshes page after sending, message should appear in history")
    void testMessagePersistsAfterRefresh() throws Exception {
        // First call - after sending
        when(messageService.getSentMessages(anyString())).thenReturn(messageList);
        
        mockMvc.perform(get("/api/messages/sent")
                        .param("email", "tenant@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageId").value(1));

        // Second call - simulating refresh
        mockMvc.perform(get("/api/messages/sent")
                        .param("email", "tenant@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageId").value(1));
    }

    @Test
    @WithMockUser
    @DisplayName("When viewing history, messages should appear from oldest to newest (sorted by sentAt)")
    void testMessageOrderingByTimestamp() throws Exception {
        // Create messages with different timestamps
        MessageDTO olderMessage = new MessageDTO();
        olderMessage.setMessageId(1L);
        olderMessage.setSentAt(LocalDateTime.now().minusHours(2));
        olderMessage.setSubject("Older");
        olderMessage.setMessageBody("Older message");

        MessageDTO newerMessage = new MessageDTO();
        newerMessage.setMessageId(2L);
        newerMessage.setSentAt(LocalDateTime.now());
        newerMessage.setSubject("Newer");
        newerMessage.setMessageBody("Newer message");

        List<MessageDTO> orderedMessages = List.of(olderMessage, newerMessage);
        when(messageService.getConversation(anyString(), anyString())).thenReturn(orderedMessages);

        mockMvc.perform(get("/api/messages/conversation")
                        .param("email", "tenant@test.com")
                        .param("partnerEmail", "landlord@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageId").value(1)) // Older first
                .andExpect(jsonPath("$[1].messageId").value(2)); // Newer second
    }

    @Test
    @WithMockUser
    @DisplayName("When messages are displayed, each should show correct timestamp")
    void testMessageTimestampDisplay() throws Exception {
        when(messageService.getInboxMessages(anyString())).thenReturn(messageList);

        mockMvc.perform(get("/api/messages/inbox")
                        .param("email", "landlord@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sentAt").exists());
    }

    @Test
    @WithMockUser
    @DisplayName("When no messages exist, system should return empty array instead of error")
    void testEmptyMessageList() throws Exception {
        when(messageService.getInboxMessages(anyString())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/messages/inbox")
                        .param("email", "tenant@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @WithMockUser
    @DisplayName("When dashboard loads, all conversations should appear in list")
    void testGetConversations() throws Exception {
        when(messageService.getConversations(anyString())).thenReturn(conversationList);

        mockMvc.perform(get("/api/messages/conversations")
                        .param("email", "tenant@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].partnerId").value(2))
                .andExpect(jsonPath("$[0].partnerName").value("John Smith"))
                .andExpect(jsonPath("$[0].lastMessageSubject").exists())
                .andExpect(jsonPath("$[0].unreadCount").value(1));
    }

    // =========================================================================
    // SINGLE MESSAGE OPERATIONS
    // =========================================================================

    @Test
    @WithMockUser
    @DisplayName("When getting message by valid ID, should return message details")
    void testGetMessageById() throws Exception {
        when(messageService.getMessageById(1L)).thenReturn(sampleMessage);

        mockMvc.perform(get("/api/messages/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messageId").value(1))
                .andExpect(jsonPath("$.subject").value("Test Subject"));
    }

    @Test
    @WithMockUser
    @DisplayName("When landlord opens thread with invalid ID, system should show error")
    void testGetMessageInvalidId() throws Exception {
        when(messageService.getMessageById(999L))
                .thenThrow(new EntityNotFoundException("Message not found with ID: 999"));

        mockMvc.perform(get("/api/messages/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Message not found with ID: 999"));
    }

    // =========================================================================
    // MARK AS READ TESTS
    // =========================================================================

    @Test
    @WithMockUser
    @DisplayName("When landlord marks message as read, it should update correctly")
    void testMarkAsRead() throws Exception {
        MessageDTO readMessage = new MessageDTO();
        readMessage.setMessageId(1L);
        readMessage.setIsRead(true);
        readMessage.setReadAt(LocalDateTime.now());

        when(messageService.markAsRead(eq(1L), anyString())).thenReturn(readMessage);

        mockMvc.perform(put("/api/messages/1/read")
                        .param("email", "landlord@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isRead").value(true))
                .andExpect(jsonPath("$.readAt").exists());
    }

    @Test
    @WithMockUser
    @DisplayName("When non-receiver tries to mark as read, should be forbidden")
    void testMarkAsReadForbidden() throws Exception {
        when(messageService.markAsRead(eq(1L), anyString()))
                .thenThrow(new IllegalArgumentException("Only the receiver can mark a message as read"));

        mockMvc.perform(put("/api/messages/1/read")
                        .param("email", "other@test.com"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Only the receiver can mark a message as read"));
    }

    @Test
    @WithMockUser
    @DisplayName("When marking entire conversation as read, should return count")
    void testMarkConversationAsRead() throws Exception {
        when(messageService.markConversationAsRead(anyString(), anyString())).thenReturn(3);

        mockMvc.perform(put("/api/messages/conversation/read")
                        .param("email", "landlord@test.com")
                        .param("partnerEmail", "tenant@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markedAsRead").value(3))
                .andExpect(jsonPath("$.message").value("3 messages marked as read"));
    }

    // =========================================================================
    // UNREAD MESSAGES TESTS
    // =========================================================================

    @Test
    @WithMockUser
    @DisplayName("When getting unread messages, should return only unread")
    void testGetUnreadMessages() throws Exception {
        when(messageService.getUnreadMessages(anyString())).thenReturn(messageList);

        mockMvc.perform(get("/api/messages/unread")
                        .param("email", "landlord@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isRead").value(false));
    }

    @Test
    @WithMockUser
    @DisplayName("When getting unread count, should return correct number")
    void testGetUnreadCount() throws Exception {
        when(messageService.getUnreadCount(anyString())).thenReturn(5L);

        mockMvc.perform(get("/api/messages/unread/count")
                        .param("email", "landlord@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(5));
    }

    // =========================================================================
    // DELETE MESSAGE TESTS
    // =========================================================================

    @Test
    @WithMockUser
    @DisplayName("When deleting own message, should succeed")
    void testDeleteMessage() throws Exception {
        Mockito.doNothing().when(messageService).deleteMessage(eq(1L), anyString());

        mockMvc.perform(delete("/api/messages/1")
                        .param("email", "tenant@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Message deleted successfully"));
    }

    @Test
    @WithMockUser
    @DisplayName("When deleting message not owned, should be forbidden")
    void testDeleteMessageForbidden() throws Exception {
        Mockito.doThrow(new IllegalArgumentException("You are not authorized to delete this message"))
                .when(messageService).deleteMessage(eq(1L), anyString());

        mockMvc.perform(delete("/api/messages/1")
                        .param("email", "other@test.com"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("You are not authorized to delete this message"));
    }
}
