package com.rentmate.dto.maintenance;

import com.rentmate.models.MaintenanceImage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for MaintenanceImage entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceImageDTO {
    
    private Long imageId;
    private Long requestId;
    private String imageUrl;
    private String imageDescription;
    private Long uploadedById;
    private String uploadedByName;
    private String uploadedAt;
    
    public static MaintenanceImageDTO fromEntity(MaintenanceImage image) {
        return MaintenanceImageDTO.builder()
                .imageId(image.getImageId())
                .requestId(image.getMaintenanceRequest().getRequestId())
                .imageUrl(image.getImageUrl())
                .imageDescription(image.getImageDescription())
                .uploadedById(image.getUploadedBy().getUserId())
                .uploadedByName(image.getUploadedBy().getFirstName() + " " + image.getUploadedBy().getLastName())
                .uploadedAt(image.getUploadedAt() != null ? image.getUploadedAt().toString() : null)
                .build();
    }
}
