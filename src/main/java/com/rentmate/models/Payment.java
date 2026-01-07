package com.rentmate.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity representing a rent payment record.
 * 
 * Tracks individual rent payments made by tenants to landlords.
 * Each payment is linked to a lease agreement.
 * 
 * Key fields:
 * - paymentAmount: the amount paid
 * - paymentDate: when the payment was made (null if pending)
 * - paymentDueDate: when the payment was due
 * - paymentStatus: PAID, PENDING, LATE, or FAILED
 * - paymentMethod: CASH, BANK_TRANSFER, CREDIT_CARD, CHECK, or OTHER
 * 
 * Related PBIs:
 * - PBI AB1: Tenant view Rent payment
 * - PBI AB3: Tenant confirms rent payment
 * - PBI AB5: Landlord marks rent as paid
 * - PBI AB11: Landlord view all payment
 */
@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @ManyToOne
    @JoinColumn(name = "lease_id", nullable = false)
    private LeaseAgreement lease;

    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;

    @ManyToOne
    @JoinColumn(name = "landlord_id", nullable = false)
    private User landlord;

    @Column(name = "payment_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal paymentAmount;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Column(name = "payment_due_date", nullable = false)
    private LocalDate paymentDueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "transaction_reference", length = 100)
    private String transactionReference;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Proof of payment file path (for PBI AB10)
    @Column(name = "proof_of_payment_url", length = 500)
    private String proofOfPaymentUrl;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PaymentMethod {
        CASH,
        BANK_TRANSFER,
        CREDIT_CARD,
        CHECK,
        OTHER
    }

    public enum PaymentStatus {
        PAID,
        PENDING,
        LATE,
        FAILED
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Check if the payment is overdue.
     * A payment is overdue if it's not paid and the due date has passed.
     */
    public boolean isOverdue() {
        return paymentStatus != PaymentStatus.PAID && 
               paymentDueDate != null && 
               LocalDate.now().isAfter(paymentDueDate);
    }

    /**
     * Calculate days overdue.
     * Returns 0 if not overdue.
     */
    public long getDaysOverdue() {
        if (!isOverdue()) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(paymentDueDate, LocalDate.now());
    }
}
