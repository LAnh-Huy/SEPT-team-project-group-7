package com.rentmate.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rentmate.dto.admin.*;
import com.rentmate.services.AdminService;

/**
 * REST Controller for admin operations.
 * 
 * Provides comprehensive admin functionality including:
 * - Dashboard statistics and analytics
 * - User management (CRUD, activation, role changes)
 * - Property oversight and management
 * - Payment monitoring and management
 * - Maintenance request oversight
 * - System health monitoring
 * 
 * All endpoints are prefixed with /api/admin
 * In production, these should be protected with admin role authorization.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ========== DASHBOARD & ANALYTICS ==========

    /**
     * Get comprehensive dashboard statistics.
     * GET /api/admin/dashboard/stats
     */
    @GetMapping("/dashboard/stats")
    public ResponseEntity<AdminDashboardStatsDto> getDashboardStats() {
        try {
            AdminDashboardStatsDto stats = adminService.getDashboardStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get revenue analytics for the specified number of months.
     * GET /api/admin/analytics/revenue?months=12
     */
    @GetMapping("/analytics/revenue")
    public ResponseEntity<List<MonthlyRevenueDto>> getRevenueAnalytics(
            @RequestParam(defaultValue = "12") int months) {
        try {
            List<MonthlyRevenueDto> analytics = adminService.getRevenueAnalytics(months);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get user growth analytics.
     * GET /api/admin/analytics/user-growth?months=12
     */
    @GetMapping("/analytics/user-growth")
    public ResponseEntity<List<MonthlyUserGrowthDto>> getUserGrowthAnalytics(
            @RequestParam(defaultValue = "12") int months) {
        try {
            List<MonthlyUserGrowthDto> analytics = adminService.getUserGrowthAnalytics(months);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== USER MANAGEMENT ==========

    /**
     * Get all users.
     * GET /api/admin/users
     */
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserDto>> getAllUsers() {
        try {
            List<AdminUserDto> users = adminService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get users by role.
     * GET /api/admin/users/role/{role}
     */
    @GetMapping("/users/role/{role}")
    public ResponseEntity<List<AdminUserDto>> getUsersByRole(@PathVariable String role) {
        try {
            List<AdminUserDto> users = adminService.getUsersByRole(role);
            return ResponseEntity.ok(users);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get a single user by ID.
     * GET /api/admin/users/{userId}
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<AdminUserDto> getUserById(@PathVariable Long userId) {
        try {
            AdminUserDto user = adminService.getUserById(userId);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Create a new user.
     * POST /api/admin/users
     */
    @PostMapping("/users")
    public ResponseEntity<AdminUserDto> createUser(@RequestBody CreateUserRequest request) {
        try {
            AdminUserDto user = adminService.createUser(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(user);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update a user.
     * PUT /api/admin/users/{userId}
     */
    @PutMapping("/users/{userId}")
    public ResponseEntity<AdminUserDto> updateUser(
            @PathVariable Long userId,
            @RequestBody UpdateUserRequest request) {
        try {
            AdminUserDto user = adminService.updateUser(userId, request);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Deactivate a user (soft delete).
     * POST /api/admin/users/{userId}/deactivate
     */
    @PostMapping("/users/{userId}/deactivate")
    public ResponseEntity<Map<String, String>> deactivateUser(@PathVariable Long userId) {
        try {
            adminService.deactivateUser(userId);
            return ResponseEntity.ok(Map.of("message", "User deactivated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Reactivate a user.
     * POST /api/admin/users/{userId}/reactivate
     */
    @PostMapping("/users/{userId}/reactivate")
    public ResponseEntity<AdminUserDto> reactivateUser(@PathVariable Long userId) {
        try {
            AdminUserDto user = adminService.reactivateUser(userId);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete a user permanently.
     * DELETE /api/admin/users/{userId}
     */
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long userId) {
        try {
            adminService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Reset a user's password.
     * POST /api/admin/users/{userId}/reset-password
     */
    @PostMapping("/users/{userId}/reset-password")
    public ResponseEntity<Map<String, String>> resetUserPassword(
            @PathVariable Long userId,
            @RequestBody Map<String, String> request) {
        try {
            String newPassword = request.get("password");
            if (newPassword == null || newPassword.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Password is required"));
            }
            adminService.resetUserPassword(userId, newPassword);
            return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== PROPERTY MANAGEMENT ==========

    /**
     * Get all properties.
     * GET /api/admin/properties
     */
    @GetMapping("/properties")
    public ResponseEntity<List<AdminPropertyDto>> getAllProperties() {
        try {
            List<AdminPropertyDto> properties = adminService.getAllProperties();
            return ResponseEntity.ok(properties);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get properties by status.
     * GET /api/admin/properties/status/{status}
     */
    @GetMapping("/properties/status/{status}")
    public ResponseEntity<List<AdminPropertyDto>> getPropertiesByStatus(@PathVariable String status) {
        try {
            List<AdminPropertyDto> properties = adminService.getPropertiesByStatus(status);
            return ResponseEntity.ok(properties);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get a single property by ID.
     * GET /api/admin/properties/{propertyId}
     */
    @GetMapping("/properties/{propertyId}")
    public ResponseEntity<AdminPropertyDto> getPropertyById(@PathVariable Long propertyId) {
        try {
            AdminPropertyDto property = adminService.getPropertyById(propertyId);
            return ResponseEntity.ok(property);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update property status.
     * PUT /api/admin/properties/{propertyId}/status
     */
    @PutMapping("/properties/{propertyId}/status")
    public ResponseEntity<AdminPropertyDto> updatePropertyStatus(
            @PathVariable Long propertyId,
            @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            if (status == null) {
                return ResponseEntity.badRequest().build();
            }
            AdminPropertyDto property = adminService.updatePropertyStatus(propertyId, status);
            return ResponseEntity.ok(property);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Toggle property active status.
     * PUT /api/admin/properties/{propertyId}/active
     */
    @PutMapping("/properties/{propertyId}/active")
    public ResponseEntity<AdminPropertyDto> togglePropertyActive(
            @PathVariable Long propertyId,
            @RequestBody Map<String, Boolean> request) {
        try {
            Boolean isActive = request.get("isActive");
            if (isActive == null) {
                return ResponseEntity.badRequest().build();
            }
            AdminPropertyDto property = adminService.togglePropertyActive(propertyId, isActive);
            return ResponseEntity.ok(property);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Reassign property to different landlord.
     * PUT /api/admin/properties/{propertyId}/reassign
     */
    @PutMapping("/properties/{propertyId}/reassign")
    public ResponseEntity<AdminPropertyDto> reassignPropertyLandlord(
            @PathVariable Long propertyId,
            @RequestBody Map<String, Long> request) {
        try {
            Long newLandlordId = request.get("landlordId");
            if (newLandlordId == null) {
                return ResponseEntity.badRequest().build();
            }
            AdminPropertyDto property = adminService.reassignPropertyLandlord(propertyId, newLandlordId);
            return ResponseEntity.ok(property);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== PAYMENT MANAGEMENT ==========

    /**
     * Get all payments.
     * GET /api/admin/payments
     */
    @GetMapping("/payments")
    public ResponseEntity<List<AdminPaymentDto>> getAllPayments() {
        try {
            List<AdminPaymentDto> payments = adminService.getAllPayments();
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get payments by status.
     * GET /api/admin/payments/status/{status}
     */
    @GetMapping("/payments/status/{status}")
    public ResponseEntity<List<AdminPaymentDto>> getPaymentsByStatus(@PathVariable String status) {
        try {
            List<AdminPaymentDto> payments = adminService.getPaymentsByStatus(status);
            return ResponseEntity.ok(payments);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get overdue payments.
     * GET /api/admin/payments/overdue
     */
    @GetMapping("/payments/overdue")
    public ResponseEntity<List<AdminPaymentDto>> getOverduePayments() {
        try {
            List<AdminPaymentDto> payments = adminService.getOverduePayments();
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update payment status.
     * PUT /api/admin/payments/{paymentId}/status
     */
    @PutMapping("/payments/{paymentId}/status")
    public ResponseEntity<AdminPaymentDto> updatePaymentStatus(
            @PathVariable Long paymentId,
            @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            String notes = request.get("notes");
            if (status == null) {
                return ResponseEntity.badRequest().build();
            }
            AdminPaymentDto payment = adminService.updatePaymentStatus(paymentId, status, notes);
            return ResponseEntity.ok(payment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== MAINTENANCE MANAGEMENT ==========

    /**
     * Get all maintenance requests.
     * GET /api/admin/maintenance
     */
    @GetMapping("/maintenance")
    public ResponseEntity<List<AdminMaintenanceDto>> getAllMaintenanceRequests() {
        try {
            List<AdminMaintenanceDto> requests = adminService.getAllMaintenanceRequests();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get maintenance requests by status.
     * GET /api/admin/maintenance/status/{status}
     */
    @GetMapping("/maintenance/status/{status}")
    public ResponseEntity<List<AdminMaintenanceDto>> getMaintenanceByStatus(@PathVariable String status) {
        try {
            List<AdminMaintenanceDto> requests = adminService.getMaintenanceByStatus(status);
            return ResponseEntity.ok(requests);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get urgent maintenance requests.
     * GET /api/admin/maintenance/urgent
     */
    @GetMapping("/maintenance/urgent")
    public ResponseEntity<List<AdminMaintenanceDto>> getUrgentMaintenanceRequests() {
        try {
            List<AdminMaintenanceDto> requests = adminService.getUrgentMaintenanceRequests();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update maintenance request status.
     * PUT /api/admin/maintenance/{requestId}/status
     */
    @PutMapping("/maintenance/{requestId}/status")
    public ResponseEntity<AdminMaintenanceDto> updateMaintenanceStatus(
            @PathVariable Long requestId,
            @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            String notes = request.get("notes");
            if (status == null) {
                return ResponseEntity.badRequest().build();
            }
            AdminMaintenanceDto maintenanceRequest = adminService.updateMaintenanceStatus(requestId, status, notes);
            return ResponseEntity.ok(maintenanceRequest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Reassign maintenance request.
     * PUT /api/admin/maintenance/{requestId}/reassign
     */
    @PutMapping("/maintenance/{requestId}/reassign")
    public ResponseEntity<AdminMaintenanceDto> reassignMaintenanceRequest(
            @PathVariable Long requestId,
            @RequestBody Map<String, Long> request) {
        try {
            Long assignToUserId = request.get("assignToUserId");
            AdminMaintenanceDto maintenanceRequest = adminService.reassignMaintenanceRequest(requestId, assignToUserId);
            return ResponseEntity.ok(maintenanceRequest);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== SYSTEM OPERATIONS ==========

    /**
     * Get system health metrics.
     * GET /api/admin/system/health
     */
    @GetMapping("/system/health")
    public ResponseEntity<SystemHealthDto> getSystemHealth() {
        try {
            SystemHealthDto health = adminService.getSystemHealth();
            return ResponseEntity.ok(health);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get activity logs.
     * GET /api/admin/system/activity-logs?limit=50
     */
    @GetMapping("/system/activity-logs")
    public ResponseEntity<List<ActivityLogDto>> getActivityLogs(
            @RequestParam(defaultValue = "50") int limit) {
        try {
            List<ActivityLogDto> logs = adminService.getActivityLogs(limit);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========== DOCUMENT MANAGEMENT ==========

    @Autowired
    private com.rentmate.services.DocumentService documentService;

    /**
     * Get all documents (admin view).
     * GET /api/admin/documents
     */
    @GetMapping("/documents")
    public ResponseEntity<List<Map<String, Object>>> getAllDocuments() {
        try {
            List<com.rentmate.models.Document> documents = documentService.listAll();
            List<Map<String, Object>> result = documents.stream().map(doc -> {
                Map<String, Object> map = new java.util.HashMap<>();
                map.put("id", doc.getDocumentId());
                map.put("name", doc.getDisplayName());
                map.put("type", doc.getDocumentType().toString());
                map.put("originalFilename", doc.getOriginalFilename());
                map.put("contentType", doc.getContentType());
                map.put("sizeBytes", doc.getSizeBytes());
                map.put("uploadedAt", doc.getUploadedAt());
                map.put("uploadedByEmail", doc.getUploadedByEmail());
                map.put("downloadUrl", "/api/documents/" + doc.getDocumentId() + "/download");
                return map;
            }).toList();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete a document (admin only).
     * DELETE /api/admin/documents/{documentId}
     */
    @DeleteMapping("/documents/{documentId}")
    public ResponseEntity<Map<String, Object>> deleteDocument(@PathVariable Long documentId) {
        try {
            documentService.deleteDocument(documentId);
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            response.put("message", "Document deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete document");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
