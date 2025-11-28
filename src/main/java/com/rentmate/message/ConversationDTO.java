package com.rentmate.message;

import java.time.LocalDateTime;

/**
 * DTO for conversation list view (inbox)
 */
public class ConversationDTO {
    
    private Long partnerId;
    private String partnerName;
    private String partnerEmail;
    private String partnerType;
    private String partnerProfileImageUrl;
    private String lastMessageSubject;
    private String lastMessagePreview;
    private LocalDateTime lastMessageAt;
    private Boolean hasUnread;
    private Integer unreadCount;

    public ConversationDTO() {
    }

    // Getters and Setters
    public Long getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(Long partnerId) {
        this.partnerId = partnerId;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public String getPartnerEmail() {
        return partnerEmail;
    }

    public void setPartnerEmail(String partnerEmail) {
        this.partnerEmail = partnerEmail;
    }

    public String getPartnerType() {
        return partnerType;
    }

    public void setPartnerType(String partnerType) {
        this.partnerType = partnerType;
    }

    public String getPartnerProfileImageUrl() {
        return partnerProfileImageUrl;
    }

    public void setPartnerProfileImageUrl(String partnerProfileImageUrl) {
        this.partnerProfileImageUrl = partnerProfileImageUrl;
    }

    public String getLastMessageSubject() {
        return lastMessageSubject;
    }

    public void setLastMessageSubject(String lastMessageSubject) {
        this.lastMessageSubject = lastMessageSubject;
    }

    public String getLastMessagePreview() {
        return lastMessagePreview;
    }

    public void setLastMessagePreview(String lastMessagePreview) {
        this.lastMessagePreview = lastMessagePreview;
    }

    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(LocalDateTime lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }

    public Boolean getHasUnread() {
        return hasUnread;
    }

    public void setHasUnread(Boolean hasUnread) {
        this.hasUnread = hasUnread;
    }

    public Integer getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(Integer unreadCount) {
        this.unreadCount = unreadCount;
    }
}
