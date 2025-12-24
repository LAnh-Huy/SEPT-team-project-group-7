package com.rentmate.message;

import com.rentmate.models.Property;
import com.rentmate.models.Message;
import com.rentmate.models.User;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.repositories.MessageRepository;
import com.rentmate.dto.message.MessageDTO;
import com.rentmate.dto.message.ConversationDTO;
import com.rentmate.dto.message.SendMessageRequest;
import com.rentmate.services.impl.MessageServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MessageServiceImpl Tests all messaging business logic
 */
@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private MessageServiceImpl messageService;

    private User tenant;
    private User landlord;
    private Property property;
    private Message sampleMessage;

    @BeforeEach
    void setUp() {
        // Create tenant user
        tenant = new User();
        tenant.setUserId(1L);
        tenant.setEmail("tenant@test.com");
        tenant.setFirstName("Mike");
        tenant.setLastName("Davis");
        tenant.setUserType(User.UserType.TENANT);

        // Create landlord user
        landlord = new User();
        landlord.setUserId(2L);
        landlord.setEmail("landlord@test.com");
        landlord.setFirstName("John");
        landlord.setLastName("Smith");
        landlord.setUserType(User.UserType.LANDLORD);

        // Create property
        property = new Property();
        property.setPropertyId(1L);
        property.setPropertyName("Test Property");

        // Create sample message
        sampleMessage = new Message();
        sampleMessage.setMessageId(1L);
        sampleMessage.setSender(tenant);
        sampleMessage.setReceiver(landlord);
        sampleMessage.setProperty(property);
        sampleMessage.setSubject("Test Subject");
        sampleMessage.setMessageBody("Test message body");
        sampleMessage.setIsRead(false);
        sampleMessage.setSentAt(LocalDateTime.now());
    }

    // =========================================================================
    // SEND MESSAGE TESTS
    // =========================================================================
    @Test
    @DisplayName("When tenant sends valid message, it should be stored in database with correct timestamp")
    void testSendValidMessage() {
        SendMessageRequest request = new SendMessageRequest();
        request.setReceiverEmail("landlord@test.com");
        request.setSubject("Test Subject");
        request.setMessageBody("Test message body");

        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> {
            Message saved = invocation.getArgument(0);
            saved.setMessageId(1L);
            saved.setSentAt(LocalDateTime.now());
            return saved;
        });

        MessageDTO result = messageService.sendMessage("tenant@test.com", request);

        assertNotNull(result);
        assertEquals("tenant@test.com", result.getSenderEmail());
        assertEquals("landlord@test.com", result.getReceiverEmail());
        assertEquals("Test Subject", result.getSubject());
        assertNotNull(result.getSentAt());
        verify(messageRepository).save(any(Message.class));
    }

    @Test
    @DisplayName("When sending message with property context, it should link to property")
    void testSendMessageWithProperty() {
        SendMessageRequest request = new SendMessageRequest();
        request.setReceiverEmail("landlord@test.com");
        request.setPropertyId(1L);
        request.setSubject("Question about property");
        request.setMessageBody("Is this available?");

        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> {
            Message saved = invocation.getArgument(0);
            saved.setMessageId(1L);
            return saved;
        });

        MessageDTO result = messageService.sendMessage("tenant@test.com", request);

        assertNotNull(result);
        assertEquals(1L, result.getPropertyId());
        assertEquals("Test Property", result.getPropertyName());
    }

    @Test
    @DisplayName("When sender not found, should throw EntityNotFoundException")
    void testSendMessageSenderNotFound() {
        SendMessageRequest request = new SendMessageRequest();
        request.setReceiverEmail("landlord@test.com");
        request.setSubject("Test");
        request.setMessageBody("Test");

        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, ()
                -> messageService.sendMessage("unknown@test.com", request));
    }

    @Test
    @DisplayName("When receiver not found, should throw EntityNotFoundException")
    void testSendMessageReceiverNotFound() {
        SendMessageRequest request = new SendMessageRequest();
        request.setReceiverEmail("unknown@test.com");
        request.setSubject("Test");
        request.setMessageBody("Test");

        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, ()
                -> messageService.sendMessage("tenant@test.com", request));
    }

    // =========================================================================
    // GET MESSAGES TESTS
    // =========================================================================
    @Test
    @DisplayName("When opening chat page, full history should load correctly")
    void testGetAllMessagesForUser() {
        List<Message> received = Collections.singletonList(sampleMessage);
        List<Message> sent = new ArrayList<>();

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.findByReceiverUserIdOrderBySentAtDesc(2L)).thenReturn(received);
        when(messageRepository.findBySenderUserIdOrderBySentAtDesc(2L)).thenReturn(sent);

        List<MessageDTO> result = messageService.getAllMessagesForUser("landlord@test.com");

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("When no messages exist, should return empty list without error")
    void testGetMessagesEmptyState() {
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(messageRepository.findByReceiverUserIdOrderBySentAtDesc(1L)).thenReturn(Collections.emptyList());

        List<MessageDTO> result = messageService.getInboxMessages("tenant@test.com");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("When getting inbox, should return received messages ordered by date")
    void testGetInboxMessages() {
        List<Message> messages = Collections.singletonList(sampleMessage);

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.findByReceiverUserIdOrderBySentAtDesc(2L)).thenReturn(messages);

        List<MessageDTO> result = messageService.getInboxMessages("landlord@test.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("tenant@test.com", result.get(0).getSenderEmail());
    }

    @Test
    @DisplayName("When getting sent messages, should return outbox")
    void testGetSentMessages() {
        List<Message> messages = Collections.singletonList(sampleMessage);

        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(messageRepository.findBySenderUserIdOrderBySentAtDesc(1L)).thenReturn(messages);

        List<MessageDTO> result = messageService.getSentMessages("tenant@test.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("landlord@test.com", result.get(0).getReceiverEmail());
    }

    // =========================================================================
    // CONVERSATION TESTS
    // =========================================================================
    @Test
    @DisplayName("When viewing history, messages should be ordered oldest to newest")
    void testGetConversationOrdering() {
        Message olderMessage = new Message();
        olderMessage.setMessageId(1L);
        olderMessage.setSender(tenant);
        olderMessage.setReceiver(landlord);
        olderMessage.setSubject("Older");
        olderMessage.setMessageBody("Older message");
        olderMessage.setSentAt(LocalDateTime.now().minusHours(2));
        olderMessage.setIsRead(true);

        Message newerMessage = new Message();
        newerMessage.setMessageId(2L);
        newerMessage.setSender(landlord);
        newerMessage.setReceiver(tenant);
        newerMessage.setSubject("Newer");
        newerMessage.setMessageBody("Newer message");
        newerMessage.setSentAt(LocalDateTime.now());
        newerMessage.setIsRead(false);

        List<Message> conversation = Arrays.asList(olderMessage, newerMessage);

        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.findConversation(1L, 2L)).thenReturn(conversation);

        List<MessageDTO> result = messageService.getConversation("tenant@test.com", "landlord@test.com");

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getMessageId()); // Older first
        assertEquals(2L, result.get(1).getMessageId()); // Newer second
    }

    @Test
    @DisplayName("When dashboard loads, all conversations should appear correctly")
    void testGetConversations() {
        List<User> partners = Collections.singletonList(landlord);
        List<Message> conversation = Collections.singletonList(sampleMessage);

        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(messageRepository.findConversationPartners(1L)).thenReturn(partners);
        when(messageRepository.findConversation(1L, 2L)).thenReturn(conversation);

        List<ConversationDTO> result = messageService.getConversations("tenant@test.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Smith", result.get(0).getPartnerName());
        assertEquals("landlord@test.com", result.get(0).getPartnerEmail());
    }

    // =========================================================================
    // MARK AS READ TESTS
    // =========================================================================
    @Test
    @DisplayName("When landlord marks message as read, it should update correctly")
    void testMarkAsRead() {
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.findById(1L)).thenReturn(Optional.of(sampleMessage));
        when(messageRepository.save(any(Message.class))).thenReturn(sampleMessage);

        MessageDTO result = messageService.markAsRead(1L, "landlord@test.com");

        assertTrue(result.getIsRead());
        assertNotNull(sampleMessage.getReadAt());
        verify(messageRepository).save(sampleMessage);
    }

    @Test
    @DisplayName("When non-receiver marks as read, should throw exception")
    void testMarkAsReadNotReceiver() {
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(messageRepository.findById(1L)).thenReturn(Optional.of(sampleMessage));

        assertThrows(IllegalArgumentException.class, ()
                -> messageService.markAsRead(1L, "tenant@test.com"));
    }

    @Test
    @DisplayName("When message not found for marking as read, should throw exception")
    void testMarkAsReadMessageNotFound() {
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, ()
                -> messageService.markAsRead(999L, "landlord@test.com"));
    }

    @Test
    @DisplayName("When marking conversation as read, should count updated messages")
    void testMarkConversationAsRead() {
        Message unreadMessage = new Message();
        unreadMessage.setMessageId(2L);
        unreadMessage.setSender(tenant);
        unreadMessage.setReceiver(landlord);
        unreadMessage.setSubject("Unread");
        unreadMessage.setMessageBody("Unread message");
        unreadMessage.setIsRead(false);

        List<Message> conversation = Arrays.asList(sampleMessage, unreadMessage);

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(messageRepository.findConversation(2L, 1L)).thenReturn(conversation);
        when(messageRepository.save(any(Message.class))).thenAnswer(i -> i.getArgument(0));

        int count = messageService.markConversationAsRead("landlord@test.com", "tenant@test.com");

        assertEquals(2, count);
    }

    // =========================================================================
    // UNREAD MESSAGES TESTS
    // =========================================================================
    @Test
    @DisplayName("When getting unread messages, should return only unread")
    void testGetUnreadMessages() {
        List<Message> unread = Collections.singletonList(sampleMessage);

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.findByReceiverUserIdAndIsReadFalseOrderBySentAtDesc(2L)).thenReturn(unread);

        List<MessageDTO> result = messageService.getUnreadMessages("landlord@test.com");

        assertEquals(1, result.size());
        assertFalse(result.get(0).getIsRead());
    }

    @Test
    @DisplayName("When getting unread count, should return correct number")
    void testGetUnreadCount() {
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.countByReceiverUserIdAndIsReadFalse(2L)).thenReturn(5L);

        long count = messageService.getUnreadCount("landlord@test.com");

        assertEquals(5L, count);
    }

    // =========================================================================
    // SINGLE MESSAGE OPERATIONS
    // =========================================================================
    @Test
    @DisplayName("When getting message by valid ID, should return message")
    void testGetMessageById() {
        when(messageRepository.findById(1L)).thenReturn(Optional.of(sampleMessage));

        MessageDTO result = messageService.getMessageById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getMessageId());
        assertEquals("Test Subject", result.getSubject());
    }

    @Test
    @DisplayName("When getting message by invalid ID, should throw exception")
    void testGetMessageByInvalidId() {
        when(messageRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, ()
                -> messageService.getMessageById(999L));
    }

    // =========================================================================
    // DELETE MESSAGE TESTS
    // =========================================================================
    @Test
    @DisplayName("When sender deletes own message, should succeed")
    void testDeleteMessageBySender() {
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(messageRepository.findById(1L)).thenReturn(Optional.of(sampleMessage));

        messageService.deleteMessage(1L, "tenant@test.com");

        verify(messageRepository).delete(sampleMessage);
    }

    @Test
    @DisplayName("When receiver deletes message, should succeed")
    void testDeleteMessageByReceiver() {
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(landlord));
        when(messageRepository.findById(1L)).thenReturn(Optional.of(sampleMessage));

        messageService.deleteMessage(1L, "landlord@test.com");

        verify(messageRepository).delete(sampleMessage);
    }

    @Test
    @DisplayName("When non-owner tries to delete, should throw exception")
    void testDeleteMessageNotAuthorized() {
        User other = new User();
        other.setUserId(99L);
        other.setEmail("other@test.com");

        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(other));
        when(messageRepository.findById(1L)).thenReturn(Optional.of(sampleMessage));

        assertThrows(IllegalArgumentException.class, ()
                -> messageService.deleteMessage(1L, "other@test.com"));
    }

    @Test
    @DisplayName("When deleting non-existent message, should throw exception")
    void testDeleteMessageNotFound() {
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(tenant));
        when(messageRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, ()
                -> messageService.deleteMessage(999L, "tenant@test.com"));
    }
}
