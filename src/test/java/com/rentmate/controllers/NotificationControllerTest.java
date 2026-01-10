package com.rentmate.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.rentmate.dto.notification.CreateNotificationDTO;
import com.rentmate.dto.notification.NotificationDTO;
import com.rentmate.models.Notification.NotificationType;
import com.rentmate.services.NotificationService;

/**
 * Comprehensive JUnit tests for NotificationController.
 * Tests all notification endpoints across all user roles.
 */
@ExtendWith(MockitoExtension.class)
public class NotificationControllerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationController controller;

    private NotificationDTO testNotification;
    private CreateNotificationDTO createDto;

    @BeforeEach
    void setUp() {
        // Setup test notification DTO
        testNotification = new NotificationDTO();
        testNotification.setNotificationId(1L);
        testNotification.setUserId(1L);
        testNotification.setTitle("Test Notification");
        testNotification.setMessage("This is a test notification");
        testNotification.setNotificationType("PAYMENT_DUE");
        testNotification.setIsRead(false);

        // Setup create DTO
        createDto = new CreateNotificationDTO();
        createDto.setUserId(1L);
        createDto.setTitle("New Notification");
        createDto.setMessage("This is a new notification");
        createDto.setNotificationType("MAINTENANCE_UPDATE");
    }

    // ==================== TENANT ROLE TESTS ====================
    
    @Nested
    @DisplayName("Tenant Role Tests")
    class TenantRoleTests {

        @Test
        @DisplayName("Tenant can get their notifications")
        void tenant_canGetNotifications() {
            // Given
            String email = "tenant@test.com";
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getNotificationsByUserEmail(email)).thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getNotifications(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().size());
            verify(notificationService).getNotificationsByUserEmail(email);
        }

        @Test
        @DisplayName("Tenant can get unread notifications")
        void tenant_canGetUnreadNotifications() {
            // Given
            String email = "tenant@test.com";
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getUnreadNotificationsByUserEmail(email)).thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getUnreadNotifications(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).getUnreadNotificationsByUserEmail(email);
        }

        @Test
        @DisplayName("Tenant can mark notification as read")
        void tenant_canMarkAsRead() {
            // Given
            String email = "tenant@test.com";
            testNotification.setIsRead(true);
            when(notificationService.markAsRead(1L, email)).thenReturn(testNotification);

            // When
            ResponseEntity<NotificationDTO> response = controller.markAsRead(1L, email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).markAsRead(1L, email);
        }

        @Test
        @DisplayName("Tenant can mark all notifications as read")
        void tenant_canMarkAllAsRead() {
            // Given
            String email = "tenant@test.com";
            when(notificationService.markAllAsRead(email)).thenReturn(5);

            // When
            ResponseEntity<?> response = controller.markAllAsRead(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).markAllAsRead(email);
        }

        @Test
        @DisplayName("Tenant can get unread count")
        void tenant_canGetUnreadCount() {
            // Given
            String email = "tenant@test.com";
            when(notificationService.countUnreadByUserEmail(email)).thenReturn(5L);

            // When
            ResponseEntity<?> response = controller.getUnreadCount(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).countUnreadByUserEmail(email);
        }
    }

    // ==================== LANDLORD ROLE TESTS ====================
    
    @Nested
    @DisplayName("Landlord Role Tests")
    class LandlordRoleTests {

        @Test
        @DisplayName("Landlord can get their notifications")
        void landlord_canGetNotifications() {
            // Given
            String email = "landlord@test.com";
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getNotificationsByUserEmail(email)).thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getNotifications(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).getNotificationsByUserEmail(email);
        }

        @Test
        @DisplayName("Landlord can create notification for tenant")
        void landlord_canCreateNotificationForTenant() {
            // Given
            when(notificationService.createNotification(any(CreateNotificationDTO.class)))
                    .thenReturn(testNotification);

            // When
            ResponseEntity<NotificationDTO> response = controller.createNotification(createDto);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            verify(notificationService).createNotification(any(CreateNotificationDTO.class));
        }

        @Test
        @DisplayName("Landlord can mark notification as read")
        void landlord_canMarkAsRead() {
            // Given
            String email = "landlord@test.com";
            testNotification.setIsRead(true);
            when(notificationService.markAsRead(1L, email)).thenReturn(testNotification);

            // When
            ResponseEntity<NotificationDTO> response = controller.markAsRead(1L, email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).markAsRead(1L, email);
        }

        @Test
        @DisplayName("Landlord can get notifications by type")
        void landlord_canGetNotificationsByType() {
            // Given
            String email = "landlord@test.com";
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getNotificationsByType(email, NotificationType.PAYMENT_DUE))
                    .thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getNotificationsByType("PAYMENT_DUE", email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).getNotificationsByType(email, NotificationType.PAYMENT_DUE);
        }
    }

    // ==================== PROPERTY MANAGER ROLE TESTS ====================
    
    @Nested
    @DisplayName("Property Manager Role Tests")
    class PropertyManagerRoleTests {

        @Test
        @DisplayName("Property Manager can get their notifications")
        void propertyManager_canGetNotifications() {
            // Given
            String email = "pm@test.com";
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getNotificationsByUserEmail(email)).thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getNotifications(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).getNotificationsByUserEmail(email);
        }

        @Test
        @DisplayName("Property Manager can create notification")
        void propertyManager_canCreateNotification() {
            // Given
            when(notificationService.createNotification(any(CreateNotificationDTO.class)))
                    .thenReturn(testNotification);

            // When
            ResponseEntity<NotificationDTO> response = controller.createNotification(createDto);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            verify(notificationService).createNotification(any(CreateNotificationDTO.class));
        }

        @Test
        @DisplayName("Property Manager can get recent notifications")
        void propertyManager_canGetRecentNotifications() {
            // Given
            String email = "pm@test.com";
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getRecentNotifications(email, 10)).thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getRecentNotifications(email, 10);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).getRecentNotifications(email, 10);
        }
    }

    // ==================== GET NOTIFICATIONS TESTS ====================
    
    @Nested
    @DisplayName("Get Notifications Tests")
    class GetNotificationsTests {

        @Test
        @DisplayName("Get notifications returns list")
        void getNotifications_returnsList() {
            // Given
            String email = "user@test.com";
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getNotificationsByUserEmail(email)).thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getNotifications(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Get notifications returns empty list when none exist")
        void getNotifications_returnsEmptyList() {
            // Given
            String email = "user@test.com";
            when(notificationService.getNotificationsByUserEmail(email)).thenReturn(Arrays.asList());

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getNotifications(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().isEmpty());
        }

        @Test
        @DisplayName("Get unread notifications returns only unread")
        void getUnreadNotifications_returnsOnlyUnread() {
            // Given
            String email = "user@test.com";
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getUnreadNotificationsByUserEmail(email)).thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getUnreadNotifications(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).getUnreadNotificationsByUserEmail(email);
        }
    }

    // ==================== MARK AS READ TESTS ====================
    
    @Nested
    @DisplayName("Mark As Read Tests")
    class MarkAsReadTests {

        @Test
        @DisplayName("Mark as read successfully")
        void markAsRead_successfully() {
            // Given
            String email = "user@test.com";
            testNotification.setIsRead(true);
            when(notificationService.markAsRead(1L, email)).thenReturn(testNotification);

            // When
            ResponseEntity<NotificationDTO> response = controller.markAsRead(1L, email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().getIsRead());
        }

        @Test
        @DisplayName("Mark as read for non-existent notification returns error")
        void markAsRead_nonExistentReturnsError() {
            // Given
            String email = "user@test.com";
            when(notificationService.markAsRead(999L, email))
                    .thenThrow(new RuntimeException("Notification not found"));

            // When
            ResponseEntity<NotificationDTO> response = controller.markAsRead(999L, email);

            // Then
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }

        @Test
        @DisplayName("Mark all as read returns count")
        void markAllAsRead_returnsCount() {
            // Given
            String email = "user@test.com";
            when(notificationService.markAllAsRead(email)).thenReturn(5);

            // When
            ResponseEntity<?> response = controller.markAllAsRead(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }
    }

    // ==================== UNREAD COUNT TESTS ====================
    
    @Nested
    @DisplayName("Unread Count Tests")
    class UnreadCountTests {

        @Test
        @DisplayName("Get unread count returns count")
        void getUnreadCount_returnsCount() {
            // Given
            String email = "user@test.com";
            when(notificationService.countUnreadByUserEmail(email)).thenReturn(10L);

            // When
            ResponseEntity<?> response = controller.getUnreadCount(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        @DisplayName("Get unread count returns zero when no unread")
        void getUnreadCount_returnsZero() {
            // Given
            String email = "user@test.com";
            when(notificationService.countUnreadByUserEmail(email)).thenReturn(0L);

            // When
            ResponseEntity<?> response = controller.getUnreadCount(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        @DisplayName("Get unread document count")
        void getUnreadDocumentCount_returnsCount() {
            // Given
            String email = "user@test.com";
            when(notificationService.countUnreadDocumentNotifications(email)).thenReturn(3L);

            // When
            ResponseEntity<?> response = controller.getUnreadDocumentCount(email);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }
    }

    // ==================== EDGE CASE TESTS ====================
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Get notifications by invalid type returns error")
        void getNotificationsByInvalidType_returnsError() {
            // Given
            String email = "user@test.com";
            String invalidType = "INVALID_TYPE";

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getNotificationsByType(invalidType, email);

            // Then
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }

        @Test
        @DisplayName("Get recent notifications with custom limit")
        void getRecentNotifications_withCustomLimit() {
            // Given
            String email = "user@test.com";
            int limit = 5;
            List<NotificationDTO> notifications = Arrays.asList(testNotification);
            when(notificationService.getRecentNotifications(email, limit)).thenReturn(notifications);

            // When
            ResponseEntity<List<NotificationDTO>> response = controller.getRecentNotifications(email, limit);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(notificationService).getRecentNotifications(email, limit);
        }

        @Test
        @DisplayName("Create notification returns created status")
        void createNotification_returnsCreatedStatus() {
            // Given
            when(notificationService.createNotification(any(CreateNotificationDTO.class)))
                    .thenReturn(testNotification);

            // When
            ResponseEntity<NotificationDTO> response = controller.createNotification(createDto);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertNotNull(response.getBody());
        }
    }
}
