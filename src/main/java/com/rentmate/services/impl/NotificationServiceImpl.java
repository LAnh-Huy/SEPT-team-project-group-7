package com.rentmate.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.dto.notification.CreateNotificationDTO;
import com.rentmate.dto.notification.NotificationDTO;
import com.rentmate.models.MaintenanceRequest;
import com.rentmate.models.Notification;
import com.rentmate.models.Notification.NotificationType;
import com.rentmate.models.User;
import com.rentmate.repositories.MaintenanceRequestRepository;
import com.rentmate.repositories.NotificationRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.NotificationService;

/**
 * Implementation of NotificationService.
 * Handles all notification operations for the application.
 */
@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MaintenanceRequestRepository maintenanceRequestRepository;
    
    @Override
    public NotificationDTO createNotification(CreateNotificationDTO request) {
        User user;
        
        if (request.getUserId() != null) {
            user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else if (request.getUserEmail() != null) {
            user = userRepository.findByEmail(request.getUserEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            throw new RuntimeException("Either userId or userEmail must be provided");
        }
        
        NotificationType type = NotificationType.valueOf(request.getNotificationType());
        
        Notification notification = new Notification(
                user, type, request.getTitle(), request.getMessage(),
                request.getRelatedId(), request.getRelatedType()
        );
        
        Notification saved = notificationRepository.save(notification);
        return NotificationDTO.fromEntity(saved);
    }
    
    @Override
    public NotificationDTO createNotification(User user, NotificationType type, String title,
                                              String message, Long relatedId, String relatedType) {
        Notification notification = new Notification(user, type, title, message, relatedId, relatedType);
        Notification saved = notificationRepository.save(notification);
        return NotificationDTO.fromEntity(saved);
    }
    
    @Override
    public List<NotificationDTO> getNotificationsByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return notificationRepository.findByUserUserIdOrderByCreatedAtDesc(user.getUserId())
                .stream()
                .map(NotificationDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NotificationDTO> getUnreadNotificationsByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return notificationRepository.findByUserUserIdAndIsReadFalseOrderByCreatedAtDesc(user.getUserId())
                .stream()
                .map(NotificationDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<NotificationDTO> getNotificationsByType(String email, NotificationType type) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return notificationRepository.findByUserUserIdAndNotificationTypeOrderByCreatedAtDesc(user.getUserId(), type)
                .stream()
                .map(NotificationDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countUnreadByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return notificationRepository.countByUserUserIdAndIsReadFalse(user.getUserId());
    }
    
    @Override
    public NotificationDTO markAsRead(Long notificationId, String userEmail) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        // Verify ownership
        if (!notification.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Not authorized to access this notification");
        }
        
        notification.markAsRead();
        Notification saved = notificationRepository.save(notification);
        return NotificationDTO.fromEntity(saved);
    }
    
    @Override
    public int markAllAsRead(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return notificationRepository.markAllAsReadByUserId(user.getUserId());
    }
    
    @Override
    public void deleteNotification(Long notificationId, String userEmail) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        // Verify ownership
        if (!notification.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Not authorized to delete this notification");
        }
        
        notificationRepository.delete(notification);
    }
    
    @Override
    public List<NotificationDTO> getRecentNotifications(String email, int limit) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return notificationRepository.findRecentByUserId(user.getUserId(), limit)
                .stream()
                .map(NotificationDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    // =========================================================================
    // MAINTENANCE-SPECIFIC NOTIFICATION METHODS
    // =========================================================================
    
    @Override
    public void notifyMaintenanceStatusChange(Long requestId, String oldStatus, String newStatus) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
        
        User tenant = request.getTenant();
        
        String title = "Maintenance Update: " + request.getTitle();
        String message = String.format(
                "Your maintenance request '%s' status has been updated from %s to %s.",
                request.getTitle(), oldStatus, newStatus
        );
        
        if ("COMPLETED".equals(newStatus)) {
            message += " The work has been completed.";
        } else if ("IN_PROGRESS".equals(newStatus)) {
            message += " Work has started on your request.";
        } else if ("CANCELLED".equals(newStatus)) {
            message += " The request has been cancelled.";
        }
        
        createNotification(tenant, NotificationType.MAINTENANCE_UPDATE, title, message,
                requestId, "MAINTENANCE_REQUEST");
    }
    
    @Override
    public void notifyNewMaintenanceRequest(Long requestId) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
        
        User landlord = request.getLandlord();
        
        String title = "New Maintenance Request";
        String message = String.format(
                "New maintenance request '%s' has been submitted by %s %s for property at %s. Priority: %s",
                request.getTitle(),
                request.getTenant().getFirstName(),
                request.getTenant().getLastName(),
                request.getProperty().getAddressLine1(),
                request.getPriority().name()
        );
        
        createNotification(landlord, NotificationType.MAINTENANCE_UPDATE, title, message,
                requestId, "MAINTENANCE_REQUEST");
    }
    
    @Override
    public void notifyPendingMaintenance(Long requestId, int daysPending) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
        
        User landlord = request.getLandlord();
        
        String title = "Pending Maintenance Reminder";
        String urgency = daysPending > 7 ? "OVERDUE" : "Pending";
        String message = String.format(
                "[%s] Maintenance request '%s' has been pending for %d days. Priority: %s. Property: %s",
                urgency,
                request.getTitle(),
                daysPending,
                request.getPriority().name(),
                request.getProperty().getAddressLine1()
        );
        
        createNotification(landlord, NotificationType.MAINTENANCE_REMINDER, title, message,
                requestId, "MAINTENANCE_REQUEST");
    }
    
    @Override
    public void notifyDelayedMaintenanceToTenant(Long requestId, int daysSinceUpdate) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
        
        User tenant = request.getTenant();
        
        String title = "Maintenance Status Update";
        String message = String.format(
                "Your maintenance request '%s' has not been updated for %d days. Current status: %s. " +
                "We are working to resolve this as soon as possible.",
                request.getTitle(),
                daysSinceUpdate,
                request.getStatus().name()
        );
        
        createNotification(tenant, NotificationType.MAINTENANCE_REMINDER, title, message,
                requestId, "MAINTENANCE_REQUEST");
    }
    
    @Override
    public void notifyPropertyManagerAssignment(Long requestId, Long propertyManagerId) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
        
        User propertyManager = userRepository.findById(propertyManagerId)
                .orElseThrow(() -> new RuntimeException("Property manager not found"));
        
        String title = "New Maintenance Assignment";
        String message = String.format(
                "You have been assigned to maintenance request '%s' at %s. " +
                "Priority: %s. Submitted by tenant: %s %s. Please review and take action.",
                request.getTitle(),
                request.getProperty().getAddressLine1(),
                request.getPriority().name(),
                request.getTenant().getFirstName(),
                request.getTenant().getLastName()
        );
        
        createNotification(propertyManager, NotificationType.MAINTENANCE_UPDATE, title, message,
                requestId, "MAINTENANCE_REQUEST");
    }
}
