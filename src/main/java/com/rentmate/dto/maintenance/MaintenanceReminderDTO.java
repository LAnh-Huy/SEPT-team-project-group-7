package com.rentmate.dto.maintenance;

import com.rentmate.models.MaintenanceReminder;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for MaintenanceReminder entity (PBI M3).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceReminderDTO {
    
    private Long reminderId;
    private Long createdById;
    private String createdByName;
    private Long requestId;
    private String requestTitle;
    private String title;
    private String message;
    private String reminderDate;
    private Boolean isSent;
    private String sentAt;
    private Boolean isActive;
    private String createdAt;
    
    public static MaintenanceReminderDTO fromEntity(MaintenanceReminder reminder) {
        MaintenanceReminderDTO.MaintenanceReminderDTOBuilder builder = MaintenanceReminderDTO.builder()
                .reminderId(reminder.getReminderId())
                .createdById(reminder.getCreatedBy().getUserId())
                .createdByName(reminder.getCreatedBy().getFirstName() + " " + reminder.getCreatedBy().getLastName())
                .title(reminder.getTitle())
                .message(reminder.getMessage())
                .reminderDate(reminder.getReminderDate() != null ? reminder.getReminderDate().toString() : null)
                .isSent(reminder.getIsSent())
                .sentAt(reminder.getSentAt() != null ? reminder.getSentAt().toString() : null)
                .isActive(reminder.getIsActive())
                .createdAt(reminder.getCreatedAt() != null ? reminder.getCreatedAt().toString() : null);
        
        if (reminder.getMaintenanceRequest() != null) {
            builder.requestId(reminder.getMaintenanceRequest().getRequestId());
            builder.requestTitle(reminder.getMaintenanceRequest().getTitle());
        }
        
        return builder.build();
    }
}
