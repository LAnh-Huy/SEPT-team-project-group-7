package com.rentmate.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentmate.models.User;

// Database access layer for Rent entities.
// Provides standard database operations for rent payment tracking.
//
// Note: This repository incorrectly extends JpaRepository<User, Long> instead of
// JpaRepository<Rent, Long>. This is likely a bug and should be fixed to:
// public interface RentRepository extends JpaRepository<Rent, Long>
//
// Typical queries that should be added:
// - findByTenantId(Long tenantId) to get a tenant's payment history
// - findByLandlordId(Long landlordId) to see incoming payments
// - findByPropertyId(Long propertyId) to view rent records for a specific property
// - findByDueDateBetween(start, end) to see upcoming rent due dates
// - findByTimePaidIsNull() to find unpaid rent
//
// These would support:
// - Tenant payment history view
// - Landlord income tracking
// - Overdue rent notifications
// - Monthly payment reports
//
// Related files:
// - RentController.java (API endpoints)
// - RentService.java (business logic)
// - Rent.java (entity model)
public interface RentRepository extends JpaRepository<User, Long> {
}
