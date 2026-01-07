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
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity for maintenance request images.
 * Allows tenants to upload photos when submitting maintenance requests.
 * Maximum 5 images per request as per user story M4.
 */
@Entity
@Table(name = "maintenance_images")
@Getter
@Setter
@NoArgsConstructor
public class MaintenanceImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "image_id")
    private Long imageId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private MaintenanceRequest maintenanceRequest;
    
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;
    
    @Column(name = "image_description", length = 255)
    private String imageDescription;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;
    
    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;
    
    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
    
    public MaintenanceImage(MaintenanceRequest request, String imageUrl, User uploadedBy) {
        this.maintenanceRequest = request;
        this.imageUrl = imageUrl;
        this.uploadedBy = uploadedBy;
    }
    
    public MaintenanceImage(MaintenanceRequest request, String imageUrl, String description, User uploadedBy) {
        this(request, imageUrl, uploadedBy);
        this.imageDescription = description;
    }
}
