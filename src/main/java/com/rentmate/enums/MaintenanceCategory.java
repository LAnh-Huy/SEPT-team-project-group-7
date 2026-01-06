package com.rentmate.enums;

/**
 * Categories for maintenance requests to help organize and route them appropriately.
 * Must match database ENUM: 'PLUMBING', 'ELECTRICAL', 'HVAC', 'APPLIANCE', 'STRUCTURAL', 'OTHER'
 */
public enum MaintenanceCategory {
    PLUMBING,       // Water leaks, faucets, toilets, pipes
    ELECTRICAL,     // Outlets, wiring, lighting
    HVAC,           // Heating, ventilation, air conditioning
    APPLIANCE,      // Refrigerator, stove, dishwasher, washer/dryer
    STRUCTURAL,     // Walls, floors, roof, foundation
    OTHER           // Miscellaneous issues
}
