package com.rentmate.message;

/**
 * DTO for sending messages from frontend to backend
 * Uses email addresses for user identification
 */
public class SendMessageRequest {
    
    private String receiverEmail;
    private Long propertyId; // Optional - context for the message
    private String subject;
    private String messageBody;

    public SendMessageRequest() {
    }

    public SendMessageRequest(String receiverEmail, String subject, String messageBody) {
        this.receiverEmail = receiverEmail;
        this.subject = subject;
        this.messageBody = messageBody;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public void setReceiverEmail(String receiverEmail) {
        this.receiverEmail = receiverEmail;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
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
}
