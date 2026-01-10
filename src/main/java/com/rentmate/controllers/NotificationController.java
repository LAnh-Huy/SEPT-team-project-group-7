package com.rentmate.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.dto.notification.CreateNotificationDTO;
import com.rentmate.dto.notification.NotificationDTO;
import com.rentmate.models.Notification.NotificationType;
import com.rentmate.services.NotificationService;

/**
 * REST Controller for notification operations.
 * Provides endpoints for managing user notifications.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * Get all notifications for a user
     * GET /api/notifications?email=user@email.com
     */
    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getNotifications(@RequestParam String email) {
        try {
            List<NotificationDTO> notifications = notificationService.getNotificationsByUserEmail(email);
            return ResponseEntity.ok(notifications);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get unread notifications for a user
     * GET /api/notifications/unread?email=user@email.com
     */
    @GetMapping("/unread")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotifications(@RequestParam String email) {
        try {
            List<NotificationDTO> notifications = notificationService.getUnreadNotificationsByUserEmail(email);
            return ResponseEntity.ok(notifications);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get notifications by type for a user
     * GET /api/notifications/type/{type}?email=user@email.com
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<List<NotificationDTO>> getNotificationsByType(
            @PathVariable String type,
            @RequestParam String email) {
        try {
            NotificationType notificationType = NotificationType.valueOf(type.toUpperCase());
            List<NotificationDTO> notifications = notificationService.getNotificationsByType(email, notificationType);
            return ResponseEntity.ok(notifications);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get count of unread notifications
     * GET /api/notifications/unread/count?email=user@email.com
     */
    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@RequestParam String email) {
        try {
            long count = notificationService.countUnreadByUserEmail(email);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get count of unread document notifications
     * GET /api/notifications/documents/unread/count?email=user@email.com
     */
    @GetMapping("/documents/unread/count")
    public ResponseEntity<Map<String, Long>> getUnreadDocumentCount(@RequestParam String email) {
        try {
            long count = notificationService.countUnreadDocumentNotifications(email);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get recent notifications (limited)
     * GET /api/notifications/recent?email=user@email.com&limit=10
     */
    @GetMapping("/recent")
    public ResponseEntity<List<NotificationDTO>> getRecentNotifications(
            @RequestParam String email,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<NotificationDTO> notifications = notificationService.getRecentNotifications(email, limit);
            return ResponseEntity.ok(notifications);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Mark a notification as read
     * PUT /api/notifications/{id}/read?email=user@email.com
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationDTO> markAsRead(
            @PathVariable("id") Long notificationId,
            @RequestParam String email) {
        try {
            NotificationDTO notification = notificationService.markAsRead(notificationId, email);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Mark all notifications as read for a user
     * PUT /api/notifications/read-all?email=user@email.com
     */
    @PutMapping("/read-all")
    public ResponseEntity<Map<String, Integer>> markAllAsRead(@RequestParam String email) {
        try {
            int count = notificationService.markAllAsRead(email);
            return ResponseEntity.ok(Map.of("markedAsRead", count));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Delete a notification
     * DELETE /api/notifications/{id}?email=user@email.com
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable("id") Long notificationId,
            @RequestParam String email) {
        try {
            notificationService.deleteNotification(notificationId, email);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Create a new notification (admin/system use)
     * POST /api/notifications
     */
    @PostMapping
    public ResponseEntity<NotificationDTO> createNotification(@RequestBody CreateNotificationDTO request) {
        try {
            NotificationDTO notification = notificationService.createNotification(request);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
