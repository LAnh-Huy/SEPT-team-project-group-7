package com.rentmate.dto.payment;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for payment summary statistics.
 * Used by both tenant (PBI AB1) and landlord (PBI AB11) dashboards.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentSummaryDto {
    private BigDecimal totalPaid;
    private BigDecimal totalPending;
    private BigDecimal thisMonthAmount;
    private long paidCount;
    private long pendingCount;
    private long lateCount;
    private long overdueCount;
}
