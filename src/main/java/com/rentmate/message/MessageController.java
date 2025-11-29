package com.rentmate.message;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =============================================================================
 * MESSAGE CONTROLLER - REST API for messaging between users
 * =============================================================================
 * 
 * Endpoints:
 * - POST   /api/messages              - Send a new message
 * - GET    /api/messages/inbox/{id}   - Get inbox messages for a user
 * - GET    /api/messages/sent/{id}    - Get sent messages for a user
 * - GET    /api/messages/conversations/{id} - Get all conversations for a user
 * - GET    /api/messages/conversation/{userId}/{partnerId} - Get conversation thread
 * - GET    /api/messages/unread/{id}  - Get unread messages
 * - GET    /api/messages/unread/count/{id} - Get unread count
 * - PUT    /api/messages/{id}/read    - Mark message as read
 * - PUT    /api/messages/conversation/{userId}/{partnerId}/read - Mark conversation as read
 * - GET    /api/messages/{id}         - Get single message
 * - DELETE /api/messages/{id}         - Delete a message
 * 
 * =============================================================================
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    @Autowired
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // =========================================================================
    // SEND MESSAGE
    // =========================================================================
    
    /**
     * Send a new message
     * POST /api/messages?senderEmail={senderEmail}
     */
    @PostMapping
    public ResponseEntity<?> sendMessage(
            @RequestParam String senderEmail,
            @RequestBody SendMessageRequest request) {
        try {
            MessageDTO message = messageService.sendMessage(senderEmail, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(message);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to send message: " + e.getMessage()));
        }
    }

    // =========================================================================
    // GET MESSAGES
    // =========================================================================

    /**
     * Get inbox messages for a user
     * GET /api/messages/inbox?email={email}
     */
    @GetMapping("/inbox")
    public ResponseEntity<?> getInboxMessages(@RequestParam String email) {
        try {
            List<MessageDTO> messages = messageService.getInboxMessages(email);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get inbox: " + e.getMessage()));
        }
    }

    /**
     * Get sent messages for a user
     * GET /api/messages/sent?email={email}
     */
    @GetMapping("/sent")
    public ResponseEntity<?> getSentMessages(@RequestParam String email) {
        try {
            List<MessageDTO> messages = messageService.getSentMessages(email);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get sent messages: " + e.getMessage()));
        }
    }

    /**
     * Get all conversations for inbox view
     * GET /api/messages/conversations?email={email}
     */
    @GetMapping("/conversations")
    public ResponseEntity<?> getConversations(@RequestParam String email) {
        try {
            List<ConversationDTO> conversations = messageService.getConversations(email);
            return ResponseEntity.ok(conversations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get conversations: " + e.getMessage()));
        }
    }

    /**
     * Get conversation thread between two users
     * GET /api/messages/conversation?email={email}&partnerEmail={partnerEmail}
     */
    @GetMapping("/conversation")
    public ResponseEntity<?> getConversation(
            @RequestParam String email,
            @RequestParam String partnerEmail) {
        try {
            List<MessageDTO> messages = messageService.getConversation(email, partnerEmail);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get conversation: " + e.getMessage()));
        }
    }

    /**
     * Get all messages for a user (inbox + sent)
     * GET /api/messages/all?email={email}
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAllMessages(@RequestParam String email) {
        try {
            List<MessageDTO> messages = messageService.getAllMessagesForUser(email);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get messages: " + e.getMessage()));
        }
    }

    // =========================================================================
    // UNREAD MESSAGES
    // =========================================================================

    /**
     * Get unread messages for a user
     * GET /api/messages/unread?email={email}
     */
    @GetMapping("/unread")
    public ResponseEntity<?> getUnreadMessages(@RequestParam String email) {
        try {
            List<MessageDTO> messages = messageService.getUnreadMessages(email);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get unread messages: " + e.getMessage()));
        }
    }

    /**
     * Get count of unread messages for a user
     * GET /api/messages/unread/count?email={email}
     */
    @GetMapping("/unread/count")
    public ResponseEntity<?> getUnreadCount(@RequestParam String email) {
        try {
            long count = messageService.getUnreadCount(email);
            Map<String, Long> response = new HashMap<>();
            response.put("unreadCount", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get unread count: " + e.getMessage()));
        }
    }

    // =========================================================================
    // MARK AS READ
    // =========================================================================

    /**
     * Mark a message as read
     * PUT /api/messages/{messageId}/read?email={email}
     */
    @PutMapping("/{messageId}/read")
    public ResponseEntity<?> markAsRead(
            @PathVariable Long messageId,
            @RequestParam String email) {
        try {
            MessageDTO message = messageService.markAsRead(messageId, email);
            return ResponseEntity.ok(message);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to mark as read: " + e.getMessage()));
        }
    }

    /**
     * Mark all messages in a conversation as read
     * PUT /api/messages/conversation/read?email={email}&partnerEmail={partnerEmail}
     */
    @PutMapping("/conversation/read")
    public ResponseEntity<?> markConversationAsRead(
            @RequestParam String email,
            @RequestParam String partnerEmail) {
        try {
            int count = messageService.markConversationAsRead(email, partnerEmail);
            Map<String, Object> response = new HashMap<>();
            response.put("markedAsRead", count);
            response.put("message", count + " messages marked as read");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to mark conversation as read: " + e.getMessage()));
        }
    }

    // =========================================================================
    // SINGLE MESSAGE OPERATIONS
    // =========================================================================

    /**
     * Get a single message by ID
     * GET /api/messages/{messageId}
     */
    @GetMapping("/{messageId}")
    public ResponseEntity<?> getMessage(@PathVariable Long messageId) {
        try {
            MessageDTO message = messageService.getMessageById(messageId);
            return ResponseEntity.ok(message);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get message: " + e.getMessage()));
        }
    }

    /**
     * Delete a message
     * DELETE /api/messages/{messageId}?email={email}
     */
    @DeleteMapping("/{messageId}")
    public ResponseEntity<?> deleteMessage(
            @PathVariable Long messageId,
            @RequestParam String email) {
        try {
            messageService.deleteMessage(messageId, email);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Message deleted successfully");
            return ResponseEntity.ok(response);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to delete message: " + e.getMessage()));
        }
    }

    // =========================================================================
    // THREAD RESOLUTION
    // =========================================================================

    /**
     * Mark a thread as resolved (landlord/property manager only)
     * PUT /api/messages/{messageId}/resolve?email={email}
     */
    @PutMapping("/{messageId}/resolve")
    public ResponseEntity<?> markThreadAsResolved(
            @PathVariable Long messageId,
            @RequestParam String email) {
        try {
            MessageDTO message = messageService.markThreadAsResolved(messageId, email);
            return ResponseEntity.ok(message);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to resolve thread: " + e.getMessage()));
        }
    }

    // =========================================================================
    // PAGINATION / LAZY LOADING
    // =========================================================================

    /**
     * Get messages with pagination for lazy loading
     * GET /api/messages/paginated?email={email}&page={page}&size={size}
     */
    @GetMapping("/paginated")
    public ResponseEntity<?> getMessagesWithPagination(
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            List<MessageDTO> messages = messageService.getMessagesWithPagination(email, page, size);
            return ResponseEntity.ok(messages);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get messages: " + e.getMessage()));
        }
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    private Map<String, String> errorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }
}
