package com.rentmate.dto.admin;

import java.time.LocalDateTime;

/**
 * DTO for activity log entries.
 */
public class ActivityLogDto {

    private Long id;
    private String action;
    private String entityType;
    private Long entityId;
    private String description;
    private Long performedByUserId;
    private String performedByUserName;
    private String performedByUserEmail;
    private LocalDateTime timestamp;
    private String ipAddress;

    public ActivityLogDto() {
    }

    public ActivityLogDto(String action, String entityType, Long entityId, 
                         String description, Long performedByUserId) {
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.description = description;
        this.performedByUserId = performedByUserId;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getPerformedByUserId() {
        return performedByUserId;
    }

    public void setPerformedByUserId(Long performedByUserId) {
        this.performedByUserId = performedByUserId;
    }

    public String getPerformedByUserName() {
        return performedByUserName;
    }

    public void setPerformedByUserName(String performedByUserName) {
        this.performedByUserName = performedByUserName;
    }

    public String getPerformedByUserEmail() {
        return performedByUserEmail;
    }

    public void setPerformedByUserEmail(String performedByUserEmail) {
        this.performedByUserEmail = performedByUserEmail;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}
