package com.rentmate.services;

import java.util.List;

import com.rentmate.models.Message;
import com.rentmate.models.MessageNotification;
import com.rentmate.models.User;

/**
 * Service interface for managing message notifications.
 * Handles in-app and email notifications for new messages.
 */
public interface NotificationService {
    
    /**
     * Create notification when a new message is sent
     * @param message The message
     * @param receiver The receiver user
     */
    void createNotificationForMessage(Message message, User receiver);
    
    /**
     * Get unsent in-app notifications for a user
     * @param userId The user ID
     * @return List of unsent notifications
     */
    List<MessageNotification> getUnsentInAppNotifications(Long userId);
    
    /**
     * Mark notification as sent
     * @param notificationId The notification ID
     */
    void markNotificationAsSent(Long notificationId);
    
    /**
     * Get notification count for a user
     * @param userId The user ID
     * @return Count of unsent notifications
     */
    long getNotificationCount(Long userId);
    
    /**
     * Send email notification (if enabled)
     * @param notification The notification to send
     */
    void sendEmailNotification(MessageNotification notification);
}
