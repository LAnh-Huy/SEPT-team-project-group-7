package com.rentmate.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.services.PropertyManagerService;

// Controller for property manager operations.
// Property managers oversee multiple properties, often managing them on behalf of landlords.
//
// Property managers have elevated permissions:
// - Can view and edit properties across multiple landlords
// - Manage tenants and leases
// - Handle maintenance requests
// - Generate reports
//
// This is currently a placeholder. Future endpoints will include:
// - GET /property-managers/{id}/properties - All properties they manage
// - GET /property-managers/{id}/tenants - All tenants across their properties
// - POST /property-managers/{id}/reports - Generate management reports
@RestController
public class PropertyManagerController {

    // Service layer for property manager business logic
    @Autowired
    private PropertyManagerService propertyManagerService;
}
