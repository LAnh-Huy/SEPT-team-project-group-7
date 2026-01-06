package com.rentmate.models;

import java.time.LocalDateTime;

import com.rentmate.enums.AttentionLevel;
import com.rentmate.enums.MaintenanceCategory;
import com.rentmate.enums.ProgressStatus;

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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


// Database model for maintenance requests.
// Tenants use this to report issues with their rental property (broken appliances, leaks, etc.).
//
// How maintenance requests flow through the app:
// 1. Tenant submits a maintenance request through the frontend
// 2. Request is saved with status PENDING and attention level (LOW, MEDIUM, HIGH)
// 3. Landlord or property manager sees it in their dashboard
// 4. They update status to INPROGRESS when they start working on it
// 5. When fixed, they mark it as DONE
// 6. Tenant gets notified of status changes
//
// Key fields:
// - property: which property has the issue
// - tenant: who reported it
// - landlord: property owner who needs to fix it
// - propertyManager: optional, if property is professionally managed
// - progressStatus: PENDING, INPROGRESS, or DONE
// - attentionLevel: LOW (cosmetic), MEDIUM (soon), HIGH (urgent/safety)
// - title and description: what the problem is
//
// Related files:
// - MaintenanceRequestController.java (API endpoints)
// - MaintenanceRequestService.java (business logic)
@Entity
@Table(name = "maintenance_requests")
@Getter
@Setter
@NoArgsConstructor
public class MaintenanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "landlord_id", nullable = false)
    private User landlord;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttentionLevel priority = AttentionLevel.MEDIUM;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private MaintenanceCategory category;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgressStatus status = ProgressStatus.SUBMITTED;
    
    @Column(name = "submitted_date", updatable = false)
    private LocalDateTime submittedDate;
    
    @Column(name = "started_date")
    private LocalDateTime startedDate;
    
    @Column(name = "completed_date")
    private LocalDateTime completedDate;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        submittedDate = LocalDateTime.now();
        if (status == null) {
            status = ProgressStatus.SUBMITTED;
        }
        if (priority == null) {
            priority = AttentionLevel.MEDIUM;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public MaintenanceRequest(Property property, User tenant, User landlord, 
                              String title, String description, 
                              AttentionLevel priority, MaintenanceCategory category) {
        this.property = property;
        this.tenant = tenant;
        this.landlord = landlord;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.status = ProgressStatus.SUBMITTED;
    }
}
