package com.rentmate.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.models.Message;
import com.rentmate.models.MessageNotification;
import com.rentmate.models.MessageNotification.NotificationType;
import com.rentmate.models.User;
import com.rentmate.repositories.MessageNotificationRepository;
import com.rentmate.services.NotificationService;

/**
 * Implementation of NotificationService.
 * Manages in-app and email notifications for messages.
 */
@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {
    
    private final MessageNotificationRepository notificationRepository;
    
    @Autowired
    public NotificationServiceImpl(MessageNotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }
    
    @Override
    public void createNotificationForMessage(Message message, User receiver) {
        // Create in-app notification
        MessageNotification inAppNotification = new MessageNotification(
            receiver, 
            message, 
            NotificationType.IN_APP
        );
        notificationRepository.save(inAppNotification);
        
        // Optional: Create email notification
        // This can be enhanced later with email service
        /*
        MessageNotification emailNotification = new MessageNotification(
            receiver, 
            message, 
            NotificationType.EMAIL
        );
        notificationRepository.save(emailNotification);
        */
    }
    
    @Override
    public List<MessageNotification> getUnsentInAppNotifications(Long userId) {
        return notificationRepository.findByUser_UserIdAndIsSent(userId, false);
    }
    
    @Override
    public void markNotificationAsSent(Long notificationId) {
        MessageNotification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setIsSent(true);
        notificationRepository.save(notification);
    }
    
    @Override
    public long getNotificationCount(Long userId) {
        return notificationRepository.countByUser_UserIdAndIsSent(userId, false);
    }
    
    @Override
    public void sendEmailNotification(MessageNotification notification) {
        // TODO: Implement email sending logic
        // This would integrate with an email service (e.g., SendGrid, AWS SES)
        // For now, just mark as sent
        notification.setIsSent(true);
        notificationRepository.save(notification);
    }
}
