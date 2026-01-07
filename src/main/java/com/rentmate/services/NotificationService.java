package com.rentmate.services;

import java.util.List;

import com.rentmate.dto.notification.CreateNotificationDTO;
import com.rentmate.dto.notification.NotificationDTO;
import com.rentmate.models.Notification.NotificationType;
import com.rentmate.models.User;

/**
 * Service interface for notification operations.
 * Provides a reusable notification system for:
 * - Maintenance status updates (M1, M5)
 * - Pending maintenance reminders (M2, M5)
 * - Custom reminders (M3)
 * - Payment notifications (future)
 * - Message notifications (future)
 * - Lease expiration warnings (future)
 */
public interface NotificationService {

    /**
     * Create a notification for a user
     */
    NotificationDTO createNotification(CreateNotificationDTO request);
    
    /**
     * Create a notification directly with user object
     */
    NotificationDTO createNotification(User user, NotificationType type, String title, 
                                       String message, Long relatedId, String relatedType);
    
    /**
     * Get all notifications for a user
     */
    List<NotificationDTO> getNotificationsByUserEmail(String email);
    
    /**
     * Get unread notifications for a user
     */
    List<NotificationDTO> getUnreadNotificationsByUserEmail(String email);
    
    /**
     * Get notifications by type for a user
     */
    List<NotificationDTO> getNotificationsByType(String email, NotificationType type);
    
    /**
     * Count unread notifications for a user
     */
    long countUnreadByUserEmail(String email);
    
    /**
     * Mark a notification as read
     */
    NotificationDTO markAsRead(Long notificationId, String userEmail);
    
    /**
     * Mark all notifications as read for a user
     */
    int markAllAsRead(String userEmail);
    
    /**
     * Delete a notification
     */
    void deleteNotification(Long notificationId, String userEmail);
    
    /**
     * Get recent notifications (for notification panel dropdown)
     */
    List<NotificationDTO> getRecentNotifications(String email, int limit);
    
    // =========================================================================
    // MAINTENANCE-SPECIFIC NOTIFICATION METHODS
    // =========================================================================
    
    /**
     * Notify tenant when maintenance status changes (M1)
     */
    void notifyMaintenanceStatusChange(Long requestId, String oldStatus, String newStatus);
    
    /**
     * Notify landlord of new maintenance request
     */
    void notifyNewMaintenanceRequest(Long requestId);
    
    /**
     * Notify landlord of pending/overdue maintenance (M2)
     */
    void notifyPendingMaintenance(Long requestId, int daysPending);
    
    /**
     * Notify tenant of delayed maintenance (M5)
     */
    void notifyDelayedMaintenanceToTenant(Long requestId, int daysSinceUpdate);
    
    /**
     * Notify property manager when assigned to a maintenance request
     */
    void notifyPropertyManagerAssignment(Long requestId, Long propertyManagerId);
}
