package com.rentmate.enums;

// Indicates the priority or urgency level for items like maintenance requests or issues.
// LOW - Minor issues that can wait (cosmetic problems, non-essential repairs)
// MEDIUM - Issues that should be addressed soon (leaking faucet, broken appliance)
// HIGH - Problems requiring immediate attention (no heat in winter, major leak, safety hazards)
// URGENT - Critical issues needing immediate resolution (fire, flooding, no electricity)

public enum AttentionLevel {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}