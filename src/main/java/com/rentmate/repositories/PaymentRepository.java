package com.rentmate.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rentmate.models.Payment;
import com.rentmate.models.Payment.PaymentStatus;

/**
 * Repository for Payment entity.
 * Provides database access for payment tracking operations.
 * 
 * Supports PBIs:
 * - PBI AB1: Tenant view Rent payment
 * - PBI AB5: Landlord marks rent as paid
 * - PBI AB9: Landlord get alerts for late payments
 * - PBI AB11: Landlord view all payment
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // ========== PENDING PAYMENTS BY STATUS ==========

    /**
     * Find all pending payments ordered by due date.
     * Used for payment reminder scheduler.
     */
    List<Payment> findByPaymentStatusOrderByPaymentDueDateAsc(PaymentStatus status);

    // ========== TENANT QUERIES ==========

    /**
     * Find all payments for a specific tenant, ordered by due date descending.
     * Used for PBI AB1: Tenant view Rent payment.
     */
    List<Payment> findByTenantUserIdOrderByPaymentDueDateDesc(Long tenantId);

    /**
     * Find pending payments for a tenant.
     * Used for showing upcoming payments.
     */
    List<Payment> findByTenantUserIdAndPaymentStatusOrderByPaymentDueDateAsc(Long tenantId, PaymentStatus status);

    /**
     * Count pending payments for a tenant.
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.tenant.userId = :tenantId AND p.paymentStatus = 'PENDING'")
    long countPendingByTenantId(@Param("tenantId") Long tenantId);

    /**
     * Calculate total amount paid by tenant.
     */
    @Query("SELECT COALESCE(SUM(p.paymentAmount), 0) FROM Payment p WHERE p.tenant.userId = :tenantId AND p.paymentStatus = 'PAID'")
    java.math.BigDecimal sumPaidByTenantId(@Param("tenantId") Long tenantId);

    /**
     * Calculate total pending amount for tenant.
     */
    @Query("SELECT COALESCE(SUM(p.paymentAmount), 0) FROM Payment p WHERE p.tenant.userId = :tenantId AND p.paymentStatus = 'PENDING'")
    java.math.BigDecimal sumPendingByTenantId(@Param("tenantId") Long tenantId);

    // ========== LANDLORD QUERIES ==========

    /**
     * Find all payments for a specific landlord, ordered by due date descending.
     * Used for PBI AB11: Landlord view all payment.
     */
    List<Payment> findByLandlordUserIdOrderByPaymentDueDateDesc(Long landlordId);

    /**
     * Find payments by landlord and status.
     */
    List<Payment> findByLandlordUserIdAndPaymentStatusOrderByPaymentDueDateAsc(Long landlordId, PaymentStatus status);

    /**
     * Count pending payments for a landlord.
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.landlord.userId = :landlordId AND p.paymentStatus = 'PENDING'")
    long countPendingByLandlordId(@Param("landlordId") Long landlordId);

    /**
     * Count late payments for a landlord.
     * Used for PBI AB9: Landlord get alerts for late payments.
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.landlord.userId = :landlordId AND p.paymentStatus = 'LATE'")
    long countLateByLandlordId(@Param("landlordId") Long landlordId);

    /**
     * Find overdue payments (pending and past due date).
     * Used for generating late payment alerts.
     */
    @Query("SELECT p FROM Payment p WHERE p.landlord.userId = :landlordId AND p.paymentStatus = 'PENDING' AND p.paymentDueDate < :today")
    List<Payment> findOverdueByLandlordId(@Param("landlordId") Long landlordId, @Param("today") LocalDate today);

    /**
     * Find payments that are overdue by more than X days (for late alerts).
     * Used for PBI AB9: Landlord get alerts for late payments (3+ days).
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentStatus = 'PENDING' AND p.paymentDueDate <= :thresholdDate")
    List<Payment> findLatePaymentsByThreshold(@Param("thresholdDate") LocalDate thresholdDate);

    /**
     * Calculate total amount collected by landlord.
     */
    @Query("SELECT COALESCE(SUM(p.paymentAmount), 0) FROM Payment p WHERE p.landlord.userId = :landlordId AND p.paymentStatus = 'PAID'")
    java.math.BigDecimal sumPaidByLandlordId(@Param("landlordId") Long landlordId);

    /**
     * Calculate total pending amount for landlord.
     */
    @Query("SELECT COALESCE(SUM(p.paymentAmount), 0) FROM Payment p WHERE p.landlord.userId = :landlordId AND p.paymentStatus = 'PENDING'")
    java.math.BigDecimal sumPendingByLandlordId(@Param("landlordId") Long landlordId);

    /**
     * Calculate amount collected by landlord in a specific month.
     */
    @Query("SELECT COALESCE(SUM(p.paymentAmount), 0) FROM Payment p WHERE p.landlord.userId = :landlordId AND p.paymentStatus = 'PAID' AND p.paymentDate >= :startDate AND p.paymentDate <= :endDate")
    java.math.BigDecimal sumPaidByLandlordIdAndDateRange(@Param("landlordId") Long landlordId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // ========== LEASE QUERIES ==========

    /**
     * Find all payments for a specific lease.
     */
    List<Payment> findByLeaseLeaseIdOrderByPaymentDueDateDesc(Long leaseId);

    /**
     * Find pending payments for a specific lease.
     * Used when removing a tenant to delete unpaid payments.
     */
    List<Payment> findByLeaseLeaseIdAndPaymentStatus(Long leaseId, PaymentStatus status);

    /**
     * Delete all pending payments for a lease.
     * Used when a tenant is removed before lease completion.
     */
    @Modifying
    @Query("DELETE FROM Payment p WHERE p.lease.leaseId = :leaseId AND p.paymentStatus = :status")
    void deleteByLeaseIdAndStatus(@Param("leaseId") Long leaseId, @Param("status") PaymentStatus status);

    // ========== PROPERTY QUERIES ==========

    /**
     * Find all payments for a specific property via lease.
     */
    @Query("SELECT p FROM Payment p WHERE p.lease.property.propertyId = :propertyId ORDER BY p.paymentDueDate DESC")
    List<Payment> findByPropertyId(@Param("propertyId") Long propertyId);
}
