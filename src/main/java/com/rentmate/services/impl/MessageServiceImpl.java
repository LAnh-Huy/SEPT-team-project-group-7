package com.rentmate.services.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.dto.message.ConversationDTO;
import com.rentmate.dto.message.MessageDTO;
import com.rentmate.dto.message.SendMessageRequest;
import com.rentmate.models.Message;
import com.rentmate.models.Notification.NotificationType;
import com.rentmate.models.Property;
import com.rentmate.models.User;
import com.rentmate.repositories.MessageRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.MessageService;
import com.rentmate.services.NotificationService;

import jakarta.persistence.EntityNotFoundException;

/**
 * =============================================================================
 * MESSAGE SERVICE IMPLEMENTATION
 * =============================================================================
 *
 * Implements messaging operations between tenants, landlords, and property
 * managers. Uses email addresses for user identification.
 *
 * =============================================================================
 */
@Service
@Transactional
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final NotificationService notificationService;

    @Autowired
    public MessageServiceImpl(MessageRepository messageRepository,
            UserRepository userRepository,
            PropertyRepository propertyRepository,
            NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.propertyRepository = propertyRepository;
        this.notificationService = notificationService;
    }

    /**
     * Helper method to find user by email
     */
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found with email: " + email));
    }

    @Override
    public MessageDTO sendMessage(String senderEmail, SendMessageRequest request) {
        User sender = getUserByEmail(senderEmail);
        User receiver = getUserByEmail(request.getReceiverEmail());

        Property property = null;
        if (request.getPropertyId() != null) {
            property = propertyRepository.findById(request.getPropertyId())
                    .orElseThrow(() -> new EntityNotFoundException("Property not found with ID: " + request.getPropertyId()));
        }

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setProperty(property);
        message.setSubject(request.getSubject());
        message.setMessageBody(request.getMessageBody());
        message.setIsRead(false);
        message.setSentAt(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);
        
        // Create notification for the receiver about the new message
        String senderName = sender.getFirstName() + " " + sender.getLastName();
        String notificationTitle = "New message from " + senderName;
        String notificationMessage = request.getSubject() != null && !request.getSubject().isEmpty()
                ? "Subject: " + request.getSubject()
                : request.getMessageBody().length() > 50 
                    ? request.getMessageBody().substring(0, 50) + "..."
                    : request.getMessageBody();
        
        notificationService.createNotification(
                receiver,
                NotificationType.MESSAGE,
                notificationTitle,
                notificationMessage,
                savedMessage.getMessageId(),
                "MESSAGE"
        );
        
        return MessageDTO.fromEntity(savedMessage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getAllMessagesForUser(String email) {
        User user = getUserByEmail(email);
        Long userId = user.getUserId();

        List<Message> received = messageRepository.findByReceiverUserIdOrderBySentAtDesc(userId);
        List<Message> sent = messageRepository.findBySenderUserIdOrderBySentAtDesc(userId);

        Set<Message> allMessages = new TreeSet<>(Comparator.comparing(Message::getSentAt).reversed());
        allMessages.addAll(received);
        allMessages.addAll(sent);

        return allMessages.stream()
                .map(MessageDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getInboxMessages(String email) {
        User user = getUserByEmail(email);
        return messageRepository.findByReceiverUserIdOrderBySentAtDesc(user.getUserId())
                .stream()
                .map(MessageDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getSentMessages(String email) {
        User user = getUserByEmail(email);
        return messageRepository.findBySenderUserIdOrderBySentAtDesc(user.getUserId())
                .stream()
                .map(MessageDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getConversation(String email, String partnerEmail) {
        User user = getUserByEmail(email);
        User partner = getUserByEmail(partnerEmail);
        return messageRepository.findConversationForUser(user.getUserId(), partner.getUserId())
                .stream()
                .map(MessageDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversationDTO> getConversations(String email) {
        User user = getUserByEmail(email);
        Long userId = user.getUserId();

        // Get all conversation partners
        List<User> partners = messageRepository.findConversationPartners(userId);

        List<ConversationDTO> conversations = new ArrayList<>();

        for (User partner : partners) {
            if (partner == null) {
                continue;
            }
            Long partnerId = partner.getUserId();

            // Get the latest message in this conversation
            List<Message> conversationMessages = messageRepository.findConversation(userId, partnerId);
            if (conversationMessages.isEmpty()) {
                continue;
            }

            Message latestMessage = conversationMessages.get(conversationMessages.size() - 1); // Last message (sorted ASC)

            // Count unread messages from this partner
            long unreadCount = conversationMessages.stream()
                    .filter(m -> m.getReceiver().getUserId().equals(userId) && !m.getIsRead())
                    .count();

            ConversationDTO dto = new ConversationDTO();
            dto.setPartnerId(partnerId);
            dto.setPartnerName(partner.getFirstName() + " " + partner.getLastName());
            dto.setPartnerEmail(partner.getEmail());
            dto.setPartnerType(partner.getUserType().name());
            dto.setLastMessageSubject(latestMessage.getSubject());
            dto.setLastMessagePreview(truncateMessage(latestMessage.getMessageBody(), 100));
            dto.setLastMessageAt(latestMessage.getSentAt());
            dto.setUnreadCount((int) unreadCount);
            dto.setHasUnread(unreadCount > 0);

            conversations.add(dto);
        }

        // Sort by last message time (most recent first)
        conversations.sort((a, b) -> b.getLastMessageAt().compareTo(a.getLastMessageAt()));

        return conversations;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getUnreadMessages(String email) {
        User user = getUserByEmail(email);
        return messageRepository.findByReceiverUserIdAndIsReadFalseOrderBySentAtDesc(user.getUserId())
                .stream()
                .map(MessageDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {
        User user = getUserByEmail(email);
        return messageRepository.countByReceiverUserIdAndIsReadFalse(user.getUserId());
    }

    @Override
    public MessageDTO markAsRead(Long messageId, String email) {
        User user = getUserByEmail(email);
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found with ID: " + messageId));

        // Only the receiver can mark a message as read
        if (!message.getReceiver().getUserId().equals(user.getUserId())) {
            throw new IllegalArgumentException("Only the receiver can mark a message as read");
        }

        if (!message.getIsRead()) {
            message.setIsRead(true);
            message.setReadAt(LocalDateTime.now());
            message = messageRepository.save(message);
        }

        return MessageDTO.fromEntity(message);
    }

    @Override
    public int markConversationAsRead(String email, String partnerEmail) {
        User user = getUserByEmail(email);
        User partner = getUserByEmail(partnerEmail);
        Long userId = user.getUserId();

        List<Message> conversationMessages = messageRepository.findConversation(userId, partner.getUserId());

        int count = 0;
        for (Message message : conversationMessages) {
            // Only mark messages as read where current user is the receiver
            if (message.getReceiver().getUserId().equals(userId) && !message.getIsRead()) {
                message.setIsRead(true);
                message.setReadAt(LocalDateTime.now());
                messageRepository.save(message);
                count++;
            }
        }

        return count;
    }

    @Override
    @Transactional(readOnly = true)
    public MessageDTO getMessageById(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found with ID: " + messageId));
        return MessageDTO.fromEntity(message);
    }

    @Override
    public void deleteMessage(Long messageId, String email) {
        User user = getUserByEmail(email);
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found with ID: " + messageId));

        boolean isSender = message.getSender().getUserId().equals(user.getUserId());
        boolean isReceiver = message.getReceiver().getUserId().equals(user.getUserId());

        // Only sender or receiver can delete
        if (!isSender && !isReceiver) {
            throw new IllegalArgumentException("You are not authorized to delete this message");
        }

        // Soft delete based on who is deleting
        if (isSender) {
            message.setDeletedBySender(true);
        }
        if (isReceiver) {
            message.setDeletedByReceiver(true);
        }

        // If both parties have deleted, permanently delete the message and attachments
        if (Boolean.TRUE.equals(message.getDeletedBySender()) && Boolean.TRUE.equals(message.getDeletedByReceiver())) {
            // Attachments will be deleted via cascade (orphanRemoval = true)
            // Also delete the physical files
            if (message.getAttachments() != null && !message.getAttachments().isEmpty()) {
                for (var attachment : message.getAttachments()) {
                    try {
                        java.nio.file.Path filePath = java.nio.file.Paths.get("src/main/resources" + attachment.getFilePath());
                        java.nio.file.Files.deleteIfExists(filePath);
                    } catch (Exception e) {
                        // Log but don't fail the operation
                        System.err.println("Failed to delete attachment file: " + attachment.getFilePath());
                    }
                }
            }
            messageRepository.delete(message);
        } else {
            messageRepository.save(message);
        }
    }

    /**
     * Helper method to truncate message for preview
     */
    private String truncateMessage(String message, int maxLength) {
        if (message == null) {
            return "";
        }
        if (message.length() <= maxLength) {
            return message;
        }
        return message.substring(0, maxLength - 3) + "...";
    }

    @Override
    public MessageDTO markThreadAsResolved(Long messageId, String email) {
        User user = getUserByEmail(email);
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found with ID: " + messageId));

        // Only landlord, property manager, or admin can mark as resolved
        String userType = user.getClass().getSimpleName().toUpperCase();
        if (!userType.equals("LANDLORD") && !userType.equals("PROPERTYMANAGER") && !userType.equals("ADMIN")) {
            throw new IllegalArgumentException("Only landlords, property managers, or admins can mark threads as resolved");
        }

        // Only receiver of the message (landlord/PM) can resolve
        if (!message.getReceiver().getUserId().equals(user.getUserId())
                && !message.getSender().getUserId().equals(user.getUserId())) {
            throw new IllegalArgumentException("You are not authorized to resolve this thread");
        }

        message.setIsRead(true);
        message.setReadAt(LocalDateTime.now());
        Message savedMessage = messageRepository.save(message);

        return MessageDTO.fromEntity(savedMessage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getMessagesWithPagination(String email, int page, int size) {
        User user = getUserByEmail(email);
        Long userId = user.getUserId();

        Pageable pageable = PageRequest.of(page, size);

        // Get paginated messages where user is sender or receiver
        List<Message> messages = messageRepository.findByReceiverUserIdOrSenderUserIdOrderBySentAtAsc(
                userId, userId, pageable);

        return messages.stream()
                .map(MessageDTO::fromEntity)
                .collect(Collectors.toList());
    }
}
