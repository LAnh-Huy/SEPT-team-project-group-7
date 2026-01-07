package com.rentmate.dto.maintenance;

import java.time.LocalDateTime;

import com.rentmate.models.MaintenanceRequest;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for MaintenanceRequest.
 * Used for API responses to avoid exposing entity internals.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRequestDTO {
    
    private Long requestId;
    
    // Property info
    private Long propertyId;
    private String propertyName;
    private String propertyAddress;
    
    // Property's assigned manager info (the manager assigned to manage this property)
    private Long propertyManagerId;
    private String propertyManagerName;
    private String propertyManagerEmail;
    
    // Tenant info
    private Long tenantId;
    private String tenantName;
    private String tenantEmail;
    
    // Landlord info
    private Long landlordId;
    private String landlordName;
    private String landlordEmail;
    
    // Assigned user info
    private Long assignedToId;
    private String assignedToName;
    
    // Request details
    private String title;
    private String description;
    private String priority;
    private String category;
    private String status;
    private String notes;
    
    // Timestamps
    private LocalDateTime submittedDate;
    private LocalDateTime startedDate;
    private LocalDateTime completedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Image count (for display purposes - actual images fetched separately)
    private Integer imageCount;
    
    /**
     * Convert entity to DTO
     */
    public static MaintenanceRequestDTO fromEntity(MaintenanceRequest request) {
        if (request == null) return null;
        
        MaintenanceRequestDTOBuilder builder = MaintenanceRequestDTO.builder()
            .requestId(request.getRequestId())
            .title(request.getTitle())
            .description(request.getDescription())
            .priority(request.getPriority() != null ? request.getPriority().name() : null)
            .category(request.getCategory() != null ? request.getCategory().name() : null)
            .status(request.getStatus() != null ? request.getStatus().name() : null)
            .notes(request.getNotes())
            .submittedDate(request.getSubmittedDate())
            .startedDate(request.getStartedDate())
            .completedDate(request.getCompletedDate())
            .createdAt(request.getCreatedAt())
            .updatedAt(request.getUpdatedAt());
        
        // Property info
        if (request.getProperty() != null) {
            builder.propertyId(request.getProperty().getPropertyId())
                   .propertyName(request.getProperty().getPropertyName())
                   .propertyAddress(request.getProperty().getAddressLine1() + 
                       (request.getProperty().getCity() != null ? ", " + request.getProperty().getCity() : ""));
        }
        
        // Tenant info
        if (request.getTenant() != null) {
            builder.tenantId(request.getTenant().getUserId())
                   .tenantName(request.getTenant().getFirstName() + " " + request.getTenant().getLastName())
                   .tenantEmail(request.getTenant().getEmail());
        }
        
        // Landlord info
        if (request.getLandlord() != null) {
            builder.landlordId(request.getLandlord().getUserId())
                   .landlordName(request.getLandlord().getFirstName() + " " + request.getLandlord().getLastName())
                   .landlordEmail(request.getLandlord().getEmail());
        }
        
        // Assigned user info
        if (request.getAssignedTo() != null) {
            builder.assignedToId(request.getAssignedTo().getUserId())
                   .assignedToName(request.getAssignedTo().getFirstName() + " " + request.getAssignedTo().getLastName());
        }
        
        return builder.build();
    }
}
