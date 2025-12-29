package com.rentmate.dto.maintenance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating a new maintenance request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateMaintenanceRequestDTO {
    
    private Long propertyId;
    private String title;
    private String description;
    private String priority;   // LOW, MEDIUM, HIGH
    private String category;   // PLUMBING, ELECTRICAL, etc.
}
