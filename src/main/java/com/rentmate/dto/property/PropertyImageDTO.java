package com.rentmate.dto.property;

import java.time.LocalDateTime;

import com.rentmate.models.PropertyImage;

// Data Transfer Object for property images.
// This is the JSON format for images returned to the frontend.
//
// Property images are separate from the Property entity itself because:
// - Each property can have 1-10 images
// - Images are large files stored on disk
// - The database only stores metadata (path, order, etc.)
//
// How images are organized:
// - displayOrder: determines the sequence in galleries (1, 2, 3...)
// - isPrimary: one image is marked as the featured image for listings
// - imageUrl: path to the file (like /img/properties/5/abc123.jpg)
//
// When a property is fetched:
// 1. Property entity is loaded from database
// 2. PropertyImage entities are loaded (relationship)
// 3. Each PropertyImage is converted to PropertyImageDTO using fromEntity()
// 4. DTOs are added to PropertyDTO.images list
// 5. Frontend displays them in order
//
// Related files:
// - PropertyImage.java (database entity)
// - PropertyDTO.java (includes list of these DTOs)
// - PropertyImageController.java (image upload/delete)
public class PropertyImageDTO {

    private Long imageId;
    private Long propertyId;
    private String imageUrl;
    private String imageDescription;
    private Integer displayOrder;
    private Boolean isPrimary;
    private LocalDateTime uploadedAt;

    public PropertyImageDTO() {
    }

    // Convert a PropertyImage entity to DTO for API response
    public static PropertyImageDTO fromEntity(PropertyImage image) {
        PropertyImageDTO dto = new PropertyImageDTO();
        dto.setImageId(image.getImageId());
        dto.setPropertyId(image.getProperty().getPropertyId());
        dto.setImageUrl(image.getImageUrl());
        dto.setImageDescription(image.getImageDescription());
        dto.setDisplayOrder(image.getDisplayOrder());
        dto.setIsPrimary(image.getIsPrimary());
        dto.setUploadedAt(image.getUploadedAt());
        return dto;
    }

    // Getters and Setters
    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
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
