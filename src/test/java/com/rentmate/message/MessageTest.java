package com.rentmate.message;

import com.rentmate.models.User;
import com.rentmate.models.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Message entity Tests message creation, timestamps, and entity
 * relationships
 */
class MessageTest {

    private User sender;
    private User receiver;
    private Message message;

    @BeforeEach
    void setUp() {
        // Create mock users
        sender = new User();
        sender.setUserId(1L);
        sender.setEmail("tenant@test.com");
        sender.setFirstName("Mike");
        sender.setLastName("Davis");

        receiver = new User();
        receiver.setUserId(2L);
        receiver.setEmail("landlord@test.com");
        receiver.setFirstName("John");
        receiver.setLastName("Smith");

        // Create a message
        message = new Message(sender, receiver, "Test Subject", "Test message body");
    }

    @Test
    @DisplayName("When creating a message with valid data, it should store correctly")
    void testMessageCreation() {
        assertNotNull(message);
        assertEquals(sender, message.getSender());
        assertEquals(receiver, message.getReceiver());
        assertEquals("Test Subject", message.getSubject());
        assertEquals("Test message body", message.getMessageBody());
    }

    @Test
    @DisplayName("When a message is created, isRead should default to false")
    void testDefaultIsReadFalse() {
        Message newMessage = new Message();
        assertFalse(newMessage.getIsRead());
    }

    @Test
    @DisplayName("When sending a message, the system should store it with correct timestamp")
    void testMessageTimestamp() {
        LocalDateTime before = LocalDateTime.now();
        message.setSentAt(LocalDateTime.now());
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(message.getSentAt());
        assertTrue(message.getSentAt().isAfter(before.minusSeconds(1)));
        assertTrue(message.getSentAt().isBefore(after.plusSeconds(1)));
    }

    @Test
    @DisplayName("When marking message as read, it should update readAt timestamp")
    void testMarkAsRead() {
        assertFalse(message.getIsRead());
        assertNull(message.getReadAt());

        message.setIsRead(true);
        message.setReadAt(LocalDateTime.now());

        assertTrue(message.getIsRead());
        assertNotNull(message.getReadAt());
    }

    @Test
    @DisplayName("When message body is empty, it should still create the message object")
    void testEmptyMessageBody() {
        Message emptyMessage = new Message(sender, receiver, "Subject", "");
        assertNotNull(emptyMessage);
        assertEquals("", emptyMessage.getMessageBody());
    }

    @Test
    @DisplayName("When sender equals receiver, message should still be valid")
    void testSelfMessage() {
        Message selfMessage = new Message(sender, sender, "Note to self", "Reminder");
        assertEquals(selfMessage.getSender(), selfMessage.getReceiver());
    }

    @Test
    @DisplayName("When messages are displayed, each should show correct sender/receiver info")
    void testSenderReceiverInfo() {
        assertEquals("tenant@test.com", message.getSender().getEmail());
        assertEquals("landlord@test.com", message.getReceiver().getEmail());
        assertEquals("Mike", message.getSender().getFirstName());
        assertEquals("John", message.getReceiver().getFirstName());
    }

    @Test
    @DisplayName("When property is null, message should still be valid")
    void testMessageWithoutProperty() {
        assertNull(message.getProperty());
        // Message should work without property context
        assertNotNull(message.getSubject());
        assertNotNull(message.getMessageBody());
    }

    @Test
    @DisplayName("Message setters should update values correctly")
    void testSetters() {
        message.setSubject("Updated Subject");
        message.setMessageBody("Updated body");

        assertEquals("Updated Subject", message.getSubject());
        assertEquals("Updated body", message.getMessageBody());
    }
}
