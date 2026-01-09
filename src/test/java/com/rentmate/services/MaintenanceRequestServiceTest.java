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

import com.rentmate.dto.maintenance.CreateMaintenanceRequestDTO;
import com.rentmate.dto.maintenance.MaintenanceRequestDTO;
import com.rentmate.dto.maintenance.UpdateMaintenanceStatusDTO;
import com.rentmate.enums.AttentionLevel;
import com.rentmate.enums.MaintenanceCategory;
import com.rentmate.enums.ProgressStatus;
import com.rentmate.models.MaintenanceRequest;
import com.rentmate.models.Property;
import com.rentmate.models.User;
import com.rentmate.repositories.MaintenanceRequestRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.impl.MaintenanceRequestServiceImpl;

/**
 * =============================================================================
 * MAINTENANCE REQUEST SERVICE UNIT TESTS
 * =============================================================================
 * 
 * Comprehensive tests for MaintenanceRequestService covering all roles:
 * - Tenant: Create maintenance requests, view their requests
 * - Landlord: View all requests, update status, assign to property manager
 * - Property Manager: View assigned requests, update status
 * 
 * PBIs Covered:
 * - M1: Tenant submit maintenance request
 * - M2: Landlord/PM view maintenance requests
 * - M3: Landlord/PM update maintenance status
 * - M4: Tenant view maintenance request status
 * - M5: High priority maintenance alerts
 * =============================================================================
 */
@ExtendWith(MockitoExtension.class)
class MaintenanceRequestServiceTest {

    @Mock
    private MaintenanceRequestRepository maintenanceRequestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private MaintenanceRequestServiceImpl maintenanceRequestService;

    private User testTenant;
    private User testLandlord;
    private User testPropertyManager;
    private Property testProperty;
    private MaintenanceRequest testRequest;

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

        // Set up test property
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setLandlordId(2L);
        testProperty.setPropertyName("Test Property");
        testProperty.setPropertyManagerId(3L);

        // Set up test maintenance request
        testRequest = new MaintenanceRequest();
        testRequest.setRequestId(1L);
        testRequest.setTenant(testTenant);
        testRequest.setLandlord(testLandlord);
        testRequest.setProperty(testProperty);
        testRequest.setTitle("Broken AC");
        testRequest.setDescription("Air conditioning not working");
        testRequest.setStatus(ProgressStatus.SUBMITTED);
        testRequest.setPriority(AttentionLevel.HIGH);
        testRequest.setCategory(MaintenanceCategory.HVAC);
        testRequest.setCreatedAt(LocalDateTime.now());
    }

    // =========================================================================
    // TENANT - CREATE MAINTENANCE REQUEST TESTS (PBI M1)
    // =========================================================================
    @Nested
    @DisplayName("Tenant - Create Maintenance Request Tests (PBI M1)")
    class TenantCreateRequestTests {

        @Test
        @DisplayName("Tenant should successfully create maintenance request")
        void testCreateRequest_Success() {
            // Arrange
            CreateMaintenanceRequestDTO dto = new CreateMaintenanceRequestDTO();
            dto.setPropertyId(1L);
            dto.setTitle("Broken AC");
            dto.setDescription("Air conditioning not working");
            dto.setPriority("HIGH");
            dto.setCategory("HVAC");

            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.save(any(MaintenanceRequest.class))).thenReturn(testRequest);
            doNothing().when(notificationService).notifyNewMaintenanceRequest(anyLong());

            // Act
            MaintenanceRequestDTO result = maintenanceRequestService.createRequest("tenant@test.com", dto);

            // Assert
            assertNotNull(result);
            assertEquals("Broken AC", result.getTitle());
            verify(maintenanceRequestRepository).save(any(MaintenanceRequest.class));
            verify(notificationService).notifyNewMaintenanceRequest(anyLong());
        }

        @Test
        @DisplayName("Tenant should throw exception when tenant not found")
        void testCreateRequest_TenantNotFound() {
            // Arrange
            CreateMaintenanceRequestDTO dto = new CreateMaintenanceRequestDTO();
            dto.setPropertyId(1L);
            dto.setTitle("Test");

            when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, 
                () -> maintenanceRequestService.createRequest("unknown@test.com", dto));
        }

        @Test
        @DisplayName("Tenant should throw exception when property not found")
        void testCreateRequest_PropertyNotFound() {
            // Arrange
            CreateMaintenanceRequestDTO dto = new CreateMaintenanceRequestDTO();
            dto.setPropertyId(999L);
            dto.setTitle("Test");

            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(propertyRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, 
                () -> maintenanceRequestService.createRequest("tenant@test.com", dto));
        }

        @Test
        @DisplayName("Tenant should create request with default priority when not specified")
        void testCreateRequest_DefaultPriority() {
            // Arrange
            CreateMaintenanceRequestDTO dto = new CreateMaintenanceRequestDTO();
            dto.setPropertyId(1L);
            dto.setTitle("Minor Issue");
            dto.setDescription("Small problem");
            // No priority set - should default to MEDIUM

            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.save(any(MaintenanceRequest.class))).thenAnswer(invocation -> {
                MaintenanceRequest saved = invocation.getArgument(0);
                saved.setRequestId(1L);
                return saved;
            });
            doNothing().when(notificationService).notifyNewMaintenanceRequest(anyLong());

            // Act
            MaintenanceRequestDTO result = maintenanceRequestService.createRequest("tenant@test.com", dto);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Tenant should create request with all categories")
        void testCreateRequest_AllCategories() {
            // Test for each category
            String[] categories = {"PLUMBING", "ELECTRICAL", "HVAC", "APPLIANCE", "STRUCTURAL", "PEST_CONTROL", "OTHER"};
            
            for (String category : categories) {
                CreateMaintenanceRequestDTO dto = new CreateMaintenanceRequestDTO();
                dto.setPropertyId(1L);
                dto.setTitle("Test " + category);
                dto.setCategory(category);

                when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
                when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
                when(userRepository.findById(2L)).thenReturn(Optional.of(testLandlord));
                when(maintenanceRequestRepository.save(any(MaintenanceRequest.class))).thenReturn(testRequest);
                doNothing().when(notificationService).notifyNewMaintenanceRequest(anyLong());

                // Act
                MaintenanceRequestDTO result = maintenanceRequestService.createRequest("tenant@test.com", dto);

                // Assert
                assertNotNull(result);
            }
        }
    }

    // =========================================================================
    // TENANT - VIEW THEIR REQUESTS TESTS (PBI M4)
    // =========================================================================
    @Nested
    @DisplayName("Tenant - View Their Requests Tests (PBI M4)")
    class TenantViewRequestsTests {

        @Test
        @DisplayName("Tenant should view all their maintenance requests")
        void testGetRequestsByTenantEmail_Success() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(maintenanceRequestRepository.findByTenantUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(Arrays.asList(testRequest));

            // Act
            List<MaintenanceRequestDTO> result = maintenanceRequestService.getRequestsByTenantEmail("tenant@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Broken AC", result.get(0).getTitle());
        }

        @Test
        @DisplayName("Tenant should see empty list when no requests")
        void testGetRequestsByTenantEmail_Empty() {
            // Arrange
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(maintenanceRequestRepository.findByTenantUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(Arrays.asList());

            // Act
            List<MaintenanceRequestDTO> result = maintenanceRequestService.getRequestsByTenantEmail("tenant@test.com");

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Tenant should throw exception for unknown email")
        void testGetRequestsByTenantEmail_NotFound() {
            // Arrange
            when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, 
                () -> maintenanceRequestService.getRequestsByTenantEmail("unknown@test.com"));
        }

        @Test
        @DisplayName("Tenant should view request by ID")
        void testGetRequestById_Success() {
            // Arrange
            when(maintenanceRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));

            // Act
            MaintenanceRequestDTO result = maintenanceRequestService.getRequestById(1L);

            // Assert
            assertNotNull(result);
            assertEquals(1L, result.getRequestId());
            assertEquals("Broken AC", result.getTitle());
        }

        @Test
        @DisplayName("Tenant should throw exception for unknown request ID")
        void testGetRequestById_NotFound() {
            // Arrange
            when(maintenanceRequestRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, 
                () -> maintenanceRequestService.getRequestById(999L));
        }
    }

    // =========================================================================
    // LANDLORD - VIEW ALL REQUESTS TESTS (PBI M2)
    // =========================================================================
    @Nested
    @DisplayName("Landlord - View All Requests Tests (PBI M2)")
    class LandlordViewRequestsTests {

        @Test
        @DisplayName("Landlord should view all requests for their properties")
        void testGetRequestsByLandlordEmail_Success() {
            // Arrange
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.findByLandlordUserIdOrderByCreatedAtDesc(2L))
                .thenReturn(Arrays.asList(testRequest));

            // Act
            List<MaintenanceRequestDTO> result = maintenanceRequestService.getRequestsByLandlordEmail("landlord@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Landlord should see empty list when no requests")
        void testGetRequestsByLandlordEmail_Empty() {
            // Arrange
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.findByLandlordUserIdOrderByCreatedAtDesc(2L))
                .thenReturn(Arrays.asList());

            // Act
            List<MaintenanceRequestDTO> result = maintenanceRequestService.getRequestsByLandlordEmail("landlord@test.com");

            // Assert
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Landlord should view requests by property ID")
        void testGetRequestsByPropertyId_Success() {
            // Arrange
            when(maintenanceRequestRepository.findByPropertyPropertyIdOrderByCreatedAtDesc(1L))
                .thenReturn(Arrays.asList(testRequest));

            // Act
            List<MaintenanceRequestDTO> result = maintenanceRequestService.getRequestsByPropertyId(1L);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Landlord should count pending requests")
        void testCountPendingForLandlord() {
            // Arrange
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.countPendingByLandlordId(2L)).thenReturn(5L);

            // Act
            long count = maintenanceRequestService.countPendingForLandlord("landlord@test.com");

            // Assert
            assertEquals(5L, count);
        }

        @Test
        @DisplayName("Landlord should get high priority requests")
        void testGetHighPriorityForLandlord() {
            // Arrange
            testRequest.setPriority(AttentionLevel.HIGH);
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.findHighPriorityByLandlordId(2L))
                .thenReturn(Arrays.asList(testRequest));

            // Act
            List<MaintenanceRequestDTO> result = maintenanceRequestService.getHighPriorityForLandlord("landlord@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    // =========================================================================
    // LANDLORD - UPDATE STATUS TESTS (PBI M3)
    // =========================================================================
    @Nested
    @DisplayName("Landlord - Update Status Tests (PBI M3)")
    class LandlordUpdateStatusTests {

        @Test
        @DisplayName("Landlord should update request status to IN_PROGRESS")
        void testUpdateRequestStatus_ToInProgress() {
            // Arrange
            UpdateMaintenanceStatusDTO update = new UpdateMaintenanceStatusDTO();
            update.setStatus("IN_PROGRESS");

            when(maintenanceRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.save(any(MaintenanceRequest.class))).thenReturn(testRequest);
            doNothing().when(notificationService).notifyMaintenanceStatusChange(anyLong(), anyString(), anyString());

            // Act
            MaintenanceRequestDTO result = maintenanceRequestService.updateRequestStatus(1L, "landlord@test.com", update);

            // Assert
            assertNotNull(result);
            verify(notificationService).notifyMaintenanceStatusChange(eq(1L), eq("SUBMITTED"), eq("IN_PROGRESS"));
        }

        @Test
        @DisplayName("Landlord should update request status to COMPLETED")
        void testUpdateRequestStatus_ToCompleted() {
            // Arrange
            testRequest.setStatus(ProgressStatus.IN_PROGRESS);
            UpdateMaintenanceStatusDTO update = new UpdateMaintenanceStatusDTO();
            update.setStatus("COMPLETED");

            when(maintenanceRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.save(any(MaintenanceRequest.class))).thenReturn(testRequest);
            doNothing().when(notificationService).notifyMaintenanceStatusChange(anyLong(), anyString(), anyString());

            // Act
            MaintenanceRequestDTO result = maintenanceRequestService.updateRequestStatus(1L, "landlord@test.com", update);

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Landlord should throw exception when not authorized")
        void testUpdateRequestStatus_NotAuthorized() {
            // Arrange
            User otherLandlord = new User();
            otherLandlord.setUserId(99L);
            otherLandlord.setEmail("other@test.com");
            otherLandlord.setUserType(User.UserType.LANDLORD);

            UpdateMaintenanceStatusDTO update = new UpdateMaintenanceStatusDTO();
            update.setStatus("IN_PROGRESS");

            when(maintenanceRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
            when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(otherLandlord));

            // Act & Assert
            assertThrows(RuntimeException.class, 
                () -> maintenanceRequestService.updateRequestStatus(1L, "other@test.com", update));
        }
    }

    // =========================================================================
    // PROPERTY MANAGER - VIEW ASSIGNED REQUESTS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Property Manager - View Assigned Requests Tests")
    class PropertyManagerViewRequestsTests {

        @Test
        @DisplayName("Property Manager should view all assigned requests")
        void testGetRequestsByAssigneeEmail() {
            // Arrange
            testRequest.setAssignedTo(testPropertyManager);
            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(maintenanceRequestRepository.findByAssignedToUserIdOrderByCreatedAtDesc(3L))
                .thenReturn(Arrays.asList(testRequest));

            // Act
            List<MaintenanceRequestDTO> result = maintenanceRequestService.getRequestsByAssigneeEmail("manager@test.com");

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Property Manager should count pending assigned requests")
        void testCountPendingForAssignee() {
            // Arrange
            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(maintenanceRequestRepository.countPendingByAssignedToId(3L)).thenReturn(3L);

            // Act
            long count = maintenanceRequestService.countPendingForAssignee("manager@test.com");

            // Assert
            assertEquals(3L, count);
        }

        @Test
        @DisplayName("Property Manager should count in-progress assigned requests")
        void testCountInProgressForAssignee() {
            // Arrange
            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(maintenanceRequestRepository.countInProgressByAssignedToId(3L)).thenReturn(2L);

            // Act
            long count = maintenanceRequestService.countInProgressForAssignee("manager@test.com");

            // Assert
            assertEquals(2L, count);
        }

        @Test
        @DisplayName("Property Manager should view all requests (admin view)")
        void testGetAllRequests() {
            // Arrange
            when(maintenanceRequestRepository.findAllOrderByPriorityAndDate())
                .thenReturn(Arrays.asList(testRequest));

            // Act
            List<MaintenanceRequestDTO> result = maintenanceRequestService.getAllRequests();

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    // =========================================================================
    // PROPERTY MANAGER - UPDATE STATUS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Property Manager - Update Status Tests")
    class PropertyManagerUpdateStatusTests {

        @Test
        @DisplayName("Property Manager should update request status")
        void testPropertyManagerUpdateStatus() {
            // Arrange
            UpdateMaintenanceStatusDTO update = new UpdateMaintenanceStatusDTO();
            update.setStatus("IN_PROGRESS");

            when(maintenanceRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
            when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(testPropertyManager));
            when(maintenanceRequestRepository.save(any(MaintenanceRequest.class))).thenReturn(testRequest);
            doNothing().when(notificationService).notifyMaintenanceStatusChange(anyLong(), anyString(), anyString());

            // Act
            MaintenanceRequestDTO result = maintenanceRequestService.updateRequestStatus(1L, "manager@test.com", update);

            // Assert
            assertNotNull(result);
        }
    }

    // =========================================================================
    // ADDITIONAL OPERATIONS TESTS
    // =========================================================================
    @Nested
    @DisplayName("Additional Operations Tests")
    class AdditionalOperationsTests {

        @Test
        @DisplayName("Should add notes to maintenance request")
        void testAddNotes() {
            // Arrange
            when(maintenanceRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
            when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
            when(maintenanceRequestRepository.save(any(MaintenanceRequest.class))).thenReturn(testRequest);

            // Act
            MaintenanceRequestDTO result = maintenanceRequestService.addNotes(1L, "landlord@test.com", "Technician scheduled for tomorrow");

            // Assert
            assertNotNull(result);
        }

        @Test
        @DisplayName("Should cancel maintenance request")
        void testCancelRequest() {
            // Arrange
            when(maintenanceRequestRepository.findById(1L)).thenReturn(Optional.of(testRequest));
            when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
            when(maintenanceRequestRepository.save(any(MaintenanceRequest.class))).thenReturn(testRequest);

            // Act
            MaintenanceRequestDTO result = maintenanceRequestService.cancelRequest(1L, "tenant@test.com");

            // Assert
            assertNotNull(result);
        }
    }
}
