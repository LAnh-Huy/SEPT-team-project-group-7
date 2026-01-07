package com.rentmate.dto.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new notification.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateNotificationDTO {
    
    private Long userId;
    private String userEmail;
    private String notificationType;
    private String title;
    private String message;
    private Long relatedId;
    private String relatedType;
}
