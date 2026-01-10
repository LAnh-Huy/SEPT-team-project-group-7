package com.rentmate.services;

import java.util.List;

import com.rentmate.dto.property.AssignTenantRequest;
import com.rentmate.dto.property.CreatePropertyRequest;
import com.rentmate.dto.property.PropertyDTO;

// Service interface for property listing business logic.
// This is one of the core services - handles all operations related to rental properties.
//
// How properties flow through the app:
// 1. Landlord creates a property listing (createProperty)
// 2. They upload 1-10 images (handled by PropertyImageController)
// 3. Property is saved with status AVAILABLE and isActive=true
// 4. Tenants see it when they search (getVisiblePropertiesForTenants)
// 5. When someone rents it, status changes to RENTED
// 6. Landlord can mark it UNLISTED to hide from tenants
//
// Available operations:
// - getAllProperties: Get every property (admin only)
// - getAvailableProperties: Get properties with status=AVAILABLE
// - getVisiblePropertiesForTenants: Get active, available properties for tenant searches
// - getPropertyById: Fetch one property's details
// - getPropertiesByLandlordId: Get a landlord's property portfolio
// - createProperty: Create a new property listing
// - updateProperty: Edit property details (owner or property manager only)
// - deleteProperty: Remove a property
// - updatePropertyStatus: Change between AVAILABLE, RENTED, UNLISTED
// - updatePropertyActiveStatus: Toggle isActive flag (soft delete)
// - searchProperties: Filter by city, property type, bedrooms
//
// Property statuses:
// - AVAILABLE: Listed and ready for tenants
// - RENTED: Currently occupied
// - UNLISTED: Hidden from tenant searches but not deleted
//
// Related files:
// - PropertyController.java (API endpoints)
// - PropertyServiceImpl.java (implementation)
// - Property.java (entity model)
// - PropertyRepository.java (database queries)
public interface PropertyService {

    // Get all properties regardless of status (admin view)
    List<PropertyDTO> getAllProperties();

    // Get properties with status AVAILABLE
    List<PropertyDTO> getAvailableProperties();

    // Get properties visible to tenants (AVAILABLE and isActive=true)
    List<PropertyDTO> getVisiblePropertiesForTenants();

    // Get one property by ID
    PropertyDTO getPropertyById(Long id);

    // Get all properties owned by a landlord
    List<PropertyDTO> getPropertiesByLandlordId(Long landlordId);

    // Create a new property listing
    PropertyDTO createProperty(Long landlordId, CreatePropertyRequest request);

    // Update an existing property (owner or property manager only)
    PropertyDTO updateProperty(Long id, Long userId, CreatePropertyRequest request, boolean isPropertyManager);

    // Delete a property
    void deleteProperty(Long id, Long userId, boolean isPropertyManager);

    // Change property status (AVAILABLE, RENTED, UNLISTED)
    PropertyDTO updatePropertyStatus(Long id, String status);

    // Toggle isActive flag (soft delete)
    PropertyDTO updatePropertyActiveStatus(Long id, Long userId, Boolean isActive, boolean isPropertyManager);

    // Search properties by filters
    List<PropertyDTO> searchProperties(String city, String propertyType, Integer minBedrooms, Integer maxBedrooms);

    // Assign or remove a property manager from a property
    PropertyDTO assignPropertyManager(Long propertyId, Long landlordId, Long managerId);

    // Get all properties managed by a specific property manager
    List<PropertyDTO> getPropertiesByManagerId(Long managerId);

    // Assign a tenant to a property (creates lease agreement and first payment)
    PropertyDTO assignTenant(Long propertyId, Long landlordId, AssignTenantRequest request);

    // Remove a tenant from a property (terminates lease, changes status to AVAILABLE)
    PropertyDTO removeTenant(Long propertyId, Long landlordId);
}
