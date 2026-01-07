package com.rentmate.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.dto.property.CreatePropertyRequest;
import com.rentmate.dto.property.PropertyDTO;
import com.rentmate.models.LeaseAgreement;
import com.rentmate.models.User;
import com.rentmate.repositories.LeaseAgreementRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.PropertyService;

// Controller for managing rental properties.
// This handles all property-related operations like listing, creating, updating, and deleting properties.
//
// How properties flow through the app:
// 1. Landlord creates a property listing through the frontend
// 2. Request arrives at POST /api/properties with property details
// 3. Property is saved to database with the landlord's ID
// 4. Tenants can view available properties through GET /api/properties/available
// 5. They can search/filter using GET /api/properties/search
// 6. When interested, they can view full details with GET /api/properties/{id}
// 7. Landlords can update their properties with PUT /api/properties/{id}
// 8. They can change status (available/rented) with PATCH endpoints
// 9. Property managers have elevated permissions to manage any property
//
// This controller works with:
// - PropertyService.java (business logic)
// - Property.java (database model)
// - PropertyDTO.java (data transfer object for API responses)
// - UserRepository (to verify landlord/property manager permissions)
@RestController
@RequestMapping(value = "/api/properties")
public class PropertyController {

    // Service layer containing property business logic
    @Autowired
    private PropertyService propertyService;

    // Repository to verify user permissions
    @Autowired
    private UserRepository userRepository;

    // Repository to get lease agreements for tenant's rented properties
    @Autowired
    private LeaseAgreementRepository leaseAgreementRepository;

    // Get all available properties that tenants can see and rent.
    // This shows both active available properties and inactive properties that aren't currently rented.
    @GetMapping("/available")
    public ResponseEntity<List<PropertyDTO>> getAvailableProperties() {
        return ResponseEntity.ok(propertyService.getVisiblePropertiesForTenants());
    }

    // Get all properties in the system (admin/property manager view).
    @GetMapping("/all")
    public ResponseEntity<List<PropertyDTO>> getAllProperties() {
        return ResponseEntity.ok(propertyService.getAllProperties());
    }

    // Get a specific property by its ID.
    // Returns full property details including address, rent, bedrooms, etc.
    @GetMapping("/{id}")
    public ResponseEntity<PropertyDTO> getPropertyById(@PathVariable Long id) {
        try {
            PropertyDTO property = propertyService.getPropertyById(id);
            return ResponseEntity.ok(property);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Get all properties owned by a specific landlord.
    // Used for displaying a landlord's portfolio.
    @GetMapping("/landlord/{landlordId}")
    public ResponseEntity<List<PropertyDTO>> getPropertiesByLandlordId(@PathVariable Long landlordId) {
        return ResponseEntity.ok(propertyService.getPropertiesByLandlordId(landlordId));
    }

    // Get properties owned by the currently logged in landlord.
    // The user's email is passed in the request header.
    @GetMapping("/my-properties")
    public ResponseEntity<List<PropertyDTO>> getMyProperties(@RequestHeader("X-User-Email") String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(propertyService.getPropertiesByLandlordId(user.getUserId()));
    }

    // Create a new property listing.
    // Only landlords can create properties, linked to their user ID.
    @PostMapping
    public ResponseEntity<PropertyDTO> createProperty(
            @RequestHeader("X-User-Email") String email,
            @RequestBody CreatePropertyRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Only landlords can create properties
        if (user.getUserType() != User.UserType.LANDLORD) {
            return ResponseEntity.status(403).build();
        }

        PropertyDTO created = propertyService.createProperty(user.getUserId(), request);
        return ResponseEntity.ok(created);
    }

    // Update an existing property.
    // Only the property owner (landlord) or the assigned property manager can update it.
    @PutMapping("/{id}")
    public ResponseEntity<PropertyDTO> updateProperty(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String email,
            @RequestBody CreatePropertyRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get the property to check ownership
        PropertyDTO property = propertyService.getPropertyById(id);

        // Check if user is the landlord owner
        boolean isOwner = user.getUserType() == User.UserType.LANDLORD && property.getLandlordId().equals(user.getUserId());

        // Check if user is the assigned property manager
        boolean isAssignedManager = user.getUserType() == User.UserType.PROPERTY_MANAGER
                && user.getUserId().equals(property.getPropertyManagerId());

        if (!isOwner && !isAssignedManager) {
            return ResponseEntity.status(403).build();
        }

        try {
            PropertyDTO updated = propertyService.updateProperty(id, user.getUserId(), request, isAssignedManager);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Delete a property listing.
    // Only the landlord owner can delete properties.
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProperty(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get the property to check ownership
        PropertyDTO property = propertyService.getPropertyById(id);

        // Only the landlord owner can delete
        boolean isOwner = user.getUserType() == User.UserType.LANDLORD && property.getLandlordId().equals(user.getUserId());

        if (!isOwner) {
            return ResponseEntity.status(403).body(Map.of("error", "Only the property owner can delete properties"));
        }

        try {
            propertyService.deleteProperty(id, user.getUserId(), false);
            return ResponseEntity.ok(Map.of("message", "Property deleted successfully", "propertyId", id.toString()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Update the availability status of a property (AVAILABLE, RENTED, PENDING).
    // Used when a property is rented out or becomes available again.
    @PatchMapping("/{id}/status")
    public ResponseEntity<PropertyDTO> updatePropertyStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        try {
            String status = statusUpdate.get("status");
            PropertyDTO updated = propertyService.updatePropertyStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Toggle whether a property is active (visible to tenants) or inactive (hidden).
    // Landlords might deactivate properties for maintenance or other reasons.
    @PatchMapping("/{id}/active")
    public ResponseEntity<PropertyDTO> updatePropertyActiveStatus(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String email,
            @RequestBody Map<String, Boolean> activeUpdate) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isPropertyManager = user.getUserType() == User.UserType.PROPERTY_MANAGER;
        try {
            Boolean isActive = activeUpdate.get("isActive");
            PropertyDTO updated = propertyService.updatePropertyActiveStatus(id, user.getUserId(), isActive, isPropertyManager);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Search for properties based on filters.
    // Tenants use this to find properties matching their criteria (location, bedrooms, type).
    // All parameters are optional, so any combination of filters works.
    @GetMapping("/search")
    public ResponseEntity<List<PropertyDTO>> searchProperties(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) Integer minBedrooms,
            @RequestParam(required = false) Integer maxBedrooms) {
        return ResponseEntity.ok(propertyService.searchProperties(city, propertyType, minBedrooms, maxBedrooms));
    }

    // Assign or remove a property manager from a property.
    // Only the landlord owner can assign/remove managers.
    @PatchMapping("/{id}/manager")
    public ResponseEntity<PropertyDTO> assignPropertyManager(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String email,
            @RequestBody Map<String, Long> managerUpdate) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Only landlords can assign managers
        if (user.getUserType() != User.UserType.LANDLORD) {
            return ResponseEntity.status(403).build();
        }

        try {
            Long managerId = managerUpdate.get("managerId");
            PropertyDTO updated = propertyService.assignPropertyManager(id, user.getUserId(), managerId);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get all properties managed by the currently logged in property manager.
    @GetMapping("/managed")
    public ResponseEntity<List<PropertyDTO>> getManagedProperties(@RequestHeader("X-User-Email") String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Only property managers can access this endpoint
        if (user.getUserType() != User.UserType.PROPERTY_MANAGER) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(propertyService.getPropertiesByManagerId(user.getUserId()));
    }

    // Get all properties that a tenant has rented (via active/past leases).
    // This is used when tenants submit maintenance requests - they can only submit for their rented properties.
    @GetMapping("/rented")
    public ResponseEntity<List<Map<String, Object>>> getTenantRentedProperties(@RequestHeader("X-User-Email") String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Only tenants can access this endpoint
        if (user.getUserType() != User.UserType.TENANT) {
            return ResponseEntity.status(403).build();
        }

        // Get all leases for this tenant (both active and past)
        List<LeaseAgreement> leases = leaseAgreementRepository.findByTenantUserIdOrderByStartDateDesc(user.getUserId());
        
        // Extract unique properties with relevant info for dropdown display
        List<Map<String, Object>> rentedProperties = leases.stream()
                .filter(lease -> lease.getLeaseStatus() == LeaseAgreement.LeaseStatus.ACTIVE || 
                                 lease.getLeaseStatus() == LeaseAgreement.LeaseStatus.PENDING)
                .map(lease -> {
                    var property = lease.getProperty();
                    String address = property.getAddressLine1();
                    if (property.getAddressLine2() != null && !property.getAddressLine2().isEmpty()) {
                        address += ", " + property.getAddressLine2();
                    }
                    address += ", " + property.getCity() + ", " + property.getStateProvince();
                    
                    return Map.<String, Object>of(
                            "propertyId", property.getPropertyId(),
                            "propertyName", property.getPropertyName(),
                            "address", address,
                            "propertyType", property.getPropertyType().name(),
                            "leaseStatus", lease.getLeaseStatus().name()
                    );
                })
                .distinct()
                .toList();

        return ResponseEntity.ok(rentedProperties);
    }
}
