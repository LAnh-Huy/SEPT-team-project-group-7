package com.rentmate.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.rentmate.models.Tenant;

// Service interface for tenant-specific business logic.
// Provides basic CRUD operations for tenant users.
//
// Tenants are renters who:
// - Search for available properties (PropertyService)
// - View property details and images
// - Submit maintenance requests (MaintenanceRequestService)
// - Pay rent (RentService)
// - Communicate with landlords (MessageService)
//
// Available operations:
// - getAllTenants: Fetch all tenant users (for admin or landlord views)
// - save: Create a new tenant account
// - update: Modify tenant information
//
// Note: This service is minimal since tenant operations are mostly handled through:
// - AuthController (registration/login)
// - UserService (profile management)
// - PropertyController (searching for rentals)
//
// This could be expanded with tenant-specific methods like:
// - getTenantLeaseInfo(tenantId) for current rental details
// - getTenantPaymentHistory(tenantId) for rent payment records
// - getTenantMaintenanceRequests(tenantId) for their submitted issues
//
// Related files:
// - TenantController.java (API endpoints)
// - Tenant.java (entity model)
// - TenantRepository.java (database queries)
@Service
public interface TenantService {

    // Get all tenants (admin view)
    List<Tenant> getAllTenants();

    // Create a new tenant
    Tenant save(Tenant entity);

    // Update tenant information
    Tenant update(Long id, Tenant entityDetials) throws Exception;
}
