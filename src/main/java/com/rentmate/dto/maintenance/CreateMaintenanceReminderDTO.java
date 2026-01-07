package com.rentmate.dto.maintenance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a custom maintenance reminder (PBI M3).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMaintenanceReminderDTO {
    
    private Long requestId;  // Optional - link to maintenance request
    private String title;
    private String message;
    private String reminderDate;  // ISO date-time string
}
