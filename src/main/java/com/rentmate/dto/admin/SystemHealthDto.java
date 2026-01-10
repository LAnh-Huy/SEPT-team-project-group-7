package com.rentmate.dto.admin;

import java.time.LocalDateTime;

/**
 * DTO for system health metrics.
 */
public class SystemHealthDto {

    private double overallHealthScore;
    private String status; // HEALTHY, WARNING, CRITICAL
    private long databaseConnectionsActive;
    private long totalUsers;
    private long activeUsers;
    private double userActivityRate;
    private long pendingPayments;
    private long overduePayments;
    private long urgentMaintenanceRequests;
    private long unassignedMaintenanceRequests;
    private double paymentSuccessRate;
    private double maintenanceResolutionRate;
    private LocalDateTime lastCheckedAt;

    public SystemHealthDto() {
        this.lastCheckedAt = LocalDateTime.now();
    }

    // Calculate overall health score
    public void calculateHealthScore() {
        double score = 100.0;

        // Deduct for overdue payments (up to -20 points)
        if (overduePayments > 0) {
            score -= Math.min(overduePayments * 2, 20);
        }

        // Deduct for urgent maintenance (up to -15 points)
        if (urgentMaintenanceRequests > 0) {
            score -= Math.min(urgentMaintenanceRequests * 3, 15);
        }

        // Deduct for unassigned maintenance (up to -10 points)
        if (unassignedMaintenanceRequests > 0) {
            score -= Math.min(unassignedMaintenanceRequests * 2, 10);
        }

        // Bonus for good payment success rate
        if (paymentSuccessRate > 0.9) {
            score += 5;
        }

        // Bonus for good maintenance resolution rate
        if (maintenanceResolutionRate > 0.8) {
            score += 5;
        }

        this.overallHealthScore = Math.max(0, Math.min(100, score));

        // Set status based on score
        if (this.overallHealthScore >= 80) {
            this.status = "HEALTHY";
        } else if (this.overallHealthScore >= 50) {
            this.status = "WARNING";
        } else {
            this.status = "CRITICAL";
        }
    }

    // Getters and setters
    public double getOverallHealthScore() {
        return overallHealthScore;
    }

    public void setOverallHealthScore(double overallHealthScore) {
        this.overallHealthScore = overallHealthScore;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getDatabaseConnectionsActive() {
        return databaseConnectionsActive;
    }

    public void setDatabaseConnectionsActive(long databaseConnectionsActive) {
        this.databaseConnectionsActive = databaseConnectionsActive;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(long activeUsers) {
        this.activeUsers = activeUsers;
    }

    public double getUserActivityRate() {
        return userActivityRate;
    }

    public void setUserActivityRate(double userActivityRate) {
        this.userActivityRate = userActivityRate;
    }

    public long getPendingPayments() {
        return pendingPayments;
    }

    public void setPendingPayments(long pendingPayments) {
        this.pendingPayments = pendingPayments;
    }

    public long getOverduePayments() {
        return overduePayments;
    }

    public void setOverduePayments(long overduePayments) {
        this.overduePayments = overduePayments;
    }

    public long getUrgentMaintenanceRequests() {
        return urgentMaintenanceRequests;
    }

    public void setUrgentMaintenanceRequests(long urgentMaintenanceRequests) {
        this.urgentMaintenanceRequests = urgentMaintenanceRequests;
    }

    public long getUnassignedMaintenanceRequests() {
        return unassignedMaintenanceRequests;
    }

    public void setUnassignedMaintenanceRequests(long unassignedMaintenanceRequests) {
        this.unassignedMaintenanceRequests = unassignedMaintenanceRequests;
    }

    public double getPaymentSuccessRate() {
        return paymentSuccessRate;
    }

    public void setPaymentSuccessRate(double paymentSuccessRate) {
        this.paymentSuccessRate = paymentSuccessRate;
    }

    public double getMaintenanceResolutionRate() {
        return maintenanceResolutionRate;
    }

    public void setMaintenanceResolutionRate(double maintenanceResolutionRate) {
        this.maintenanceResolutionRate = maintenanceResolutionRate;
    }

    public LocalDateTime getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void setLastCheckedAt(LocalDateTime lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }
}
