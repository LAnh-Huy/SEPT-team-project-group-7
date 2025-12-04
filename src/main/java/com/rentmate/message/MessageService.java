package com.rentmate.message;

import java.util.List;

/**
 * =============================================================================
 * MESSAGE SERVICE INTERFACE
 * =============================================================================
 * 
 * Defines messaging operations between tenants, landlords, and property managers.
 * Uses email addresses for user identification.
 * 
 * =============================================================================
 */
public interface MessageService {

    /**
     * Send a new message
     * @param senderEmail The email of the user sending the message
     * @param request The message details
     * @return The created message as DTO
     */
    MessageDTO sendMessage(String senderEmail, SendMessageRequest request);

    /**
     * Get all messages for a user (inbox + sent)
     * @param email The email of the user
     * @return List of all messages
     */
    List<MessageDTO> getAllMessagesForUser(String email);

    /**
     * Get inbox messages (received messages)
     * @param email The email of the user
     * @return List of received messages
     */
    List<MessageDTO> getInboxMessages(String email);

    /**
     * Get sent messages
     * @param email The email of the user
     * @return List of sent messages
     */
    List<MessageDTO> getSentMessages(String email);

    /**
     * Get conversation between two users
     * @param email Email of the requesting user
     * @param partnerEmail Email of the conversation partner
     * @return List of messages in the conversation
     */
    List<MessageDTO> getConversation(String email, String partnerEmail);

    /**
     * Get all conversations for inbox view
     * @param email The email of the user
     * @return List of conversations with latest message preview
     */
    List<ConversationDTO> getConversations(String email);

    /**
     * Get unread messages
     * @param email The email of the user
     * @return List of unread messages
     */
    List<MessageDTO> getUnreadMessages(String email);

    /**
     * Get count of unread messages
     * @param email The email of the user
     * @return Count of unread messages
     */
    long getUnreadCount(String email);

    /**
     * Mark a message as read
     * @param messageId The ID of the message
     * @param email The email of the user (to verify they are the receiver)
     * @return The updated message
     */
    MessageDTO markAsRead(Long messageId, String email);

    /**
     * Mark all messages in a conversation as read
     * @param email The email of the user marking messages as read
     * @param partnerEmail The email of the conversation partner
     * @return Number of messages marked as read
     */
    int markConversationAsRead(String email, String partnerEmail);

    /**
     * Get a single message by ID
     * @param messageId The ID of the message
     * @return The message DTO
     */
    MessageDTO getMessageById(Long messageId);

    /**
     * Delete a message (soft delete or actual delete based on implementation)
     * @param messageId The ID of the message
     * @param email The email of the user (to verify ownership)
     */
    void deleteMessage(Long messageId, String email);

    /**
     * Mark a thread as resolved (landlord/property manager only)
     * @param messageId The ID of the message/thread to resolve
     * @param email The email of the user (to verify landlord/property manager)
     * @return The updated message DTO with resolved status
     */
    MessageDTO markThreadAsResolved(Long messageId, String email);

    /**
     * Get all messages with pagination support for lazy loading
     * @param email The email of the user
     * @param page Page number (0-based)
     * @param size Number of messages per page
     * @return List of messages for the requested page
     */
    List<MessageDTO> getMessagesWithPagination(String email, int page, int size);
}
