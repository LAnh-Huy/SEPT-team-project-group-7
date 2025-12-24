package com.rentmate.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rentmate.models.PropertyManager;

// Database access layer for PropertyManager entities.
// Provides standard database operations for property manager users.
//
// Property managers are professional property management companies or individuals
// that landlords hire to handle day-to-day operations.
//
// Currently only uses the standard JPA methods, but could be extended with:
// - List<PropertyManager> findByCompany(String company) to group by management company
// - List<PropertyManager> findWithProperties() to get managers and their managed properties
//
// Since PropertyManagers are stored in the users table (single-table inheritance),
// querying is handled through the User entity's discriminator column filtering for
// user_type='PROPERTY_MANAGER'.
//
// Related files:
// - PropertyManagerController.java (API endpoints)
// - PropertyManager.java (entity model)
@Repository
public interface PropertyManagerRepository extends JpaRepository<PropertyManager, Long> {

}
