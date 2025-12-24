package com.rentmate.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rentmate.models.Tenant;

// Database access layer for Tenant entities.
// Provides standard database operations for tenant users.
//
// Tenants are renters who search for properties, pay rent, and submit maintenance requests.
//
// Currently only uses the standard JPA methods, but could be extended with:
// - List<Tenant> findByPropertyId(Long propertyId) to see who's renting a property
// - List<Tenant> findWithActiveLeases() to filter tenants currently renting
// - Optional<Tenant> findByEmail(String email) for tenant-specific login
//
// Since Tenants are stored in the users table (single-table inheritance),
// querying is handled through the User entity's discriminator column filtering for
// user_type='TENANT'.
//
// Related files:
// - TenantController.java (API endpoints)
// - Tenant.java (entity model)
@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {

}
