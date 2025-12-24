package com.rentmate.services;

import java.util.List;

import com.rentmate.dto.message.ConversationDTO;
import com.rentmate.dto.message.MessageDTO;
import com.rentmate.dto.message.SendMessageRequest;

// Service interface for messaging between users.
// Enables communication between tenants, landlords, and property managers.
//
// How messaging works:
// 1. User clicks "Send Message" in the frontend
// 2. Frontend calls POST /api/messages/send with message details
// 3. sendMessage() validates users exist and creates the message in database
// 4. Receiver sees unread message count increase in their navigation bar
// 5. When they open their inbox, getInboxMessages() fetches all received messages
// 6. Clicking a message thread calls getConversation() to show the full exchange
//
// Available operations:
// - sendMessage: Create a new message
// - getAllMessagesForUser: Get all messages (inbox + sent) for a user
// - getInboxMessages: Get received messages only
// - getSentMessages: Get messages the user sent
// - getConversation: Get the full conversation between two specific users
// - getConversations: Get all conversation threads with latest message preview (for inbox view)
// - getUnreadMessages: Get messages that haven't been opened yet
// - getUnreadMessageCount: Count of unread messages (for badge on inbox icon)
// - markMessageAsRead: Set isRead=true when user opens a message
// - deleteMessage: Remove a message
//
// All methods use email addresses to identify users (not user IDs) for easier frontend integration.
//
// Related files:
// - MessageController.java (API endpoints)
// - MessageServiceImpl.java (implementation)
// - Message.java (entity model)
// - MessageRepository.java (database queries)
public interface MessageService {

    // Send a new message from one user to another
    MessageDTO sendMessage(String senderEmail, SendMessageRequest request);

    // Get all messages for a user (inbox + sent combined)
    List<MessageDTO> getAllMessagesForUser(String email);

    // Get only received messages (inbox)
    List<MessageDTO> getInboxMessages(String email);

    // Get only sent messages
    List<MessageDTO> getSentMessages(String email);

    // Get the conversation thread between two users
    List<MessageDTO> getConversation(String email, String partnerEmail);

    // Get all conversation threads with latest message preview (for inbox overview)
    List<ConversationDTO> getConversations(String email);

    // Get unread messages only
    List<MessageDTO> getUnreadMessages(String email);

    // Count unread messages (for notification badge)

    long getUnreadCount(String email);

    /**
     * Mark a message as read
     *
     * @param messageId The ID of the message
     * @param email The email of the user (to verify they are the receiver)
     * @return The updated message
     */
    MessageDTO markAsRead(Long messageId, String email);

    /**
     * Mark all messages in a conversation as read
     *
     * @param email The email of the user marking messages as read
     * @param partnerEmail The email of the conversation partner
     * @return Number of messages marked as read
     */
    int markConversationAsRead(String email, String partnerEmail);

    /**
     * Get a single message by ID
     *
     * @param messageId The ID of the message
     * @return The message DTO
     */
    MessageDTO getMessageById(Long messageId);

    /**
     * Delete a message (soft delete or actual delete based on implementation)
     *
     * @param messageId The ID of the message
     * @param email The email of the user (to verify ownership)
     */
    void deleteMessage(Long messageId, String email);

    /**
     * Mark a thread as resolved (landlord/property manager only)
     *
     * @param messageId The ID of the message/thread to resolve
     * @param email The email of the user (to verify landlord/property manager)
     * @return The updated message DTO with resolved status
     */
    MessageDTO markThreadAsResolved(Long messageId, String email);

    /**
     * Get all messages with pagination support for lazy loading
     *
     * @param email The email of the user
     * @param page Page number (0-based)
     * @param size Number of messages per page
     * @return List of messages for the requested page
     */
    List<MessageDTO> getMessagesWithPagination(String email, int page, int size);
}
