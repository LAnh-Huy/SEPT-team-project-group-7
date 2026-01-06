package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rentmate.models.MessageNotification;
import com.rentmate.models.MessageNotification.NotificationType;

/**
 * Repository for MessageNotification entity.
 * Handles database operations for message notifications.
 */
@Repository
public interface MessageNotificationRepository extends JpaRepository<MessageNotification, Long> {
    
    /**
     * Find all notifications for a specific user
     * @param userId The user ID
     * @return List of notifications
     */
    List<MessageNotification> findByUser_UserId(Long userId);
    
    /**
     * Find unsent notifications for a specific user
     * @param userId The user ID
     * @param isSent Sent status
     * @return List of unsent notifications
     */
    List<MessageNotification> findByUser_UserIdAndIsSent(Long userId, Boolean isSent);
    
    /**
     * Find notifications by type and sent status
     * @param notificationType The notification type
     * @param isSent Sent status
     * @return List of notifications
     */
    List<MessageNotification> findByNotificationTypeAndIsSent(NotificationType notificationType, Boolean isSent);
    
    /**
     * Count unsent notifications for a user
     * @param userId The user ID
     * @param isSent Sent status
     * @return Count of notifications
     */
    long countByUser_UserIdAndIsSent(Long userId, Boolean isSent);
}
