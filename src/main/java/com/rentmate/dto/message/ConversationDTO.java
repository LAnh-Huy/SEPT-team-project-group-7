package com.rentmate.dto.message;

import java.time.LocalDateTime;

// Data Transfer Object for displaying a conversation in the inbox list.
// This is used to show a preview of each conversation thread without loading all messages.
//
// Think of it like the Gmail inbox view - each row shows:
// - Who you're talking to (partner name, email, type, profile pic)
// - Latest message preview (subject and first few words)
// - When the last message was sent
// - Unread indicator and count
//
// How this is used:
// 1. User opens their inbox
// 2. Frontend calls GET /api/messages/conversations
// 3. MessageService returns a list of ConversationDTO objects
// 4. Frontend displays them as conversation threads
// 5. Clicking one opens the full conversation (MessageDTO list)
//
// Key fields:
// - partnerId/Name/Email: The other person in the conversation
// - partnerType: TENANT, LANDLORD, or PROPERTY_MANAGER
// - partnerProfileImageUrl: Their profile picture
// - lastMessageSubject/Preview: Subject line and snippet of latest message
// - lastMessageAt: Timestamp of most recent message
// - hasUnread: True if there are unread messages in this thread
// - unreadCount: How many messages in this thread are unread
//
// Related files:
// - MessageController.java (GET /api/messages/conversations endpoint)
// - MessageService.java (builds these from Message entities)
// - MessagingCenter component (displays the inbox)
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
