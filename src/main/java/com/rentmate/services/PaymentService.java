package com.rentmate.services;

import java.util.List;

import com.rentmate.dto.payment.PaymentDto;
import com.rentmate.dto.payment.PaymentSummaryDto;

/**
 * Service interface for payment operations.
 * 
 * Implements functionality for:
 * - PBI AB1: Tenant view Rent payment
 * - PBI AB3: Tenant confirms rent payment
 * - PBI AB5: Landlord marks rent as paid
 * - PBI AB9: Landlord get alerts for late payments
 * - PBI AB10: Landlord view Proof of Payment
 * - PBI AB11: Landlord view all payment
 */
public interface PaymentService {

    // ========== TENANT OPERATIONS ==========

    /**
     * Get all payments for the current tenant.
     * PBI AB1: Tenant view Rent payment.
     */
    List<PaymentDto> getTenantPayments(String tenantEmail);

    /**
     * Get pending payments for the current tenant.
     */
    List<PaymentDto> getTenantPendingPayments(String tenantEmail);

    /**
     * Get payment summary for tenant.
     * PBI AB1: Shows total rent due, payment history.
     */
    PaymentSummaryDto getTenantPaymentSummary(String tenantEmail);

    /**
     * Tenant confirms payment (marks as paid).
     * PBI AB3: Tenant confirms rent payment.
     * 
     * @param paymentId The payment ID
     * @param tenantEmail The tenant's email for validation
     * @param paymentMethod The payment method used
     * @param notes Optional notes
     * @return Updated payment DTO
     */
    PaymentDto confirmPayment(Long paymentId, String tenantEmail, String paymentMethod, String notes);

    /**
     * Upload proof of payment.
     * PBI AB3: Tenant confirms rent payment with optional proof upload.
     */
    PaymentDto uploadProofOfPayment(Long paymentId, String tenantEmail, byte[] fileData, String fileName);

    // ========== LANDLORD OPERATIONS ==========

    /**
     * Get all payments for the current landlord.
     * PBI AB11: Landlord view all payment.
     */
    List<PaymentDto> getLandlordPayments(String landlordEmail);

    /**
     * Get payments by tenant for a landlord.
     * PBI AB11: Landlord view all payments for a specific tenant.
     */
    List<PaymentDto> getLandlordPaymentsByTenant(String landlordEmail, Long tenantId);

    /**
     * Get pending payments for the current landlord.
     */
    List<PaymentDto> getLandlordPendingPayments(String landlordEmail);

    /**
     * Get overdue payments for the current landlord.
     * PBI AB9: Landlord get alerts for late payments.
     */
    List<PaymentDto> getLandlordOverduePayments(String landlordEmail);

    /**
     * Get late payments (overdue by 3+ days).
     * PBI AB9: Landlord get alerts for late payments.
     */
    List<PaymentDto> getLandlordLatePayments(String landlordEmail);

    /**
     * Get payment summary for landlord.
     * PBI AB11: Shows total collected, pending, overdue.
     */
    PaymentSummaryDto getLandlordPaymentSummary(String landlordEmail);

    /**
     * Landlord marks payment as received.
     * PBI AB5: Landlord marks rent as paid.
     */
    PaymentDto markPaymentAsPaid(Long paymentId, String landlordEmail, String notes);

    /**
     * Landlord marks payment as late.
     */
    PaymentDto markPaymentAsLate(Long paymentId, String landlordEmail);

    // ========== COMMON OPERATIONS ==========

    /**
     * Get payment by ID.
     */
    PaymentDto getPaymentById(Long paymentId);

    /**
     * Count late payments for landlord alerts.
     */
    long countLatePayments(String landlordEmail);

    /**
     * Count overdue payments for landlord alerts.
     */
    long countOverduePayments(String landlordEmail);
}
