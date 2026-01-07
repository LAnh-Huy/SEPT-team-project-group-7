package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rentmate.enums.ProgressStatus;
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
    
    /**
     * Find all maintenance requests for a specific tenant
     */
    List<MaintenanceRequest> findByTenantUserIdOrderByCreatedAtDesc(Long tenantId);
    
    /**
     * Find all maintenance requests for a specific landlord
     */
    List<MaintenanceRequest> findByLandlordUserIdOrderByCreatedAtDesc(Long landlordId);
    
    /**
     * Find all maintenance requests for a specific property
     */
    List<MaintenanceRequest> findByPropertyPropertyIdOrderByCreatedAtDesc(Long propertyId);
    
    /**
     * Find maintenance requests by status
     */
    List<MaintenanceRequest> findByStatusOrderByCreatedAtDesc(ProgressStatus status);
    
    /**
     * Find maintenance requests by landlord and status
     */
    List<MaintenanceRequest> findByLandlordUserIdAndStatusOrderByCreatedAtDesc(Long landlordId, ProgressStatus status);
    
    /**
     * Find maintenance requests for properties owned by a landlord
     */
    @Query("SELECT m FROM MaintenanceRequest m WHERE m.property.landlordId = :landlordId ORDER BY m.createdAt DESC")
    List<MaintenanceRequest> findByPropertyLandlordId(@Param("landlordId") Long landlordId);
    
    /**
     * Count submitted requests for a landlord
     */
    @Query("SELECT COUNT(m) FROM MaintenanceRequest m WHERE m.landlord.userId = :landlordId AND m.status = 'SUBMITTED'")
    long countPendingByLandlordId(@Param("landlordId") Long landlordId);
    
    /**
     * Count in-progress requests for a landlord
     */
    @Query("SELECT COUNT(m) FROM MaintenanceRequest m WHERE m.landlord.userId = :landlordId AND m.status = 'IN_PROGRESS'")
    long countInProgressByLandlordId(@Param("landlordId") Long landlordId);
    
    /**
     * Find all requests ordered by priority and date
     */
    @Query("SELECT m FROM MaintenanceRequest m ORDER BY " +
           "CASE m.priority WHEN 'URGENT' THEN 0 WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'LOW' THEN 3 ELSE 4 END, " +
           "m.createdAt DESC")
    List<MaintenanceRequest> findAllOrderByPriorityAndDate();
    
    /**
     * Find high priority (HIGH or URGENT) active requests for a landlord
     */
    @Query("SELECT m FROM MaintenanceRequest m WHERE m.landlord.userId = :landlordId " +
           "AND (m.priority = 'HIGH' OR m.priority = 'URGENT') AND m.status != 'COMPLETED' AND m.status != 'CANCELLED' " +
           "ORDER BY m.createdAt DESC")
    List<MaintenanceRequest> findHighPriorityByLandlordId(@Param("landlordId") Long landlordId);
    
    /**
     * Find a maintenance request by ID with eager fetching of tenant and landlord
     */
    @Query("SELECT m FROM MaintenanceRequest m " +
           "JOIN FETCH m.tenant " +
           "JOIN FETCH m.landlord " +
           "WHERE m.requestId = :requestId")
    java.util.Optional<MaintenanceRequest> findByIdWithUsers(@Param("requestId") Long requestId);
    
    /**
     * Find all maintenance requests assigned to a specific user (property manager)
     */
    List<MaintenanceRequest> findByAssignedToUserIdOrderByCreatedAtDesc(Long assignedToUserId);
    
    /**
     * Count pending requests assigned to a specific user
     */
    @Query("SELECT COUNT(m) FROM MaintenanceRequest m WHERE m.assignedTo.userId = :userId AND m.status = 'SUBMITTED'")
    long countPendingByAssignedToId(@Param("userId") Long userId);
    
    /**
     * Count in-progress requests assigned to a specific user
     */
    @Query("SELECT COUNT(m) FROM MaintenanceRequest m WHERE m.assignedTo.userId = :userId AND m.status = 'IN_PROGRESS'")
    long countInProgressByAssignedToId(@Param("userId") Long userId);
}

