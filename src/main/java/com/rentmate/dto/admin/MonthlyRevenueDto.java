package com.rentmate.dto.admin;

import java.math.BigDecimal;

/**
 * DTO for monthly revenue analytics.
 */
public class MonthlyRevenueDto {

    private int year;
    private int month;
    private String monthName;
    private BigDecimal totalRevenue;
    private BigDecimal collectedRevenue;
    private BigDecimal pendingRevenue;
    private long paymentCount;
    private long paidCount;
    private long pendingCount;
    private long lateCount;

    public MonthlyRevenueDto() {
    }

    public MonthlyRevenueDto(int year, int month, String monthName) {
        this.year = year;
        this.month = month;
        this.monthName = monthName;
        this.totalRevenue = BigDecimal.ZERO;
        this.collectedRevenue = BigDecimal.ZERO;
        this.pendingRevenue = BigDecimal.ZERO;
    }

    // Getters and setters
    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public String getMonthName() {
        return monthName;
    }

    public void setMonthName(String monthName) {
        this.monthName = monthName;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getCollectedRevenue() {
        return collectedRevenue;
    }

    public void setCollectedRevenue(BigDecimal collectedRevenue) {
        this.collectedRevenue = collectedRevenue;
    }

    public BigDecimal getPendingRevenue() {
        return pendingRevenue;
    }

    public void setPendingRevenue(BigDecimal pendingRevenue) {
        this.pendingRevenue = pendingRevenue;
    }

    public long getPaymentCount() {
        return paymentCount;
    }

    public void setPaymentCount(long paymentCount) {
        this.paymentCount = paymentCount;
    }

    public long getPaidCount() {
        return paidCount;
    }

    public void setPaidCount(long paidCount) {
        this.paidCount = paidCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public long getLateCount() {
        return lateCount;
    }

    public void setLateCount(long lateCount) {
        this.lateCount = lateCount;
    }
}
