package com.rentmate.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for tenant marking rent as paid (PBI AB3).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPaymentRequest {
    private Long paymentId;
    private String paymentMethod;
    private String notes;
    // Proof of payment will be handled via multipart file upload
}
