package com.rentmate.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity for custom reminders created by landlords (PBI M3).
 * Allows landlords to set custom reminders for maintenance tasks.
 */
@Entity
@Table(name = "maintenance_reminders")
@Getter
@Setter
@NoArgsConstructor
public class MaintenanceReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reminder_id")
    private Long reminderId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private MaintenanceRequest maintenanceRequest;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String message;
    
    @Column(name = "reminder_date", nullable = false)
    private LocalDateTime reminderDate;
    
    @Column(name = "is_sent", nullable = false)
    private Boolean isSent = false;
    
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isSent == null) isSent = false;
        if (isActive == null) isActive = true;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public MaintenanceReminder(User createdBy, String title, String message, LocalDateTime reminderDate) {
        this.createdBy = createdBy;
        this.title = title;
        this.message = message;
        this.reminderDate = reminderDate;
    }
    
    public MaintenanceReminder(User createdBy, MaintenanceRequest request, String title, 
                               String message, LocalDateTime reminderDate) {
        this(createdBy, title, message, reminderDate);
        this.maintenanceRequest = request;
    }
    
    public void markAsSent() {
        this.isSent = true;
        this.sentAt = LocalDateTime.now();
    }
    
    public void deactivate() {
        this.isActive = false;
    }
}
