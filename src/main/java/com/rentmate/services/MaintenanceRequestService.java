package com.rentmate.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.rentmate.dto.maintenance.CreateMaintenanceRequestDTO;
import com.rentmate.dto.maintenance.MaintenanceRequestDTO;
import com.rentmate.dto.maintenance.UpdateMaintenanceStatusDTO;

// Service interface for maintenance request business logic.
// Currently empty - maintenance operations are handled directly in the controller.
//
// Maintenance requests are how tenants report issues with their rental property.
// The flow is:
// 1. Tenant submits a request (broken appliance, leak, etc.)
// 2. Landlord or property manager receives notification
// 3. They update the status from PENDING → INPROGRESS → DONE
// 4. Tenant sees the progress updates
//
// This interface could be expanded with methods like:
// - createMaintenanceRequest(request) to handle request submission
// - getRequestsByProperty(propertyId) to see all issues for a property
// - getRequestsByTenant(tenantId) to show a tenant's submitted requests
// - updateRequestStatus(requestId, status) to track progress
// - getPriorityRequests(AttentionLevel.HIGH) to filter urgent items
// - getRequestsByLandlord(landlordId) for landlord's todo list
//
// Related files:
// - MaintenanceRequestController.java (API endpoints)
// - MaintenanceRequest.java (entity model)
// - MaintenanceRequestRepository.java (database queries)
@Service
public interface MaintenanceRequestService {

/**
     * Create a new maintenance request (submitted by tenant)
     */
    MaintenanceRequestDTO createRequest(String tenantEmail, CreateMaintenanceRequestDTO request);
    
    /**
     * Get a single maintenance request by ID
     */
    MaintenanceRequestDTO getRequestById(Long requestId);
    
    /**
     * Get all maintenance requests for a tenant
     */
    List<MaintenanceRequestDTO> getRequestsByTenantEmail(String email);
    
    /**
     * Get all maintenance requests for a landlord (their properties)
     */
    List<MaintenanceRequestDTO> getRequestsByLandlordEmail(String email);
    
    /**
     * Get all maintenance requests for a specific property
     */
    List<MaintenanceRequestDTO> getRequestsByPropertyId(Long propertyId);
    
    /**
     * Get all maintenance requests (for property managers/admin)
     */
    List<MaintenanceRequestDTO> getAllRequests();
    
    /**
     * Update maintenance request status (by landlord or property manager)
     */
    MaintenanceRequestDTO updateRequestStatus(Long requestId, String userEmail, UpdateMaintenanceStatusDTO update);
    
    /**
     * Assign a maintenance request to someone
     */
    MaintenanceRequestDTO assignRequest(Long requestId, String userEmail, Long assignToUserId);
    
    /**
     * Add notes to a maintenance request
     */
    MaintenanceRequestDTO addNotes(Long requestId, String userEmail, String notes);
    
    /**
     * Cancel a maintenance request
     */
    MaintenanceRequestDTO cancelRequest(Long requestId, String userEmail);
    
    /**
     * Get count of pending requests for a landlord
     */
    long countPendingForLandlord(String email);
    
    /**
     * Get high priority requests for a landlord
     */
    List<MaintenanceRequestDTO> getHighPriorityForLandlord(String email);
    
    /**
     * Get all maintenance requests assigned to a property manager
     */
    List<MaintenanceRequestDTO> getRequestsByAssigneeEmail(String email);
    
    /**
     * Count pending requests assigned to a property manager
     */
    long countPendingForAssignee(String email);
    
    /**
     * Count in-progress requests assigned to a property manager
     */
    long countInProgressForAssignee(String email);
}
