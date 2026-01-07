package com.rentmate.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.rentmate.models.Payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for payment response data.
 * Used by tenant to view rent payments (PBI AB1).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    private Long paymentId;
    private Long leaseId;
    private Long tenantId;
    private String tenantName;
    private String tenantEmail;
    private Long landlordId;
    private String landlordName;
    private Long propertyId;
    private String propertyName;
    private String propertyAddress;
    private BigDecimal paymentAmount;
    private LocalDate paymentDate;
    private LocalDate paymentDueDate;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionReference;
    private String notes;
    private String proofOfPaymentUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private long daysOverdue;
    private boolean isOverdue;

    /**
     * Convert Payment entity to PaymentDto.
     */
    public static PaymentDto fromEntity(Payment payment) {
        if (payment == null) {
            return null;
        }

        return PaymentDto.builder()
                .paymentId(payment.getPaymentId())
                .leaseId(payment.getLease() != null ? payment.getLease().getLeaseId() : null)
                .tenantId(payment.getTenant() != null ? payment.getTenant().getUserId() : null)
                .tenantName(payment.getTenant() != null ? 
                    (payment.getTenant().getFirstName() + " " + payment.getTenant().getLastName()).trim() : null)
                .tenantEmail(payment.getTenant() != null ? payment.getTenant().getEmail() : null)
                .landlordId(payment.getLandlord() != null ? payment.getLandlord().getUserId() : null)
                .landlordName(payment.getLandlord() != null ? 
                    (payment.getLandlord().getFirstName() + " " + payment.getLandlord().getLastName()).trim() : null)
                .propertyId(payment.getLease() != null && payment.getLease().getProperty() != null ? 
                    payment.getLease().getProperty().getPropertyId() : null)
                .propertyName(payment.getLease() != null && payment.getLease().getProperty() != null ? 
                    payment.getLease().getProperty().getPropertyName() : null)
                .propertyAddress(payment.getLease() != null && payment.getLease().getProperty() != null ? 
                    payment.getLease().getProperty().getAddressLine1() : null)
                .paymentAmount(payment.getPaymentAmount())
                .paymentDate(payment.getPaymentDate())
                .paymentDueDate(payment.getPaymentDueDate())
                .paymentMethod(payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : null)
                .paymentStatus(payment.getPaymentStatus() != null ? payment.getPaymentStatus().name() : null)
                .transactionReference(payment.getTransactionReference())
                .notes(payment.getNotes())
                .proofOfPaymentUrl(payment.getProofOfPaymentUrl())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .daysOverdue(payment.getDaysOverdue())
                .isOverdue(payment.isOverdue())
                .build();
    }
}
