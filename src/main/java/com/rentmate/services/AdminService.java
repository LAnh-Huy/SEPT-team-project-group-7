package com.rentmate.services;

import java.util.List;

import com.rentmate.dto.admin.*;

/**
 * Service interface for admin operations.
 * 
 * Provides comprehensive admin functionality including:
 * - Dashboard statistics and analytics
 * - User management (CRUD, activation, role changes)
 * - Property oversight
 * - Payment monitoring
 * - Maintenance request oversight
 * - System health monitoring
 */
public interface AdminService {

    // ========== DASHBOARD & ANALYTICS ==========

    /**
     * Get comprehensive dashboard statistics.
     * Includes user counts, property stats, payment summaries, and system health.
     */
    AdminDashboardStatsDto getDashboardStats();

    /**
     * Get revenue analytics for a specified period.
     * @param months Number of months to include (default 12)
     */
    List<MonthlyRevenueDto> getRevenueAnalytics(int months);

    /**
     * Get user growth analytics.
     * @param months Number of months to include (default 12)
     */
    List<MonthlyUserGrowthDto> getUserGrowthAnalytics(int months);

    // ========== USER MANAGEMENT ==========

    /**
     * Get all users with detailed information.
     * Includes property counts, lease counts for landlords.
     */
    List<AdminUserDto> getAllUsers();

    /**
     * Get users by role.
     */
    List<AdminUserDto> getUsersByRole(String role);

    /**
     * Get a single user by ID with full details.
     */
    AdminUserDto getUserById(Long userId);

    /**
     * Create a new user with specified role.
     * Admin can create users of any type.
     */
    AdminUserDto createUser(CreateUserRequest request);

    /**
     * Update user details.
     * Can update name, phone, role, active status.
     */
    AdminUserDto updateUser(Long userId, UpdateUserRequest request);

    /**
     * Deactivate a user (soft delete).
     * User data is preserved but they cannot log in.
     */
    void deactivateUser(Long userId);

    /**
     * Reactivate a previously deactivated user.
     */
    AdminUserDto reactivateUser(Long userId);

    /**
     * Permanently delete a user.
     * WARNING: This is irreversible and should be used carefully.
     */
    void deleteUser(Long userId);

    /**
     * Reset a user's password.
     * Admin can reset any user's password.
     */
    void resetUserPassword(Long userId, String newPassword);

    // ========== PROPERTY MANAGEMENT ==========

    /**
     * Get all properties with detailed admin information.
     */
    List<AdminPropertyDto> getAllProperties();

    /**
     * Get properties by status.
     */
    List<AdminPropertyDto> getPropertiesByStatus(String status);

    /**
     * Get a single property with full admin details.
     */
    AdminPropertyDto getPropertyById(Long propertyId);

    /**
     * Update property status (admin override).
     */
    AdminPropertyDto updatePropertyStatus(Long propertyId, String status);

    /**
     * Toggle property active status.
     */
    AdminPropertyDto togglePropertyActive(Long propertyId, boolean isActive);

    /**
     * Reassign property to different landlord.
     */
    AdminPropertyDto reassignPropertyLandlord(Long propertyId, Long newLandlordId);

    // ========== PAYMENT MANAGEMENT ==========

    /**
     * Get all payments with detailed information.
     */
    List<AdminPaymentDto> getAllPayments();

    /**
     * Get payments by status.
     */
    List<AdminPaymentDto> getPaymentsByStatus(String status);

    /**
     * Get overdue/late payments.
     */
    List<AdminPaymentDto> getOverduePayments();

    /**
     * Update payment status (admin override).
     */
    AdminPaymentDto updatePaymentStatus(Long paymentId, String status, String notes);

    // ========== MAINTENANCE MANAGEMENT ==========

    /**
     * Get all maintenance requests with detailed information.
     */
    List<AdminMaintenanceDto> getAllMaintenanceRequests();

    /**
     * Get maintenance requests by status.
     */
    List<AdminMaintenanceDto> getMaintenanceByStatus(String status);

    /**
     * Get urgent maintenance requests.
     */
    List<AdminMaintenanceDto> getUrgentMaintenanceRequests();

    /**
     * Update maintenance request status (admin override).
     */
    AdminMaintenanceDto updateMaintenanceStatus(Long requestId, String status, String notes);

    /**
     * Reassign maintenance request.
     */
    AdminMaintenanceDto reassignMaintenanceRequest(Long requestId, Long assignToUserId);

    // ========== SYSTEM OPERATIONS ==========

    /**
     * Get system health metrics.
     */
    SystemHealthDto getSystemHealth();

    /**
     * Get activity logs (recent system activity).
     */
    List<ActivityLogDto> getActivityLogs(int limit);
}
