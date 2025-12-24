package com.rentmate.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rentmate.models.MaintenanceRequest;

// Database access layer for MaintenanceRequest entities.
// Provides standard database operations for maintenance requests.
//
// This repository can be extended with custom queries like:
// - findByPropertyId(Long propertyId) to get all requests for a property
// - findByTenantId(Long tenantId) to see a tenant's submitted requests
// - findByProgressStatus(ProgressStatus status) to filter by PENDING/INPROGRESS/DONE
// - findByAttentionLevel(AttentionLevel level) to prioritize HIGH urgency items
//
// Related files:
// - MaintenanceRequestService.java (business logic)
// - MaintenanceRequestController.java (API endpoints)
// - MaintenanceRequest.java (entity model)
@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

}
