package com.rentmate.dto.message;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.rentmate.models.Message;

// Data Transfer Object for returning message data to the frontend.
// This is what the API sends back when you fetch messages - it's the JSON format.
//
// DTOs (Data Transfer Objects) are used because:
// - Entity objects (Message.java) include database annotations we don't want to expose
// - We can include computed fields like senderName (firstName + lastName)
// - We can format data nicely for the frontend
// - We avoid exposing sensitive fields
//
// How messages are converted:
// 1. MessageRepository fetches Message entities from database
// 2. MessageService calls MessageDTO.fromEntity(message) to convert
// 3. Controller returns MessageDTO to frontend as JSON
//
// Contains information about:
// - Sender: ID, name, email, type (TENANT/LANDLORD/PROPERTY_MANAGER)
// - Receiver: Same fields as sender
// - Property: Optional context if message is about a specific listing
// - Message content: subject, body
// - Read status: isRead, readAt timestamp
// - Metadata: sentAt timestamp
//
// The fromEntity() method is a convenience function that converts a Message entity
// to a MessageDTO with all fields properly mapped.
//
// Related files:
// - Message.java (database entity)
// - MessageService.java (uses this DTO)
// - MessageController.java (returns this to frontend)
public class MessageDTO {

    private Long messageId;
    private Long senderId;
    private String senderName;
    private String senderEmail;
    private String senderType;
    private Long receiverId;
    private String receiverName;
    private String receiverEmail;
    private String receiverType;
    private Long propertyId;
    private String propertyName;
    private String subject;
    private String messageBody;
    private Boolean isRead;
    private LocalDateTime readAt;
    private LocalDateTime sentAt;
    private Boolean isResolved;
    private LocalDateTime resolvedAt;
    private List<MessageAttachmentDTO> attachments = new ArrayList<>();

    public MessageDTO() {
    }

    // Convert a Message entity from the database into a MessageDTO for the API response
    public static MessageDTO fromEntity(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setMessageId(message.getMessageId());
        dto.setSenderId(message.getSender().getUserId());
        dto.setSenderName(message.getSender().getFirstName() + " " + message.getSender().getLastName());
        dto.setSenderEmail(message.getSender().getEmail());
        dto.setSenderType(message.getSender().getUserType().name());
        dto.setReceiverId(message.getReceiver().getUserId());
        dto.setReceiverName(message.getReceiver().getFirstName() + " " + message.getReceiver().getLastName());
        dto.setReceiverEmail(message.getReceiver().getEmail());
        dto.setReceiverType(message.getReceiver().getUserType().name());
        if (message.getProperty() != null) {
            dto.setPropertyId(message.getProperty().getPropertyId());
            dto.setPropertyName(message.getProperty().getPropertyName());
        }
        dto.setSubject(message.getSubject());
        dto.setMessageBody(message.getMessageBody());
        dto.setIsRead(message.getIsRead());
        dto.setReadAt(message.getReadAt());
        dto.setSentAt(message.getSentAt());

        // Convert attachments
        if (message.getAttachments() != null && !message.getAttachments().isEmpty()) {
            dto.setAttachments(message.getAttachments().stream()
                    .map(MessageAttachmentDTO::fromEntity)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    // Getters and Setters
    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getSenderType() {
        return senderType;
    }

    public void setSenderType(String senderType) {
        this.senderType = senderType;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public void setReceiverEmail(String receiverEmail) {
        this.receiverEmail = receiverEmail;
    }

    public String getReceiverType() {
        return receiverType;
    }

    public void setReceiverType(String receiverType) {
        this.receiverType = receiverType;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessageBody() {
        return messageBody;
    }

    public void setMessageBody(String messageBody) {
        this.messageBody = messageBody;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public List<MessageAttachmentDTO> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<MessageAttachmentDTO> attachments) {
        this.attachments = attachments;
    }

}
