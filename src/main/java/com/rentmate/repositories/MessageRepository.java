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

    // Get all messages received by a user, newest first (excluding deleted by receiver)
    @Query("SELECT m FROM Message m WHERE m.receiver.userId = :receiverId AND (m.deletedByReceiver = false OR m.deletedByReceiver IS NULL) ORDER BY m.sentAt DESC")
    List<Message> findByReceiverUserIdOrderBySentAtDesc(@Param("receiverId") Long receiverId);

    // Get all messages sent by a user, newest first (excluding deleted by sender)
    @Query("SELECT m FROM Message m WHERE m.sender.userId = :senderId AND (m.deletedBySender = false OR m.deletedBySender IS NULL) ORDER BY m.sentAt DESC")
    List<Message> findBySenderUserIdOrderBySentAtDesc(@Param("senderId") Long senderId);

    /**
     * Find all messages for a user (sent or received), ordered by sent date
     * descending, excluding messages deleted by that user
     */
    @Query("SELECT m FROM Message m WHERE "
            + "(m.sender.userId = :userId AND (m.deletedBySender = false OR m.deletedBySender IS NULL)) OR "
            + "(m.receiver.userId = :userId AND (m.deletedByReceiver = false OR m.deletedByReceiver IS NULL)) "
            + "ORDER BY m.sentAt DESC")
    List<Message> findAllByUserId(@Param("userId") Long userId);

    /**
     * Find conversation between two users, ordered by sent date ascending,
     * excluding messages deleted by the requesting user
     */
    @Query("SELECT m FROM Message m WHERE "
            + "((m.sender.userId = :userId1 AND m.receiver.userId = :userId2 AND (m.deletedBySender = false OR m.deletedBySender IS NULL)) OR "
            + "(m.sender.userId = :userId2 AND m.receiver.userId = :userId1 AND (m.deletedByReceiver = false OR m.deletedByReceiver IS NULL))) "
            + "ORDER BY m.sentAt ASC")
    List<Message> findConversationForUser(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    /**
     * Find conversation between two users (all messages, for internal use)
     */
    @Query("SELECT m FROM Message m WHERE "
            + "(m.sender.userId = :userId1 AND m.receiver.userId = :userId2) OR "
            + "(m.sender.userId = :userId2 AND m.receiver.userId = :userId1) "
            + "ORDER BY m.sentAt ASC")
    List<Message> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    /**
     * Find unread messages for a user (excluding deleted by receiver)
     */
    @Query("SELECT m FROM Message m WHERE m.receiver.userId = :receiverId AND m.isRead = false AND (m.deletedByReceiver = false OR m.deletedByReceiver IS NULL) ORDER BY m.sentAt DESC")
    List<Message> findByReceiverUserIdAndIsReadFalseOrderBySentAtDesc(@Param("receiverId") Long receiverId);

    /**
     * Count unread messages for a user (excluding deleted by receiver)
     */
    @Query("SELECT COUNT(m) FROM Message m WHERE m.receiver.userId = :receiverId AND m.isRead = false AND (m.deletedByReceiver = false OR m.deletedByReceiver IS NULL)")
    long countByReceiverUserIdAndIsReadFalse(@Param("receiverId") Long receiverId);

    /**
     * Find messages related to a specific property
     */
    List<Message> findByPropertyPropertyIdOrderBySentAtDesc(Long propertyId);

    /**
     * Get distinct users that a user has conversations with (excluding fully
     * deleted conversations)
     */
    @Query("SELECT DISTINCT CASE WHEN m.sender.userId = :userId THEN m.receiver ELSE m.sender END "
            + "FROM Message m WHERE "
            + "(m.sender.userId = :userId AND (m.deletedBySender = false OR m.deletedBySender IS NULL)) OR "
            + "(m.receiver.userId = :userId AND (m.deletedByReceiver = false OR m.deletedByReceiver IS NULL))")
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
            + "    WHERE (sender_id = :userId AND (deleted_by_sender = 0 OR deleted_by_sender IS NULL)) "
            + "       OR (receiver_id = :userId AND (deleted_by_receiver = 0 OR deleted_by_receiver IS NULL)) "
            + "    GROUP BY LEAST(sender_id, receiver_id), GREATEST(sender_id, receiver_id)"
            + ") latest ON "
            + "    LEAST(m.sender_id, m.receiver_id) = latest.user1 AND "
            + "    GREATEST(m.sender_id, m.receiver_id) = latest.user2 AND "
            + "    m.sent_at = latest.max_sent_at "
            + "ORDER BY m.sent_at DESC",
            nativeQuery = true)
    List<Message> findLatestMessagesPerConversation(@Param("userId") Long userId);

    /**
     * Find messages with pagination for lazy loading (ordered oldest to
     * newest), excluding deleted
     */
    @Query("SELECT m FROM Message m WHERE "
            + "(m.sender.userId = :userId1 AND (m.deletedBySender = false OR m.deletedBySender IS NULL)) OR "
            + "(m.receiver.userId = :userId2 AND (m.deletedByReceiver = false OR m.deletedByReceiver IS NULL)) "
            + "ORDER BY m.sentAt ASC")
    List<Message> findByReceiverUserIdOrSenderUserIdOrderBySentAtAsc(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2,
            Pageable pageable);
}
