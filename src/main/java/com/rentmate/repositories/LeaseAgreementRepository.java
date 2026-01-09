package com.rentmate.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rentmate.models.LeaseAgreement;
import com.rentmate.models.LeaseAgreement.LeaseStatus;

/**
 * Repository for LeaseAgreement entity.
 * Provides database access for lease agreement operations.
 */
@Repository
public interface LeaseAgreementRepository extends JpaRepository<LeaseAgreement, Long> {

    /**
     * Find all leases for a specific tenant.
     */
    List<LeaseAgreement> findByTenantUserIdOrderByStartDateDesc(Long tenantId);

    /**
     * Find all leases for a specific landlord.
     */
    List<LeaseAgreement> findByLandlordUserIdOrderByStartDateDesc(Long landlordId);

    /**
     * Find active lease for a tenant.
     */
    Optional<LeaseAgreement> findByTenantUserIdAndLeaseStatus(Long tenantId, LeaseStatus status);

    /**
     * Find all active leases for a landlord.
     */
    List<LeaseAgreement> findByLandlordUserIdAndLeaseStatus(Long landlordId, LeaseStatus status);

    /**
     * Find lease by property.
     */
    Optional<LeaseAgreement> findByPropertyPropertyIdAndLeaseStatus(Long propertyId, LeaseStatus status);

    /**
     * Count active leases for a landlord.
     */
    @Query("SELECT COUNT(l) FROM LeaseAgreement l WHERE l.landlord.userId = :landlordId AND l.leaseStatus = 'ACTIVE'")
    long countActiveLeasesByLandlordId(@Param("landlordId") Long landlordId);

    /**
     * Count all tenants for a landlord (distinct tenants in active leases).
     */
    @Query("SELECT COUNT(DISTINCT l.tenant.userId) FROM LeaseAgreement l WHERE l.landlord.userId = :landlordId AND l.leaseStatus = 'ACTIVE'")
    long countTenantsByLandlordId(@Param("landlordId") Long landlordId);

    /**
     * Find lease by tenant and property.
     */
    Optional<LeaseAgreement> findByTenantUserIdAndPropertyPropertyId(Long tenantId, Long propertyId);
    
    /**
     * Find all leases by status.
     * Used for lease expiration scheduler.
     */
    List<LeaseAgreement> findByLeaseStatus(LeaseStatus status);
}
