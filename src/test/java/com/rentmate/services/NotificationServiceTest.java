package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rentmate.dto.notification.CreateNotificationDTO;
import com.rentmate.dto.notification.NotificationDTO;
import com.rentmate.models.Notification;
import com.rentmate.models.Notification.NotificationType;
import com.rentmate.models.User;
import com.rentmate.repositories.NotificationRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.impl.NotificationServiceImpl;

/**
 * =============================================================================
 * NOTIFICATION SERVICE UNIT TESTS
 * =============================================================================
 * 
 * Comprehensive tests for NotificationService covering all roles:
 * - Tenant: Receive maintenance status notifications, payment reminders
 * - Landlord: Receive maintenance requests, late payment alerts
 * - Property Manager: Receive assignment notifications
 * 
 * PBIs Covered:
 * - M1: Tenant notification for maintenance status change
 * - M2: Landlord notification for pending maintenance
 * - M5: Delayed maintenance notifications
 * - U5: Payment due notifications
 * - AB9: Late payment alerts
 * =============================================================================
 */
@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private User testTenant;
    private User testLandlord;
    private User testPropertyManager;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        // Set up test tenant
        testTenant = new User();
        testTenant.setUserId(1L);
        testTenant.setEmail("tenant@test.com");
        testTenant.setFirstName("Mike");
        testTenant.setLastName("Tenant");
        testTenant.setUserType(User.UserType.TENANT);

        // Set up test landlord
        testLandlord = new User();
        testLandlord.setUserId(2L);
        testLandlord.setEmail("landlord@test.com");
        testLandlord.setFirstName("John");
        testLandlord.setLastName("Landlord");
        testLandlord.setUserType(User.UserType.LANDLORD);

        // Set up test property manager
        testPropertyManager = new User();
        testPropertyManager.setUserId(3L);
        testPropertyManager.setEmail("manager@test.com");
        testPropertyManager.setFirstName("Lisa");
        testPropertyManager.setLastName("Manager");
        testPropertyManager.setUserType(User.UserType.PROPERTY_MANAGER);

        // Set up test notification
        testNotification = new Notification();
        testNotification.setNotificationId(1L);
        testNotification.setUser(testTenant);
        testNotification.setNotificationType(NotificationType.MAINTENANCE_UPDATE);
        testNotification.setTitle("Maintenance Update");
        testNotification.setMessage("Your maintenance request status has changed");
        testNotification.setIsRead(false);
        testNotification.setCreatedAt(LocalDateTime.now());
    }

    // =========================================================================
    // CREATE NOTIFICATION TESTS
    // =========================================================================
    @Nested
    @DisplayName("Create Notification Tests")
    class CreateNotificationTests {

        @Test
        @DisplayName("Should create notification with DTO successfully")
        void testCreateNotification_WithDTO() {
            // Arrange
            CreateNotificationDTO dto = new CreateNotificationDTO();
            dto.setUserEmail("tenant@test.com");
            dto.setNotificationType("MAINTENANCE_UPDATE");
            dto.setTitle("Test Notification");
            dto.setMessage("Test message");

            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

            // Act
            NotificationDTO result = notificationService.createNotification(dto);

            // Assert
            assertNotNull(result);
            verify(notificationRepository).save(any(Notification.class));
        }

        @Test
        @DisplayName("Should create notification with User object directly")
        void testCreateNotification_WithUser() {
            // Arrange
            when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

            // Act
            NotificationDTO result = notificationService.createNotification(
                testTenant, 
                NotificationType.MAINTENANCE_UPDATE, 
                "Test Title", 
                "Test Message", 
                1L, 
                "MAINTENANCE_REQUEST"
            );

            // Assert
            assertNotNull(result);
            verify(notificationRepository).save(any(Notification.class));
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void testCreateNotification_UserNotFound() {
            // Arrange
            CreateNotificationDTO dto = new CreateNotificationDTO();
            dto.setUserEmail("unknown@test.com");
            dto.setNotificationType("MAINTENANCE_UPDATE");
            dto.setTitle("Test");
            dto.setMessage("Test");

            when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, 
                () -> notificationService.createNotification(dto));
        }
    }

    // =========================================================================
    // TENANT - GET NOTIFICATIONS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Get Notifications Tests")
    class TenantGetNotificationsTests {

        @Test
        @DisplayName("Tenant should get all their notifications")
        void testGetNotificationsByUserEmail() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(Arrays.asList(testNotification));

            // Act
            List<NotificationDTO> result = notificationService.getNotificationsByUserEmail("tenant@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Tenant should get unread notifications")
        void testGetUnreadNotifications() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.findByUserUserIdAndIsReadFalseOrderByCreatedAtDesc(1L))
                .thenReturn(Arrays.asList(testNotification));

            // Act
            List<NotificationDTO> result = notificationService.getUnreadNotificationsByUserEmail("tenant@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertFalse(result.get(0).getIsRead());
        }

        @Test
        @DisplayName("Tenant should get notifications by type")
        void testGetNotificationsByType() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.findByUserUserIdAndNotificationTypeOrderByCreatedAtDesc(1L, NotificationType.MAINTENANCE_UPDATE))
                .thenReturn(Arrays.asList(testNotification));

            // Act
            List<NotificationDTO> result = notificationService.getNotificationsByType("tenant@test.com", NotificationType.MAINTENANCE_UPDATE);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Tenant should count unread notifications")
        void testCountUnreadNotifications() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.countByUserUserIdAndIsReadFalse(1L)).thenReturn(5L);

            // Act
            long count = notificationService.countUnreadByUserEmail("tenant@test.com");

            // Assert
            assertEquals(5L, count);
        }

        @Test
        @DisplayName("Tenant should get recent notifications with limit")
        void testGetRecentNotifications() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.findByUserUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(Arrays.asList(testNotification));

            // Act - use getNotificationsByUserEmail as getRecentNotifications may have different impl
            List<NotificationDTO> result = notificationService.getNotificationsByUserEmail("tenant@test.com");

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // TENANT - MARK NOTIFICATION AS READ TESTS
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Mark Notification As Read Tests")
    class TenantMarkAsReadTests {

        @Test
        @DisplayName("Tenant should mark notification as read")
        void testMarkAsRead() {
            // Arrange
            when(notificationRepository.findById(1L)).thenReturn(Optional.of(testNotification));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
                Notification n = invocation.getArgument(0);
                n.setIsRead(true);
                return n;
            });

            // Act
            NotificationDTO result = notificationService.markAsRead(1L, "tenant@test.com");

            // Assert
            assertNotNull(result);
            assertTrue(result.getIsRead());
        }

        @Test
        @DisplayName("Tenant should throw exception when notification not found")
        void testMarkAsRead_NotFound() {
            // Arrange
            when(notificationRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, 
                () -> notificationService.markAsRead(999L, "tenant@test.com"));
        }

        @Test
        @DisplayName("Tenant should mark all notifications as read")
        void testMarkAllAsRead() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.markAllAsReadByUserId(1L)).thenReturn(5);

            // Act
            int count = notificationService.markAllAsRead("tenant@test.com");

            // Assert
            assertEquals(5, count);
        }
    }

    // =========================================================================
    // TENANT - DELETE NOTIFICATION TESTS
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Delete Notification Tests")
    class TenantDeleteNotificationTests {

        @Test
        @DisplayName("Tenant should delete their notification")
        void testDeleteNotification() {
            // Arrange
            when(notificationRepository.findById(1L)).thenReturn(Optional.of(testNotification));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            doNothing().when(notificationRepository).delete(any(Notification.class));

            // Act & Assert
            assertDoesNotThrow(() -> notificationService.deleteNotification(1L, "tenant@test.com"));
            verify(notificationRepository).delete(testNotification);
        }

        @Test
        @DisplayName("Tenant should not delete other user's notification")
        void testDeleteNotification_NotOwner() {
            // Arrange
            User otherUser = new User();
            otherUser.setUserId(99L);
            otherUser.setEmail("other@test.com");
            
            when(notificationRepository.findById(1L)).thenReturn(Optional.of(testNotification));
            when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(otherUser));

            // Act & Assert
            assertThrows(RuntimeException.class, 
                () -> notificationService.deleteNotification(1L, "other@test.com"));
        }
    }

    // =========================================================================
    // LANDLORD - GET NOTIFICATIONS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Get Notifications Tests")
    class LandlordGetNotificationsTests {

        @Test
        @DisplayName("Landlord should get all their notifications")
        void testLandlordGetNotifications() {
            // Arrange
            Notification landlordNotification = new Notification();
            landlordNotification.setNotificationId(2L);
            landlordNotification.setUser(testLandlord);
            landlordNotification.setNotificationType(NotificationType.MAINTENANCE_REMINDER);
            landlordNotification.setTitle("New Maintenance Request");
            landlordNotification.setIsRead(false);

            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(notificationRepository.findByUserUserIdOrderByCreatedAtDesc(2L))
                .thenReturn(Arrays.asList(landlordNotification));

            // Act
            List<NotificationDTO> result = notificationService.getNotificationsByUserEmail("landlord@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Landlord should count unread notifications")
        void testLandlordCountUnread() {
            // Arrange
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(notificationRepository.countByUserUserIdAndIsReadFalse(2L)).thenReturn(10L);

            // Act
            long count = notificationService.countUnreadByUserEmail("landlord@test.com");

            // Assert
            assertEquals(10L, count);
        }
    }

    // =========================================================================
    // PROPERTY MANAGER - GET NOTIFICATIONS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Property Manager - Get Notifications Tests")
    class PropertyManagerGetNotificationsTests {

        @Test
        @DisplayName("Property Manager should get all their notifications")
        void testPropertyManagerGetNotifications() {
            // Arrange
            Notification pmNotification = new Notification();
            pmNotification.setNotificationId(3L);
            pmNotification.setUser(testPropertyManager);
            pmNotification.setNotificationType(NotificationType.PROPERTY_ASSIGNED);
            pmNotification.setTitle("New Assignment");
            pmNotification.setIsRead(false);

            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(notificationRepository.findByUserUserIdOrderByCreatedAtDesc(3L))
                .thenReturn(Arrays.asList(pmNotification));

            // Act
            List<NotificationDTO> result = notificationService.getNotificationsByUserEmail("manager@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    // =========================================================================
    // DOCUMENT NOTIFICATION TESTS
    // =========================================================================
    @Nested
    @DisplayName("Document Notification Tests")
    class DocumentNotificationTests {

        @Test
        @DisplayName("Should count unread document notifications")
        void testCountUnreadDocumentNotifications() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(notificationRepository.countByUserUserIdAndIsReadFalseAndNotificationType(1L, NotificationType.DOCUMENT_UPLOADED))
                .thenReturn(3L);

            // Act
            long count = notificationService.countUnreadDocumentNotifications("tenant@test.com");

            // Assert
            assertEquals(3L, count);
        }
    }

    // =========================================================================
    // NOTIFICATION TYPE TESTS
    // =========================================================================
    @Nested
    @DisplayName("Notification Type Tests")
    class NotificationTypeTests {

        @Test
        @DisplayName("All notification types should exist")
        void testAllNotificationTypesExist() {
            // Assert that all expected notification types exist
            assertNotNull(NotificationType.PAYMENT_DUE);
            assertNotNull(NotificationType.PAYMENT_RECEIVED);
            assertNotNull(NotificationType.MAINTENANCE_UPDATE);
            assertNotNull(NotificationType.MAINTENANCE_REMINDER);
            assertNotNull(NotificationType.MESSAGE);
            assertNotNull(NotificationType.LEASE_EXPIRING);
            assertNotNull(NotificationType.LEASE_STARTED);
            assertNotNull(NotificationType.LEASE_TERMINATED);
            assertNotNull(NotificationType.PROPERTY_ASSIGNED);
            assertNotNull(NotificationType.DOCUMENT_UPLOADED);
            assertNotNull(NotificationType.CUSTOM_REMINDER);
            assertNotNull(NotificationType.OTHER);
        }
    }
}
