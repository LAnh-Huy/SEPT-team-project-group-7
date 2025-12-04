package com.rentmate.property.dto;

import java.time.LocalDateTime;

import com.rentmate.property.PropertyImage;

/**
 * DTO for PropertyImage entity.
 */
public class PropertyImageDTO {
    private Long imageId;
    private Long propertyId;
    private String imageUrl;
    private String imageDescription;
    private Integer displayOrder;
    private Boolean isPrimary;
    private LocalDateTime uploadedAt;

    public PropertyImageDTO() {}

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
    public Long getImageId() { return imageId; }
    public void setImageId(Long imageId) { this.imageId = imageId; }

    public Long getPropertyId() { return propertyId; }
    public void setPropertyId(Long propertyId) { this.propertyId = propertyId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getImageDescription() { return imageDescription; }
    public void setImageDescription(String imageDescription) { this.imageDescription = imageDescription; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public Boolean getIsPrimary() { return isPrimary; }
    public void setIsPrimary(Boolean isPrimary) { this.isPrimary = isPrimary; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
}
