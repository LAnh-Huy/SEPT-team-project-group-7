package com.rentmate.services;

import org.springframework.stereotype.Service;

// Service interface for landlord-specific business logic.
// Currently empty - landlord operations are handled through other services.
//
// Landlords are property owners who:
// - Create property listings (PropertyService)
// - Manage tenants
// - Handle maintenance requests (MaintenanceRequestService)
// - Receive rent payments (RentService)
// - Communicate with tenants (MessageService)
//
// This interface could be expanded with landlord-specific methods like:
// - getLandlordDashboardData(Long landlordId) for dashboard statistics
// - getLandlordProperties(Long landlordId) to fetch their property portfolio
// - getLandlordEarnings(Long landlordId) for financial reports
// - verifyLandlordOwnership(Long landlordId, Long propertyId) for access control
//
// Related files:
// - LandlordController.java (API endpoints)
// - Landlord.java (entity model)
@Service
public interface LandlordService {

}
