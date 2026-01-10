package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rentmate.models.Notification;
import com.rentmate.models.Notification.NotificationType;

/**
 * Repository for Notification entity.
 * Provides database operations for the notification system.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Find all notifications for a user, ordered by creation date (newest first)
     */
    List<Notification> findByUserUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * Find unread notifications for a user
     */
    List<Notification> findByUserUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    
    /**
     * Find notifications by type for a user
     */
    List<Notification> findByUserUserIdAndNotificationTypeOrderByCreatedAtDesc(
            Long userId, NotificationType type);
    
    /**
     * Count unread notifications for a user
     */
    long countByUserUserIdAndIsReadFalse(Long userId);
    
    /**
     * Count unread notifications for a user by type
     */
    long countByUserUserIdAndIsReadFalseAndNotificationType(Long userId, NotificationType type);
    
    /**
     * Mark all notifications as read for a user
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP " +
           "WHERE n.user.userId = :userId AND n.isRead = false")
    int markAllAsReadByUserId(@Param("userId") Long userId);
    
    /**
     * Mark specific notification as read
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP " +
           "WHERE n.notificationId = :notificationId")
    int markAsRead(@Param("notificationId") Long notificationId);
    
    /**
     * Find notifications related to a specific entity (e.g., maintenance request)
     */
    List<Notification> findByRelatedIdAndRelatedTypeOrderByCreatedAtDesc(
            Long relatedId, String relatedType);
    
    /**
     * Delete old read notifications (for cleanup)
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.isRead = true AND n.readAt < :cutoffDate")
    int deleteOldReadNotifications(@Param("cutoffDate") java.time.LocalDateTime cutoffDate);
    
    /**
     * Get recent notifications for a user (limited)
     */
    @Query("SELECT n FROM Notification n WHERE n.user.userId = :userId " +
           "ORDER BY n.createdAt DESC LIMIT :limit")
    List<Notification> findRecentByUserId(@Param("userId") Long userId, @Param("limit") int limit);
}
