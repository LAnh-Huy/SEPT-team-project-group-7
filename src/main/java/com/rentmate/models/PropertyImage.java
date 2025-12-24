package com.rentmate.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

// Database model for property images.
// Each property can have 1-10 images stored locally on the server.
//
// How property images work:
// 1. Landlord creates a property listing
// 2. They upload images through PropertyImageController
// 3. Images are saved to disk at src/main/resources/img/properties/{propertyId}/
// 4. Database stores the file path (like /img/properties/5/abc123.jpg)
// 5. One image is marked as "primary" - this shows in property lists
// 6. Tenants view images when browsing properties
//
// Key fields:
// - property: links to the Property this image belongs to
// - imageUrl: path to the image file (accessible via WebConfig)
// - isPrimary: true for the main image shown in listings
// - displayOrder: determines the order images appear in galleries
//
// Image validation:
// - Max 10 images per property
// - Min 1 image required
// - Max 5MB file size
// - Only JPEG, PNG, GIF, WebP formats allowed
//
// Related files:
// - PropertyImageController.java (upload/delete endpoints)
// - WebConfig.java (serves image files)
// - PropertyImageDTO.java (API response format)
@Entity
@Table(name = "property_images")
public class PropertyImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "image_id")
    private Long imageId;

    @ManyToOne
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "image_description", length = 255)
    private String imageDescription;

    @Column(name = "display_order")
    private Integer displayOrder = 0;

    @Column(name = "is_primary")
    private Boolean isPrimary = false;

    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }

    // Constructors
    public PropertyImage() {
    }

    public PropertyImage(Property property, String imageUrl, Boolean isPrimary) {
        this.property = property;
        this.imageUrl = imageUrl;
        this.isPrimary = isPrimary;
    }

    // Getters and Setters
    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImageDescription() {
        return imageDescription;
    }

    public void setImageDescription(String imageDescription) {
        this.imageDescription = imageDescription;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Boolean getIsPrimary() {
        return isPrimary;
    }

    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
