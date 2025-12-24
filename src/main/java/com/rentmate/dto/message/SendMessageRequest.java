package com.rentmate.dto.message;

// Data Transfer Object for sending a new message from the frontend.
// This is the JSON format the frontend sends when creating a message.
//
// How sending messages works:
// 1. User fills out message form in frontend
// 2. Frontend sends POST /api/messages/send with this JSON structure
// 3. Backend receives it as a SendMessageRequest object
// 4. MessageService validates receiver exists and creates the Message entity
// 5. Message is saved to database
//
// Why use emails instead of IDs:
// - Frontend doesn't always have user IDs readily available
// - Email is the natural identifier users know
// - Backend looks up the user by email to get the ID
//
// Fields:
// - receiverEmail: Who to send the message to
// - propertyId: Optional - links message to a specific property listing
// - subject: Message title/topic
// - messageBody: The actual message content
//
// The sender is automatically determined from the logged-in user (SecurityContext),
// so we don't need a senderEmail field.
//
// Related files:
// - MessageController.java (POST /api/messages/send endpoint)
// - MessageService.java (processes this request)
// - Message.java (database entity created from this)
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
