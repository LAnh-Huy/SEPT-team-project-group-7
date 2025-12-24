package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rentmate.models.Message;

// Database access layer for Message entities.
// Provides custom queries for the messaging system between users.
//
// How messages are retrieved:
// - findByReceiverUserIdOrderBySentAtDesc: Get all messages received by a user (inbox)
// - findBySenderUserIdOrderBySentAtDesc: Get all messages sent by a user (sent folder)
// - findAllByUserId: Get both sent and received messages for a user (all mail)
// - findConversation: Get the full conversation thread between two users (chat view)
// - findRecentReceivedMessages: Get the latest incoming messages (for notifications)
// - findUnreadMessagesByReceiver: Count unread messages (badge on inbox icon)
// - findMessagesByProperty: Get all messages related to a specific property listing
//
// These queries support:
// - Inbox/Outbox views in the MessagingCenter component
// - Real-time unread message counts
// - Property-specific communication threads
// - Conversation history between landlords and tenants
//
// Related files:
// - MessageService.java (uses these queries)
// - MessageController.java (API endpoints)
// - Message.java (entity model)
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    // Get all messages received by a user, newest first
    List<Message> findByReceiverUserIdOrderBySentAtDesc(Long receiverId);

    // Get all messages sent by a user, newest first
    List<Message> findBySenderUserIdOrderBySentAtDesc(Long senderId);

    /**
     * Find all messages for a user (sent or received), ordered by sent date
     * descending
     */
    @Query("SELECT m FROM Message m WHERE m.sender.userId = :userId OR m.receiver.userId = :userId ORDER BY m.sentAt DESC")
    List<Message> findAllByUserId(@Param("userId") Long userId);

    /**
     * Find conversation between two users, ordered by sent date ascending
     */
    @Query("SELECT m FROM Message m WHERE "
            + "(m.sender.userId = :userId1 AND m.receiver.userId = :userId2) OR "
            + "(m.sender.userId = :userId2 AND m.receiver.userId = :userId1) "
            + "ORDER BY m.sentAt ASC")
    List<Message> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    /**
     * Find unread messages for a user
     */
    List<Message> findByReceiverUserIdAndIsReadFalseOrderBySentAtDesc(Long receiverId);

    /**
     * Count unread messages for a user
     */
    long countByReceiverUserIdAndIsReadFalse(Long receiverId);

    /**
     * Find messages related to a specific property
     */
    List<Message> findByPropertyPropertyIdOrderBySentAtDesc(Long propertyId);

    /**
     * Get distinct users that a user has conversations with
     */
    @Query("SELECT DISTINCT CASE WHEN m.sender.userId = :userId THEN m.receiver ELSE m.sender END "
            + "FROM Message m WHERE m.sender.userId = :userId OR m.receiver.userId = :userId")
    List<com.rentmate.models.User> findConversationPartners(@Param("userId") Long userId);

    /**
     * Get the latest message in each conversation for inbox view
     */
    @Query(value = "SELECT m.* FROM messages m "
            + "INNER JOIN ("
            + "    SELECT "
            + "        LEAST(sender_id, receiver_id) as user1, "
            + "        GREATEST(sender_id, receiver_id) as user2, "
            + "        MAX(sent_at) as max_sent_at "
            + "    FROM messages "
            + "    WHERE sender_id = :userId OR receiver_id = :userId "
            + "    GROUP BY LEAST(sender_id, receiver_id), GREATEST(sender_id, receiver_id)"
            + ") latest ON "
            + "    LEAST(m.sender_id, m.receiver_id) = latest.user1 AND "
            + "    GREATEST(m.sender_id, m.receiver_id) = latest.user2 AND "
            + "    m.sent_at = latest.max_sent_at "
            + "ORDER BY m.sent_at DESC",
            nativeQuery = true)
    List<Message> findLatestMessagesPerConversation(@Param("userId") Long userId);

    /**
     * Find messages with pagination for lazy loading (ordered oldest to newest)
     */
    @Query("SELECT m FROM Message m WHERE m.sender.userId = :userId1 OR m.receiver.userId = :userId2 ORDER BY m.sentAt ASC")
    List<Message> findByReceiverUserIdOrSenderUserIdOrderBySentAtAsc(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2,
            Pageable pageable);
}
