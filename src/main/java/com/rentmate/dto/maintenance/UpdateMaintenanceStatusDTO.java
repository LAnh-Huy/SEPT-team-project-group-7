package com.rentmate.dto.maintenance;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for updating maintenance request status.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMaintenanceStatusDTO {
    
    private String status;      // SUBMITTED, IN_PROGRESS, COMPLETED, CANCELLED
    private Long assignedToId;  // Optional: assign to a user
    private String notes;       // Optional: notes about the update
}
