package com.rentmate.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity for system notifications.
 * Used for:
 * - Maintenance status updates
 * - Payment reminders
 * - Message alerts
 * - Lease expiration warnings
 * - Custom reminders
 */
@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    public enum NotificationType {
        PAYMENT_DUE,
        PAYMENT_RECEIVED,
        MAINTENANCE_UPDATE,
        MAINTENANCE_REMINDER,
        MESSAGE,
        LEASE_EXPIRING,
        LEASE_STARTED,
        LEASE_TERMINATED,
        PROPERTY_ASSIGNED,
        DOCUMENT_UPLOADED,
        CUSTOM_REMINDER,
        OTHER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false)
    private NotificationType notificationType;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;
    
    @Column(name = "related_id")
    private Long relatedId;
    
    @Column(name = "related_type", length = 50)
    private String relatedType; // e.g., "MAINTENANCE_REQUEST", "PAYMENT", "MESSAGE"
    
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;
    
    @Column(name = "read_at")
    private LocalDateTime readAt;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRead == null) {
            isRead = false;
        }
    }
    
    public Notification(User user, NotificationType type, String title, String message) {
        this.user = user;
        this.notificationType = type;
        this.title = title;
        this.message = message;
        this.isRead = false;
    }
    
    public Notification(User user, NotificationType type, String title, String message, 
                       Long relatedId, String relatedType) {
        this(user, type, title, message);
        this.relatedId = relatedId;
        this.relatedType = relatedType;
    }
    
    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }
}
