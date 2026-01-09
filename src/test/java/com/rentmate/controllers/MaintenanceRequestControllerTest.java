package com.rentmate.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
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

import com.rentmate.dto.maintenance.CreateMaintenanceRequestDTO;
import com.rentmate.dto.maintenance.MaintenanceRequestDTO;
import com.rentmate.dto.maintenance.UpdateMaintenanceStatusDTO;
import com.rentmate.services.MaintenanceRequestService;

/**
 * Comprehensive JUnit tests for MaintenanceRequestController.
 * Tests all maintenance request endpoints across all user roles.
 * 
 * Endpoints Tested:
 * - POST /api/maintenance - Create new request
 * - GET /api/maintenance/{id} - Get request by ID
 * - GET /api/maintenance/tenant - Get tenant's requests
 * - GET /api/maintenance/landlord - Get landlord's requests
 * - GET /api/maintenance/property/{id} - Get requests for property
 * - PUT /api/maintenance/{id}/status - Update request status
 * - DELETE /api/maintenance/{id} - Cancel request
 */
@ExtendWith(MockitoExtension.class)
public class MaintenanceRequestControllerTest {

    @Mock
    private MaintenanceRequestService maintenanceRequestService;

    @InjectMocks
    private MaintenanceRequestController controller;

    private MaintenanceRequestDTO testRequest;
    private CreateMaintenanceRequestDTO createDto;
    private UpdateMaintenanceStatusDTO updateStatusDto;

    @BeforeEach
    void setUp() {
        // Setup test maintenance request DTO
        testRequest = new MaintenanceRequestDTO();
        testRequest.setRequestId(1L);
        testRequest.setPropertyId(1L);
        testRequest.setTenantEmail("tenant@test.com");
        testRequest.setTitle("Leaky Faucet");
        testRequest.setDescription("Kitchen faucet is leaking");
        testRequest.setPriority("HIGH");
        testRequest.setStatus("SUBMITTED");
        testRequest.setCreatedAt(LocalDateTime.now());

        // Setup create DTO
        createDto = new CreateMaintenanceRequestDTO();
        createDto.setPropertyId(1L);
        createDto.setTitle("Leaky Faucet");
        createDto.setDescription("Kitchen faucet is leaking");
        createDto.setPriority("HIGH");

        // Setup update status DTO
        updateStatusDto = new UpdateMaintenanceStatusDTO();
        updateStatusDto.setStatus("IN_PROGRESS");
        updateStatusDto.setNotes("Plumber scheduled for tomorrow");
    }

    // ==================== TENANT ROLE TESTS ====================
    
    @Nested
    @DisplayName("Tenant Role Tests")
    class TenantRoleTests {

        @Test
        @DisplayName("Tenant can create maintenance request")
        void tenant_canCreateMaintenanceRequest() {
            // Given
            String email = "tenant@test.com";
            when(maintenanceRequestService.createRequest(eq(email), any(CreateMaintenanceRequestDTO.class)))
                    .thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.createRequest(email, null, createDto);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertNotNull(response.getBody());
            verify(maintenanceRequestService).createRequest(eq(email), any(CreateMaintenanceRequestDTO.class));
        }

        @Test
        @DisplayName("Tenant can view their maintenance requests")
        void tenant_canViewTheirRequests() {
            // Given
            String email = "tenant@test.com";
            List<MaintenanceRequestDTO> requests = Arrays.asList(testRequest);
            when(maintenanceRequestService.getRequestsByTenantEmail(email)).thenReturn(requests);

            // When
            ResponseEntity<?> response = controller.getTenantRequests(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            verify(maintenanceRequestService).getRequestsByTenantEmail(email);
        }

        @Test
        @DisplayName("Tenant can view request by ID")
        void tenant_canViewRequestById() {
            // Given
            when(maintenanceRequestService.getRequestById(1L)).thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.getRequestById(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            verify(maintenanceRequestService).getRequestById(1L);
        }

        @Test
        @DisplayName("Tenant cannot create request without email")
        void tenant_cannotCreateRequestWithoutEmail() {
            // When
            ResponseEntity<?> response = controller.createRequest(null, null, createDto);

            // Then
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }

        @Test
        @DisplayName("Tenant can cancel their request")
        void tenant_canCancelRequest() {
            // Given
            String email = "tenant@test.com";
            testRequest.setStatus("CANCELLED");
            when(maintenanceRequestService.cancelRequest(1L, email)).thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.cancelRequest(1L, email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(maintenanceRequestService).cancelRequest(1L, email);
        }
    }

    // ==================== LANDLORD ROLE TESTS ====================
    
    @Nested
    @DisplayName("Landlord Role Tests")
    class LandlordRoleTests {

        @Test
        @DisplayName("Landlord can view requests for their properties")
        void landlord_canViewRequestsForProperties() {
            // Given
            String email = "landlord@test.com";
            List<MaintenanceRequestDTO> requests = Arrays.asList(testRequest);
            when(maintenanceRequestService.getRequestsByLandlordEmail(email)).thenReturn(requests);

            // When
            ResponseEntity<?> response = controller.getLandlordRequests(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            verify(maintenanceRequestService).getRequestsByLandlordEmail(email);
        }

        @Test
        @DisplayName("Landlord can update request status")
        void landlord_canUpdateRequestStatus() {
            // Given
            String email = "landlord@test.com";
            testRequest.setStatus("IN_PROGRESS");
            when(maintenanceRequestService.updateRequestStatus(eq(1L), eq(email), any(UpdateMaintenanceStatusDTO.class)))
                    .thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.updateRequestStatus(1L, email, null, updateStatusDto);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(maintenanceRequestService).updateRequestStatus(eq(1L), eq(email), any(UpdateMaintenanceStatusDTO.class));
        }

        @Test
        @DisplayName("Landlord can view high priority requests")
        void landlord_canViewHighPriorityRequests() {
            // Given
            String email = "landlord@test.com";
            List<MaintenanceRequestDTO> requests = Arrays.asList(testRequest);
            when(maintenanceRequestService.getHighPriorityForLandlord(email)).thenReturn(requests);

            // When
            ResponseEntity<?> response = controller.getLandlordHighPriorityRequests(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(maintenanceRequestService).getHighPriorityForLandlord(email);
        }

        @Test
        @DisplayName("Landlord can get pending request count")
        void landlord_canGetPendingCount() {
            // Given
            String email = "landlord@test.com";
            when(maintenanceRequestService.countPendingForLandlord(email)).thenReturn(5L);

            // When
            ResponseEntity<?> response = controller.getLandlordPendingCount(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(maintenanceRequestService).countPendingForLandlord(email);
        }

        @Test
        @DisplayName("Landlord can view requests by property")
        void landlord_canViewRequestsByProperty() {
            // Given
            List<MaintenanceRequestDTO> requests = Arrays.asList(testRequest);
            when(maintenanceRequestService.getRequestsByPropertyId(1L)).thenReturn(requests);

            // When
            ResponseEntity<?> response = controller.getPropertyRequests(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(maintenanceRequestService).getRequestsByPropertyId(1L);
        }
    }

    // ==================== PROPERTY MANAGER ROLE TESTS ====================
    
    @Nested
    @DisplayName("Property Manager Role Tests")
    class PropertyManagerRoleTests {

        @Test
        @DisplayName("Property Manager can view all requests")
        void propertyManager_canViewAllRequests() {
            // Given
            List<MaintenanceRequestDTO> requests = Arrays.asList(testRequest);
            when(maintenanceRequestService.getAllRequests()).thenReturn(requests);

            // When
            ResponseEntity<?> response = controller.getAllRequests();

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(maintenanceRequestService).getAllRequests();
        }

        @Test
        @DisplayName("Property Manager can update request status")
        void propertyManager_canUpdateRequestStatus() {
            // Given
            String email = "pm@test.com";
            testRequest.setStatus("COMPLETED");
            updateStatusDto.setStatus("COMPLETED");
            when(maintenanceRequestService.updateRequestStatus(eq(1L), eq(email), any(UpdateMaintenanceStatusDTO.class)))
                    .thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.updateRequestStatus(1L, email, null, updateStatusDto);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(maintenanceRequestService).updateRequestStatus(eq(1L), eq(email), any(UpdateMaintenanceStatusDTO.class));
        }

        @Test
        @DisplayName("Property Manager can assign request")
        void propertyManager_canAssignRequest() {
            // Given
            String email = "pm@test.com";
            Long assignToUserId = 5L;
            testRequest.setAssignedToId(assignToUserId);
            when(maintenanceRequestService.assignRequest(1L, email, assignToUserId)).thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.assignRequest(1L, email, null, 
                    java.util.Map.of("assignToUserId", assignToUserId));

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(maintenanceRequestService).assignRequest(1L, email, assignToUserId);
        }
    }

    // ==================== CREATE REQUEST TESTS ====================
    
    @Nested
    @DisplayName("Create Request Tests")
    class CreateRequestTests {

        @Test
        @DisplayName("Create request with header email")
        void createRequest_withHeaderEmail() {
            // Given
            String headerEmail = "tenant@test.com";
            when(maintenanceRequestService.createRequest(eq(headerEmail), any(CreateMaintenanceRequestDTO.class)))
                    .thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.createRequest(headerEmail, null, createDto);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
        }

        @Test
        @DisplayName("Create request with param email")
        void createRequest_withParamEmail() {
            // Given
            String paramEmail = "tenant@test.com";
            when(maintenanceRequestService.createRequest(eq(paramEmail), any(CreateMaintenanceRequestDTO.class)))
                    .thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.createRequest(null, paramEmail, createDto);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
        }

        @Test
        @DisplayName("Create request header email takes precedence")
        void createRequest_headerEmailTakesPrecedence() {
            // Given
            String headerEmail = "header@test.com";
            String paramEmail = "param@test.com";
            when(maintenanceRequestService.createRequest(eq(headerEmail), any(CreateMaintenanceRequestDTO.class)))
                    .thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.createRequest(headerEmail, paramEmail, createDto);

            // Then
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            verify(maintenanceRequestService).createRequest(eq(headerEmail), any(CreateMaintenanceRequestDTO.class));
        }

        @Test
        @DisplayName("Create request returns error for invalid data")
        void createRequest_returnsErrorForInvalidData() {
            // Given
            String email = "tenant@test.com";
            when(maintenanceRequestService.createRequest(eq(email), any(CreateMaintenanceRequestDTO.class)))
                    .thenThrow(new RuntimeException("Property not found"));

            // When
            ResponseEntity<?> response = controller.createRequest(email, null, createDto);

            // Then
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }
    }

    // ==================== GET REQUEST TESTS ====================
    
    @Nested
    @DisplayName("Get Request Tests")
    class GetRequestTests {

        @Test
        @DisplayName("Get request by ID returns request")
        void getRequestById_returnsRequest() {
            // Given
            when(maintenanceRequestService.getRequestById(1L)).thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.getRequestById(1L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        }

        @Test
        @DisplayName("Get request by ID returns 404 for not found")
        void getRequestById_returns404ForNotFound() {
            // Given
            when(maintenanceRequestService.getRequestById(999L))
                    .thenThrow(new RuntimeException("Request not found"));

            // When
            ResponseEntity<?> response = controller.getRequestById(999L);

            // Then
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }
    }

    // ==================== UPDATE STATUS TESTS ====================
    
    @Nested
    @DisplayName("Update Status Tests")
    class UpdateStatusTests {

        @Test
        @DisplayName("Update status to IN_PROGRESS")
        void updateStatus_toInProgress() {
            // Given
            String email = "landlord@test.com";
            updateStatusDto.setStatus("IN_PROGRESS");
            testRequest.setStatus("IN_PROGRESS");
            when(maintenanceRequestService.updateRequestStatus(eq(1L), eq(email), any(UpdateMaintenanceStatusDTO.class)))
                    .thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.updateRequestStatus(1L, email, null, updateStatusDto);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        @DisplayName("Update status to COMPLETED")
        void updateStatus_toCompleted() {
            // Given
            String email = "landlord@test.com";
            updateStatusDto.setStatus("COMPLETED");
            testRequest.setStatus("COMPLETED");
            when(maintenanceRequestService.updateRequestStatus(eq(1L), eq(email), any(UpdateMaintenanceStatusDTO.class)))
                    .thenReturn(testRequest);

            // When
            ResponseEntity<?> response = controller.updateRequestStatus(1L, email, null, updateStatusDto);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        @DisplayName("Update status without email returns error")
        void updateStatus_withoutEmailReturnsError() {
            // When
            ResponseEntity<?> response = controller.updateRequestStatus(1L, null, null, updateStatusDto);

            // Then
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }
    }

    // ==================== EDGE CASE TESTS ====================
    
    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Empty tenant requests list returns empty")
        void emptyTenantRequestsList_returnsEmpty() {
            // Given
            String email = "tenant@test.com";
            when(maintenanceRequestService.getRequestsByTenantEmail(email)).thenReturn(Arrays.asList());

            // When
            ResponseEntity<?> response = controller.getTenantRequests(email, null);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        @DisplayName("Cancel non-existent request returns error")
        void cancelNonExistentRequest_returnsError() {
            // Given
            String email = "tenant@test.com";
            when(maintenanceRequestService.cancelRequest(999L, email))
                    .thenThrow(new RuntimeException("Request not found"));

            // When
            ResponseEntity<?> response = controller.cancelRequest(999L, email, null);

            // Then
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }

        @Test
        @DisplayName("Get requests for property with no requests")
        void getRequestsForProperty_withNoRequests() {
            // Given
            when(maintenanceRequestService.getRequestsByPropertyId(999L)).thenReturn(Arrays.asList());

            // When
            ResponseEntity<?> response = controller.getPropertyRequests(999L);

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }
    }
}
