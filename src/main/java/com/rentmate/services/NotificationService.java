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
    
    // =========================================================================
    // PAYMENT-SPECIFIC NOTIFICATION METHODS (PBI U5, AB9)
    // =========================================================================
    
    /**
     * Notify tenant about upcoming payment due date
     * @param paymentId The payment ID
     * @param daysUntilDue Days until payment is due
     */
    void notifyPaymentDueSoon(Long paymentId, int daysUntilDue);
    
    /**
     * Notify tenant that payment is due today
     * @param paymentId The payment ID
     */
    void notifyPaymentDueToday(Long paymentId);
    
    /**
     * Notify tenant about overdue payment
     * @param paymentId The payment ID
     * @param daysOverdue Number of days payment is overdue
     */
    void notifyPaymentOverdue(Long paymentId, int daysOverdue);
    
    /**
     * Notify landlord about late payment (PBI AB9)
     * @param paymentId The payment ID
     * @param daysOverdue Number of days payment is overdue
     */
    void notifyLandlordLatePayment(Long paymentId, int daysOverdue);
    
    /**
     * Notify tenant when payment is confirmed/received
     * @param paymentId The payment ID
     */
    void notifyPaymentReceived(Long paymentId);
    
    // =========================================================================
    // LEASE-SPECIFIC NOTIFICATION METHODS (PBI U5)
    // =========================================================================
    
    /**
     * Notify both tenant and landlord about expiring lease
     * @param leaseId The lease ID
     * @param daysUntilExpiry Days until lease expires
     */
    void notifyLeaseExpiringSoon(Long leaseId, int daysUntilExpiry);
    
    // =========================================================================
    // DOCUMENT-SPECIFIC NOTIFICATION METHODS
    // =========================================================================
    
    /**
     * Notify property members when a document is uploaded
     * @param documentId The document ID
     * @param propertyId The property ID the document is shared with
     * @param uploaderEmail The email of the user who uploaded the document
     * @param documentName The name of the uploaded document
     */
    void notifyDocumentUploaded(Long documentId, Long propertyId, String uploaderEmail, String documentName);
    
    /**
     * Count unread document notifications for a user
     * @param email The user's email
     * @return The count of unread document notifications
     */
    long countUnreadDocumentNotifications(String email);
}
