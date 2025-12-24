package com.rentmate.models;

import java.time.LocalDate;

import com.rentmate.enums.AttentionLevel;
import com.rentmate.enums.ProgressStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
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
@Table(name = "maintenancerequests")
@Getter
@Setter
@NoArgsConstructor
public class MaintenanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Long Id;
    private String title;
    private String description;
    private LocalDate creationDate;
    @ManyToOne
    @JoinColumn(name = "property_id")
    private Property property;
    private ProgressStatus progressStatus;
    private AttentionLevel attentionLevel;

    @OneToOne
    private User tenant;
    @OneToOne
    private User propertyManager;
    @OneToOne
    private User landlord;

    public MaintenanceRequest(Long id, String title, String description, LocalDate creationDate, Property property,
            ProgressStatus progressStatus, AttentionLevel attentionLevel, User tenant, User propertyManager,
            User landlord) {
        Id = id;
        this.title = title;
        this.description = description;
        this.creationDate = creationDate;
        this.property = property;
        this.progressStatus = progressStatus;
        this.attentionLevel = attentionLevel;
        this.tenant = tenant;
        this.propertyManager = propertyManager;
        this.landlord = landlord;
    }
}
