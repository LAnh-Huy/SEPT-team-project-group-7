package com.rentmate.dto.admin;

import java.math.BigDecimal;

/**
 * DTO for admin dashboard statistics.
 * Provides system-wide overview data for the admin panel.
 */
public class AdminDashboardStatsDto {

    // User statistics
    private long totalUsers;
    private long totalTenants;
    private long totalLandlords;
    private long totalPropertyManagers;
    private long totalAdmins;
    private long activeUsers;
    private long inactiveUsers;

    // Property statistics
    private long totalProperties;
    private long availableProperties;
    private long rentedProperties;
    private long maintenanceProperties;
    private long unavailableProperties;

    // Lease statistics
    private long totalLeases;
    private long activeLeases;
    private long pendingLeases;
    private long expiredLeases;

    // Payment statistics
    private long totalPayments;
    private long paidPayments;
    private long pendingPayments;
    private long latePayments;
    private BigDecimal totalRevenue;
    private BigDecimal pendingRevenue;

    // Maintenance statistics
    private long totalMaintenanceRequests;
    private long submittedRequests;
    private long inProgressRequests;
    private long completedRequests;
    private long urgentRequests;

    // System health metrics
    private double systemHealthScore;
    private double userGrowthPercentage;
    private double revenueGrowthPercentage;

    public AdminDashboardStatsDto() {
    }

    // User getters and setters
    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalTenants() {
        return totalTenants;
    }

    public void setTotalTenants(long totalTenants) {
        this.totalTenants = totalTenants;
    }

    public long getTotalLandlords() {
        return totalLandlords;
    }

    public void setTotalLandlords(long totalLandlords) {
        this.totalLandlords = totalLandlords;
    }

    public long getTotalPropertyManagers() {
        return totalPropertyManagers;
    }

    public void setTotalPropertyManagers(long totalPropertyManagers) {
        this.totalPropertyManagers = totalPropertyManagers;
    }

    public long getTotalAdmins() {
        return totalAdmins;
    }

    public void setTotalAdmins(long totalAdmins) {
        this.totalAdmins = totalAdmins;
    }

    public long getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(long activeUsers) {
        this.activeUsers = activeUsers;
    }

    public long getInactiveUsers() {
        return inactiveUsers;
    }

    public void setInactiveUsers(long inactiveUsers) {
        this.inactiveUsers = inactiveUsers;
    }

    // Property getters and setters
    public long getTotalProperties() {
        return totalProperties;
    }

    public void setTotalProperties(long totalProperties) {
        this.totalProperties = totalProperties;
    }

    public long getAvailableProperties() {
        return availableProperties;
    }

    public void setAvailableProperties(long availableProperties) {
        this.availableProperties = availableProperties;
    }

    public long getRentedProperties() {
        return rentedProperties;
    }

    public void setRentedProperties(long rentedProperties) {
        this.rentedProperties = rentedProperties;
    }

    public long getMaintenanceProperties() {
        return maintenanceProperties;
    }

    public void setMaintenanceProperties(long maintenanceProperties) {
        this.maintenanceProperties = maintenanceProperties;
    }

    public long getUnavailableProperties() {
        return unavailableProperties;
    }

    public void setUnavailableProperties(long unavailableProperties) {
        this.unavailableProperties = unavailableProperties;
    }

    // Lease getters and setters
    public long getTotalLeases() {
        return totalLeases;
    }

    public void setTotalLeases(long totalLeases) {
        this.totalLeases = totalLeases;
    }

    public long getActiveLeases() {
        return activeLeases;
    }

    public void setActiveLeases(long activeLeases) {
        this.activeLeases = activeLeases;
    }

    public long getPendingLeases() {
        return pendingLeases;
    }

    public void setPendingLeases(long pendingLeases) {
        this.pendingLeases = pendingLeases;
    }

    public long getExpiredLeases() {
        return expiredLeases;
    }

    public void setExpiredLeases(long expiredLeases) {
        this.expiredLeases = expiredLeases;
    }

    // Payment getters and setters
    public long getTotalPayments() {
        return totalPayments;
    }

    public void setTotalPayments(long totalPayments) {
        this.totalPayments = totalPayments;
    }

    public long getPaidPayments() {
        return paidPayments;
    }

    public void setPaidPayments(long paidPayments) {
        this.paidPayments = paidPayments;
    }

    public long getPendingPayments() {
        return pendingPayments;
    }

    public void setPendingPayments(long pendingPayments) {
        this.pendingPayments = pendingPayments;
    }

    public long getLatePayments() {
        return latePayments;
    }

    public void setLatePayments(long latePayments) {
        this.latePayments = latePayments;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getPendingRevenue() {
        return pendingRevenue;
    }

    public void setPendingRevenue(BigDecimal pendingRevenue) {
        this.pendingRevenue = pendingRevenue;
    }

    // Maintenance getters and setters
    public long getTotalMaintenanceRequests() {
        return totalMaintenanceRequests;
    }

    public void setTotalMaintenanceRequests(long totalMaintenanceRequests) {
        this.totalMaintenanceRequests = totalMaintenanceRequests;
    }

    public long getSubmittedRequests() {
        return submittedRequests;
    }

    public void setSubmittedRequests(long submittedRequests) {
        this.submittedRequests = submittedRequests;
    }

    public long getInProgressRequests() {
        return inProgressRequests;
    }

    public void setInProgressRequests(long inProgressRequests) {
        this.inProgressRequests = inProgressRequests;
    }

    public long getCompletedRequests() {
        return completedRequests;
    }

    public void setCompletedRequests(long completedRequests) {
        this.completedRequests = completedRequests;
    }

    public long getUrgentRequests() {
        return urgentRequests;
    }

    public void setUrgentRequests(long urgentRequests) {
        this.urgentRequests = urgentRequests;
    }

    // System health getters and setters
    public double getSystemHealthScore() {
        return systemHealthScore;
    }

    public void setSystemHealthScore(double systemHealthScore) {
        this.systemHealthScore = systemHealthScore;
    }

    public double getUserGrowthPercentage() {
        return userGrowthPercentage;
    }

    public void setUserGrowthPercentage(double userGrowthPercentage) {
        this.userGrowthPercentage = userGrowthPercentage;
    }

    public double getRevenueGrowthPercentage() {
        return revenueGrowthPercentage;
    }

    public void setRevenueGrowthPercentage(double revenueGrowthPercentage) {
        this.revenueGrowthPercentage = revenueGrowthPercentage;
    }
}
