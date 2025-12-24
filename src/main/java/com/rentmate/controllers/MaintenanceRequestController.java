package com.rentmate.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Controller for handling maintenance requests.
// This allows tenants to report issues with their rental properties, and landlords to manage and respond to them.
//
// Flow of maintenance requests in the app:
// 1. Tenant reports an issue (broken appliance, leak, etc.) through the maintenance form
// 2. Request is saved to the database with status "PENDING"
// 3. Landlord or property manager sees the request in their dashboard
// 4. They can update the status (IN_PROGRESS, COMPLETED) and add notes
// 5. Tenant gets notified of status changes
//
// This is currently a placeholder and will be expanded with endpoints like:
// - POST /maintenancerequests - Create new maintenance request
// - GET /maintenancerequests/tenant/{id} - Get requests for a tenant
// - GET /maintenancerequests/property/{id} - Get requests for a property
// - PUT /maintenancerequests/{id} - Update request status
@RestController
@RequestMapping(value = "/maitenancerequests")
public class MaintenanceRequestController {

}
