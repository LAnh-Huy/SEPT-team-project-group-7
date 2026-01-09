package com.rentmate.services.impl;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.dto.notification.CreateNotificationDTO;
import com.rentmate.dto.notification.NotificationDTO;
import com.rentmate.models.LeaseAgreement;
import com.rentmate.models.MaintenanceRequest;
import com.rentmate.models.Notification;
import com.rentmate.models.Notification.NotificationType;
import com.rentmate.models.Payment;
import com.rentmate.models.Property;
import com.rentmate.models.User;
import com.rentmate.repositories.LeaseAgreementRepository;
import com.rentmate.repositories.MaintenanceRequestRepository;
import com.rentmate.repositories.NotificationRepository;
import com.rentmate.repositories.PaymentRepository;
import com.rentmate.repositories.PropertyRepository;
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
    
    @Autowired
    private LeaseAgreementRepository leaseAgreementRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private PropertyRepository propertyRepository;
    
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
    
    // =========================================================================
    // PAYMENT-SPECIFIC NOTIFICATION METHODS (PBI U5, AB9)
    // =========================================================================
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    
    @Override
    public void notifyPaymentDueSoon(Long paymentId, int daysUntilDue) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        User tenant = payment.getTenant();
        BigDecimal amount = payment.getPaymentAmount();
        String dueDate = payment.getPaymentDueDate().format(DATE_FORMAT);
        String propertyAddress = payment.getLease().getProperty().getAddressLine1();
        
        String title = daysUntilDue == 1 
                ? "Rent Due Tomorrow" 
                : String.format("Rent Due in %d Days", daysUntilDue);
        
        String message = String.format(
                "Your rent payment of $%,.2f for %s is due on %s. Please ensure timely payment to avoid late fees.",
                amount, propertyAddress, dueDate
        );
        
        createNotification(tenant, NotificationType.PAYMENT_DUE, title, message,
                paymentId, "PAYMENT");
    }
    
    @Override
    public void notifyPaymentDueToday(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        User tenant = payment.getTenant();
        BigDecimal amount = payment.getPaymentAmount();
        String propertyAddress = payment.getLease().getProperty().getAddressLine1();
        
        String title = "Rent Payment Due Today";
        String message = String.format(
                "Your rent payment of $%,.2f for %s is due today. Please make your payment to avoid late fees.",
                amount, propertyAddress
        );
        
        createNotification(tenant, NotificationType.PAYMENT_DUE, title, message,
                paymentId, "PAYMENT");
    }
    
    @Override
    public void notifyPaymentOverdue(Long paymentId, int daysOverdue) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        User tenant = payment.getTenant();
        BigDecimal amount = payment.getPaymentAmount();
        String dueDate = payment.getPaymentDueDate().format(DATE_FORMAT);
        String propertyAddress = payment.getLease().getProperty().getAddressLine1();
        
        String urgency = daysOverdue >= 7 ? "[URGENT] " : "";
        String title = urgency + "Overdue Rent Payment";
        
        String message = String.format(
                "Your rent payment of $%,.2f for %s was due on %s and is now %d day(s) overdue. " +
                "Please make your payment immediately to avoid additional late fees or further action.",
                amount, propertyAddress, dueDate, daysOverdue
        );
        
        createNotification(tenant, NotificationType.PAYMENT_DUE, title, message,
                paymentId, "PAYMENT");
    }
    
    @Override
    public void notifyLandlordLatePayment(Long paymentId, int daysOverdue) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        User landlord = payment.getLandlord();
        User tenant = payment.getTenant();
        BigDecimal amount = payment.getPaymentAmount();
        String propertyAddress = payment.getLease().getProperty().getAddressLine1();
        
        String urgency = daysOverdue >= 7 ? "[URGENT] " : "";
        String title = urgency + "Late Payment Alert";
        
        String message = String.format(
                "Payment of $%,.2f from %s %s for %s is %d day(s) overdue. " +
                "You may want to follow up with the tenant.",
                amount, tenant.getFirstName(), tenant.getLastName(), propertyAddress, daysOverdue
        );
        
        createNotification(landlord, NotificationType.PAYMENT_DUE, title, message,
                paymentId, "PAYMENT");
    }
    
    @Override
    public void notifyPaymentReceived(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        User tenant = payment.getTenant();
        User landlord = payment.getLandlord();
        BigDecimal amount = payment.getPaymentAmount();
        String propertyAddress = payment.getLease().getProperty().getAddressLine1();
        String paidDate = payment.getPaymentDate() != null 
                ? payment.getPaymentDate().format(DATE_FORMAT) 
                : "today";
        
        // Notify tenant
        String tenantTitle = "Payment Confirmed";
        String tenantMessage = String.format(
                "Your rent payment of $%,.2f for %s has been confirmed. Thank you for your payment!",
                amount, propertyAddress
        );
        createNotification(tenant, NotificationType.PAYMENT_RECEIVED, tenantTitle, tenantMessage,
                paymentId, "PAYMENT");
        
        // Notify landlord
        String landlordTitle = "Payment Received";
        String landlordMessage = String.format(
                "Rent payment of $%,.2f from %s %s for %s has been received on %s.",
                amount, tenant.getFirstName(), tenant.getLastName(), propertyAddress, paidDate
        );
        createNotification(landlord, NotificationType.PAYMENT_RECEIVED, landlordTitle, landlordMessage,
                paymentId, "PAYMENT");
    }
    
    // =========================================================================
    // LEASE-SPECIFIC NOTIFICATION METHODS (PBI U5)
    // =========================================================================
    
    @Override
    public void notifyLeaseExpiringSoon(Long leaseId, int daysUntilExpiry) {
        LeaseAgreement lease = leaseAgreementRepository.findById(leaseId)
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        
        User tenant = lease.getTenant();
        User landlord = lease.getLandlord();
        String propertyAddress = lease.getProperty().getAddressLine1();
        String expiryDate = lease.getEndDate().format(DATE_FORMAT);
        
        String urgency = daysUntilExpiry <= 7 ? "[ACTION REQUIRED] " : "";
        String timeFrame = daysUntilExpiry == 30 ? "in 30 days" :
                           daysUntilExpiry == 14 ? "in 2 weeks" :
                           daysUntilExpiry == 7 ? "in 1 week" :
                           "in " + daysUntilExpiry + " days";
        
        // Notify tenant
        String tenantTitle = urgency + "Lease Expiring Soon";
        String tenantMessage = String.format(
                "Your lease for %s will expire %s on %s. " +
                "Please contact your landlord to discuss renewal options.",
                propertyAddress, timeFrame, expiryDate
        );
        createNotification(tenant, NotificationType.LEASE_EXPIRING, tenantTitle, tenantMessage,
                leaseId, "LEASE");
        
        // Notify landlord
        String landlordTitle = urgency + "Lease Expiring - " + tenant.getFirstName() + " " + tenant.getLastName();
        String landlordMessage = String.format(
                "The lease for %s with %s %s will expire %s on %s. " +
                "Please discuss renewal or prepare for turnover.",
                propertyAddress, tenant.getFirstName(), tenant.getLastName(), timeFrame, expiryDate
        );
        createNotification(landlord, NotificationType.LEASE_EXPIRING, landlordTitle, landlordMessage,
                leaseId, "LEASE");
    }
    
    // =========================================================================
    // DOCUMENT-SPECIFIC NOTIFICATION METHODS
    // =========================================================================
    
    @Override
    public void notifyDocumentUploaded(Long documentId, Long propertyId, String uploaderEmail, String documentName) {
        if (propertyId == null) {
            return; // No notification for private documents
        }
        
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        
        User uploader = userRepository.findByEmail(uploaderEmail)
                .orElse(null);
        String uploaderName = uploader != null 
                ? uploader.getFirstName() + " " + uploader.getLastName() 
                : uploaderEmail;
        
        String title = "New Document Shared";
        String message = String.format(
                "%s has uploaded a new document \"%s\" for property \"%s\".",
                uploaderName, documentName, property.getPropertyName()
        );
        
        // Notify landlord (if not the uploader)
        if (property.getLandlordId() != null) {
            userRepository.findById(property.getLandlordId()).ifPresent(landlord -> {
                if (!landlord.getEmail().equalsIgnoreCase(uploaderEmail)) {
                    createNotification(landlord, NotificationType.DOCUMENT_UPLOADED, title, message,
                            documentId, "DOCUMENT");
                }
            });
        }
        
        // Notify property manager (if not the uploader)
        if (property.getPropertyManagerId() != null) {
            userRepository.findById(property.getPropertyManagerId()).ifPresent(manager -> {
                if (!manager.getEmail().equalsIgnoreCase(uploaderEmail)) {
                    createNotification(manager, NotificationType.DOCUMENT_UPLOADED, title, message,
                            documentId, "DOCUMENT");
                }
            });
        }
        
        // Notify tenant(s) of this property (from active leases)
        leaseAgreementRepository.findByPropertyPropertyIdAndLeaseStatus(propertyId, LeaseAgreement.LeaseStatus.ACTIVE)
                .ifPresent(lease -> {
                    User tenant = lease.getTenant();
                    if (tenant != null && !tenant.getEmail().equalsIgnoreCase(uploaderEmail)) {
                        createNotification(tenant, NotificationType.DOCUMENT_UPLOADED, title, message,
                                documentId, "DOCUMENT");
                    }
                });
    }
    
    @Override
    public long countUnreadDocumentNotifications(String email) {
        User user = userRepository.findByEmail(email)
                .orElse(null);
        if (user == null) {
            return 0;
        }
        return notificationRepository.countByUserUserIdAndIsReadFalseAndNotificationType(
                user.getUserId(), NotificationType.DOCUMENT_UPLOADED);
    }
}
