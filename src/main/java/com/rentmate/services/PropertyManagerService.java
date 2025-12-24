package com.rentmate.services;

import org.springframework.stereotype.Service;

// Service interface for property manager business logic.
// Currently empty - property manager operations are handled through other services.
//
// Property managers are professionals hired by landlords to handle property operations.
// They have elevated permissions to:
// - View properties they manage (PropertyService)
// - Handle maintenance requests on behalf of landlords
// - Communicate with tenants (MessageService)
// - Process rent payments
// - Generate reports and analytics
//
// This interface could be expanded with methods like:
// - assignPropertyToManager(propertyId, managerId) to link properties
// - getManagedProperties(managerId) to fetch their portfolio
// - getManagerDashboard(managerId) for statistics and insights
// - generatePropertyReport(propertyId) for landlord reporting
//
// Related files:
// - PropertyManagerController.java (API endpoints)
// - PropertyManager.java (entity model)
@Service
public interface PropertyManagerService {

}
