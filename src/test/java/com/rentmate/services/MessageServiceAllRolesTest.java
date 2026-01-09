package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rentmate.dto.message.ConversationDTO;
import com.rentmate.dto.message.MessageDTO;
import com.rentmate.dto.message.SendMessageRequest;
import com.rentmate.models.Message;
import com.rentmate.models.Property;
import com.rentmate.models.User;
import com.rentmate.repositories.MessageRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.impl.MessageServiceImpl;

/**
 * =============================================================================
 * MESSAGE SERVICE UNIT TESTS - ALL ROLES
 * =============================================================================
 * 
 * Comprehensive tests for MessageService covering all roles:
 * - Tenant: Send messages to landlord, view conversations
 * - Landlord: Receive messages, reply to tenants, mark as resolved
 * - Property Manager: Send/receive messages, communicate with both parties
 * 
 * PBIs Covered:
 * - PBI C1: Tenant sends message to landlord
 * - PBI C2: Landlord receives and replies to messages
 * - PBI C3: Message notifications
 * - PBI C4: Conversation threading
 * =============================================================================
 */
@ExtendWith(MockitoExtension.class)
class MessageServiceAllRolesTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private MessageServiceImpl messageService;

    private User testTenant;
    private User testLandlord;
    private User testPropertyManager;
    private Property testProperty;
    private Message testMessage;

    @BeforeEach
    void setUp() {
        // Set up test tenant
        testTenant = new User();
        testTenant.setUserId(1L);
        testTenant.setEmail("tenant@test.com");
        testTenant.setFirstName("Mike");
        testTenant.setLastName("Tenant");
        testTenant.setUserType(User.UserType.TENANT);

        // Set up test landlord
        testLandlord = new User();
        testLandlord.setUserId(2L);
        testLandlord.setEmail("landlord@test.com");
        testLandlord.setFirstName("John");
        testLandlord.setLastName("Landlord");
        testLandlord.setUserType(User.UserType.LANDLORD);

        // Set up test property manager
        testPropertyManager = new User();
        testPropertyManager.setUserId(3L);
        testPropertyManager.setEmail("manager@test.com");
        testPropertyManager.setFirstName("Lisa");
        testPropertyManager.setLastName("Manager");
        testPropertyManager.setUserType(User.UserType.PROPERTY_MANAGER);

        // Set up test property
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setPropertyName("Test Property");
        testProperty.setLandlordId(2L);

        // Set up test message
        testMessage = new Message();
        testMessage.setMessageId(1L);
        testMessage.setSender(testTenant);
        testMessage.setReceiver(testLandlord);
        testMessage.setProperty(testProperty);
        testMessage.setSubject("Question about property");
        testMessage.setMessageBody("Is the property still available?");
        testMessage.setIsRead(false);
        testMessage.setSentAt(LocalDateTime.now());
    }

    // =========================================================================
    // TENANT - SEND MESSAGE TESTS (PBI C1)
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Send Message Tests (PBI C1)")
    class TenantSendMessageTests {

        @Test
        @DisplayName("Tenant should send message to landlord successfully")
        void testTenantSendMessage_Success() {
            // Arrange
            SendMessageRequest request = new SendMessageRequest();
            request.setReceiverEmail("landlord@test.com");
            request.setSubject("Question");
            request.setMessageBody("Is this available?");

            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> {
                Message m = invocation.getArgument(0);
                m.setMessageId(1L);
                m.setSentAt(LocalDateTime.now());
                return m;
            });

            // Act
            MessageDTO result = messageService.sendMessage("tenant@test.com", request);

            // Assert
            assertNotNull(result);
            assertEquals("tenant@test.com", result.getSenderEmail());
            assertEquals("landlord@test.com", result.getReceiverEmail());
            verify(messageRepository).save(any(Message.class));
        }

        @Test
        @DisplayName("Tenant should send message with property context")
        void testTenantSendMessage_WithProperty() {
            // Arrange
            SendMessageRequest request = new SendMessageRequest();
            request.setReceiverEmail("landlord@test.com");
            request.setPropertyId(1L);
            request.setSubject("About the property");
            request.setMessageBody("Question about rent");

            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(messageRepository.save(any(Message.class))).thenReturn(testMessage);

            // Act
            MessageDTO result = messageService.sendMessage("tenant@test.com", request);

            // Assert
            assertNotNull(result);
            assertEquals(1L, result.getPropertyId());
        }

        @Test
        @DisplayName("Tenant should fail when sender not found")
        void testTenantSendMessage_SenderNotFound() {
            // Arrange
            SendMessageRequest request = new SendMessageRequest();
            request.setReceiverEmail("landlord@test.com");
            request.setSubject("Test");
            request.setMessageBody("Test");

            when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(Exception.class, 
                () -> messageService.sendMessage("unknown@test.com", request));
        }

        @Test
        @DisplayName("Tenant should fail when receiver not found")
        void testTenantSendMessage_ReceiverNotFound() {
            // Arrange
            SendMessageRequest request = new SendMessageRequest();
            request.setReceiverEmail("unknown@test.com");
            request.setSubject("Test");
            request.setMessageBody("Test");

            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(Exception.class, 
                () -> messageService.sendMessage("tenant@test.com", request));
        }
    }

    // =========================================================================
    // TENANT - VIEW MESSAGES TESTS
    // =========================================================================
    @Nested
    @DisplayName("Tenant - View Messages Tests")
    class TenantViewMessagesTests {

        @Test
        @DisplayName("Tenant should get all their messages")
        void testTenantGetAllMessages() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.findAllByUserId(1L))
                .thenReturn(Arrays.asList(testMessage));

            // Act
            List<MessageDTO> result = messageService.getAllMessagesForUser("tenant@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Tenant should get inbox messages")
        void testTenantGetInboxMessages() {
            // Arrange
            Message receivedMessage = new Message();
            receivedMessage.setMessageId(2L);
            receivedMessage.setSender(testLandlord);
            receivedMessage.setReceiver(testTenant);
            receivedMessage.setSubject("Reply");
            receivedMessage.setMessageBody("Yes, available!");
            receivedMessage.setIsRead(false);

            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.findByReceiverUserIdOrderBySentAtDesc(1L))
                .thenReturn(Arrays.asList(receivedMessage));

            // Act
            List<MessageDTO> result = messageService.getInboxMessages("tenant@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Tenant should get sent messages")
        void testTenantGetSentMessages() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.findBySenderUserIdOrderBySentAtDesc(1L))
                .thenReturn(Arrays.asList(testMessage));

            // Act
            List<MessageDTO> result = messageService.getSentMessages("tenant@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Tenant should get conversation with landlord")
        void testTenantGetConversation() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(messageRepository.findConversation(1L, 2L))
                .thenReturn(Arrays.asList(testMessage));

            // Act
            List<MessageDTO> result = messageService.getConversation("tenant@test.com", "landlord@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Tenant should get unread messages")
        void testTenantGetUnreadMessages() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.findByReceiverUserIdAndIsReadFalseOrderBySentAtDesc(1L))
                .thenReturn(Arrays.asList(testMessage));

            // Act
            List<MessageDTO> result = messageService.getUnreadMessages("tenant@test.com");

            // Assert
            assertNotNull(result);
            assertFalse(result.isEmpty());
        }

        @Test
        @DisplayName("Tenant should count unread messages")
        void testTenantCountUnread() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.countByReceiverUserIdAndIsReadFalse(1L)).thenReturn(5L);

            // Act
            long count = messageService.getUnreadCount("tenant@test.com");

            // Assert
            assertEquals(5L, count);
        }
    }

    // =========================================================================
    // TENANT - MESSAGE ACTIONS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Message Actions Tests")
    class TenantMessageActionsTests {

        @Test
        @DisplayName("Tenant should mark message as read")
        void testTenantMarkAsRead() {
            // Arrange
            Message receivedMessage = new Message();
            receivedMessage.setMessageId(1L);
            receivedMessage.setSender(testLandlord);
            receivedMessage.setReceiver(testTenant);
            receivedMessage.setIsRead(false);

            when(messageRepository.findById(1L)).thenReturn(Optional.of(receivedMessage));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.save(any(Message.class))).thenAnswer(inv -> {
                Message m = inv.getArgument(0);
                m.setIsRead(true);
                return m;
            });

            // Act
            MessageDTO result = messageService.markAsRead(1L, "tenant@test.com");

            // Assert
            assertNotNull(result);
            assertTrue(result.getIsRead());
        }

        @Test
        @DisplayName("Tenant should delete their message")
        void testTenantDeleteMessage() {
            // Arrange
            when(messageRepository.findById(1L)).thenReturn(Optional.of(testMessage));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            doNothing().when(messageRepository).delete(any(Message.class));

            // Act & Assert
            assertDoesNotThrow(() -> messageService.deleteMessage(1L, "tenant@test.com"));
        }
    }

    // =========================================================================
    // LANDLORD - RECEIVE & REPLY MESSAGES TESTS (PBI C2)
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Receive & Reply Messages Tests (PBI C2)")
    class LandlordMessageTests {

        @Test
        @DisplayName("Landlord should receive messages from tenant")
        void testLandlordReceiveMessages() {
            // Arrange
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(messageRepository.findByReceiverUserIdOrderBySentAtDesc(2L))
                .thenReturn(Arrays.asList(testMessage));

            // Act
            List<MessageDTO> result = messageService.getInboxMessages("landlord@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Landlord should reply to tenant message")
        void testLandlordReplyToTenant() {
            // Arrange
            SendMessageRequest request = new SendMessageRequest();
            request.setReceiverEmail("tenant@test.com");
            request.setSubject("Re: Question");
            request.setMessageBody("Yes, the property is available!");

            Message replyMessage = new Message();
            replyMessage.setMessageId(2L);
            replyMessage.setSender(testLandlord);
            replyMessage.setReceiver(testTenant);
            replyMessage.setSubject("Re: Question");
            replyMessage.setMessageBody("Yes, the property is available!");
            replyMessage.setSentAt(LocalDateTime.now());

            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.save(any(Message.class))).thenReturn(replyMessage);

            // Act
            MessageDTO result = messageService.sendMessage("landlord@test.com", request);

            // Assert
            assertNotNull(result);
            assertEquals("landlord@test.com", result.getSenderEmail());
            assertEquals("tenant@test.com", result.getReceiverEmail());
        }

        @Test
        @DisplayName("Landlord should mark thread as resolved")
        void testLandlordMarkThreadResolved() {
            // Arrange
            when(messageRepository.findById(1L)).thenReturn(Optional.of(testMessage));
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(messageRepository.save(any(Message.class))).thenReturn(testMessage);

            // Act
            MessageDTO result = messageService.markThreadAsResolved(1L, "landlord@test.com");

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Landlord should get all conversations")
        void testLandlordGetConversations() {
            // Arrange
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(messageRepository.findConversationPartners(2L))
                .thenReturn(Arrays.asList(testTenant));

            // Act
            List<ConversationDTO> result = messageService.getConversations("landlord@test.com");

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Landlord should count unread messages")
        void testLandlordCountUnread() {
            // Arrange
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(messageRepository.countByReceiverUserIdAndIsReadFalse(2L)).thenReturn(3L);

            // Act
            long count = messageService.getUnreadCount("landlord@test.com");

            // Assert
            assertEquals(3L, count);
        }
    }

    // =========================================================================
    // PROPERTY MANAGER - MESSAGE TESTS
    // =========================================================================
    @Nested
    @DisplayName("Property Manager - Message Tests")
    class PropertyManagerMessageTests {

        @Test
        @DisplayName("Property Manager should send message to tenant")
        void testPMSendMessageToTenant() {
            // Arrange
            SendMessageRequest request = new SendMessageRequest();
            request.setReceiverEmail("tenant@test.com");
            request.setSubject("Maintenance Update");
            request.setMessageBody("Your request is being processed");

            Message pmMessage = new Message();
            pmMessage.setMessageId(3L);
            pmMessage.setSender(testPropertyManager);
            pmMessage.setReceiver(testTenant);
            pmMessage.setSubject("Maintenance Update");
            pmMessage.setSentAt(LocalDateTime.now());

            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.save(any(Message.class))).thenReturn(pmMessage);

            // Act
            MessageDTO result = messageService.sendMessage("manager@test.com", request);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Property Manager should send message to landlord")
        void testPMSendMessageToLandlord() {
            // Arrange
            SendMessageRequest request = new SendMessageRequest();
            request.setReceiverEmail("landlord@test.com");
            request.setSubject("Property Report");
            request.setMessageBody("Monthly report attached");

            Message pmMessage = new Message();
            pmMessage.setMessageId(4L);
            pmMessage.setSender(testPropertyManager);
            pmMessage.setReceiver(testLandlord);
            pmMessage.setSubject("Property Report");
            pmMessage.setSentAt(LocalDateTime.now());

            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(messageRepository.save(any(Message.class))).thenReturn(pmMessage);

            // Act
            MessageDTO result = messageService.sendMessage("manager@test.com", request);

            // Assert
            assertNotNull(result);
            assertEquals("landlord@test.com", result.getReceiverEmail());
        }

        @Test
        @DisplayName("Property Manager should get inbox messages")
        void testPMGetInboxMessages() {
            // Arrange
            Message pmReceivedMsg = new Message();
            pmReceivedMsg.setMessageId(5L);
            pmReceivedMsg.setSender(testTenant);
            pmReceivedMsg.setReceiver(testPropertyManager);
            pmReceivedMsg.setSubject("Help needed");
            pmReceivedMsg.setIsRead(false);

            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(messageRepository.findByReceiverUserIdOrderBySentAtDesc(3L))
                .thenReturn(Arrays.asList(pmReceivedMsg));

            // Act
            List<MessageDTO> result = messageService.getInboxMessages("manager@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Property Manager should mark conversation as read")
        void testPMMarkConversationAsRead() {
            // Arrange
            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(messageRepository.findConversation(3L, 1L)).thenReturn(Arrays.asList(testMessage));
            when(messageRepository.save(any(Message.class))).thenReturn(testMessage);

            // Act
            int count = messageService.markConversationAsRead("manager@test.com", "tenant@test.com");

            // Assert
            assertTrue(count >= 0);
        }
    }

    // =========================================================================
    // MESSAGE VALIDATION TESTS
    // =========================================================================
    @Nested
    @DisplayName("Message Validation Tests")
    class MessageValidationTests {

        @Test
        @DisplayName("Should get message by ID")
        void testGetMessageById() {
            // Arrange
            when(messageRepository.findById(1L)).thenReturn(Optional.of(testMessage));

            // Act
            MessageDTO result = messageService.getMessageById(1L);

            // Assert
            assertNotNull(result);
            assertEquals(1L, result.getMessageId());
        }

        @Test
        @DisplayName("Should throw exception for non-existent message")
        void testGetMessageById_NotFound() {
            // Arrange
            when(messageRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(Exception.class, 
                () -> messageService.getMessageById(999L));
        }
    }
}
