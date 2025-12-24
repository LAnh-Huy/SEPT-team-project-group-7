package com.rentmate.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.services.LandlordService;

// Controller for landlord-specific operations.
// This is currently a placeholder that will be expanded to handle landlord actions like:
// - Viewing their properties
// - Managing tenants
// - Reviewing applications
// - Handling maintenance requests for their properties
//
// The LandlordService contains the business logic for these operations.
// Most landlord functionality is currently handled through PropertyController and other specialized controllers.
@RestController
@RequestMapping(value = "/landlords")
public class LandlordController {

    // Service layer that handles landlord business logic
    @Autowired
    private LandlordService landlordService;
}
