package com.rentmate.services;

import org.springframework.stereotype.Service;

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

}
