package com.rentmate.dto.property;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for assigning a tenant to a property.
 * Creates a lease agreement and first payment record.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignTenantRequest {
    
    /**
     * Email of the tenant to assign.
     */
    private String tenantEmail;
    
    /**
     * Lease start date (defaults to today if not provided).
     */
    private LocalDate startDate;
    
    /**
     * Lease end date (defaults to 1 year from start if not provided).
     */
    private LocalDate endDate;
    
    /**
     * Day of month when rent is due (1-28, defaults to 1).
     */
    private Integer paymentDueDay;
    
    /**
     * Monthly rent amount (uses property rent if not provided).
     */
    private java.math.BigDecimal monthlyRent;
    
    /**
     * Security deposit amount (uses property deposit if not provided).
     */
    private java.math.BigDecimal securityDeposit;
}
