package com.rentmate.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.models.Tenant;
import com.rentmate.services.TenantService;

import jakarta.validation.Valid;

// Controller for tenant-related operations.
// Tenants are users who search for and rent properties.
//
// This controller handles:
// - Creating new tenant accounts (though most registration goes through AuthController)
// - Retrieving list of all tenants (for admin/landlord views)
// - Future: updating tenant profiles, viewing rental history
//
// Note: Most tenant functionality (searching properties, sending messages) is handled
// by other controllers like PropertyController and MessageController.
@RestController
public class TenantController {

    // Service that contains tenant-related business logic
    @Autowired
    private TenantService tenantService;

    // Creates a new tenant user in the system
    // The tenant data is validated before being saved
    @PostMapping
    public ResponseEntity<Tenant> createUser(@RequestBody @Valid Tenant tenant) {
        return ResponseEntity.ok(tenantService.save(tenant));
    }

    // Retrieves a list of all tenants in the system
    // Useful for admin dashboards or landlord views
    @GetMapping
    public ResponseEntity<List<Tenant>> getAllTenants() {
        return ResponseEntity.ok(tenantService.getAllTenants());
    }

    // Future feature: Update tenant profile
    // Currently commented out, will be implemented later
    /* 
    @PutMapping("/profile")
    public ResponseEntity<> putMethodName(@PathVariable String id, @RequestBody String entity) {
        //TODO: process PUT request
        
        return entity;
    }*/
}
