package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rentmate.models.Property;

// Database access layer for Property entities.
// Provides queries for finding and filtering rental properties.
//
// Available queries:
// - findByLandlordId: Get all properties owned by a specific landlord (for landlord dashboard)
// - findByCity: Search properties in a specific city (for tenant property search)
// - findByAvailabilityStatus: Filter by AVAILABLE, RENTED, or UNLISTED (for listing management)
//
// These support:
// - Landlord viewing their property portfolio
// - Tenants searching for available rentals
// - Property managers filtering properties by status
// - Admin oversight of all listings
//
// Additional queries that could be added:
// - findByPriceBetween(min, max) for price range searches
// - findByBedroomsAndBathrooms(beds, baths) for specific unit types
// - findByAvailabilityStatusAndCity(status, city) for location-specific searches
//
// Related files:
// - PropertyController.java (API endpoints)
// - PropertyService.java (business logic)
// - Property.java (entity model)
@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    // Get all properties owned by a landlord (for landlord dashboard)
    List<Property> findByLandlordId(Long landlordId);

    // Search properties in a specific city (for tenant searches)
    List<Property> findByCity(String city);

    // Filter properties by status: AVAILABLE, RENTED, or UNLISTED
    List<Property> findByAvailabilityStatus(Property.AvailabilityStatus status);

}
