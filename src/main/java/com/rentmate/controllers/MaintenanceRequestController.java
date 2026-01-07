package com.rentmate.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.dto.maintenance.CreateMaintenanceRequestDTO;
import com.rentmate.dto.maintenance.MaintenanceRequestDTO;
import com.rentmate.dto.maintenance.UpdateMaintenanceStatusDTO;
import com.rentmate.services.MaintenanceRequestService;

// REST Controller for Maintenance Request operations.
//
// Allows tenants to report issues with their rental properties,
// and landlords/property managers to manage and respond to them.
//
// Flow:
// 1. Tenant reports an issue through the maintenance form
// 2. Request is saved with status "SUBMITTED"
// 3. Landlord or property manager sees the request in their dashboard
// 4. They can update status (IN_PROGRESS, COMPLETED) and add notes
// 5. Tenant sees progress updates
//
// Endpoints:
// - POST   /api/maintenance                    - Create new request (tenant)
// - GET    /api/maintenance/{id}               - Get request by ID
// - GET    /api/maintenance/tenant             - Get tenant's requests
// - GET    /api/maintenance/landlord           - Get landlord's requests
// - GET    /api/maintenance/property/{id}      - Get requests for a property
// - GET    /api/maintenance/all                - Get all requests (admin/PM)
// - GET    /api/maintenance/landlord/high-priority - Get high priority requests
// - GET    /api/maintenance/landlord/pending-count - Get pending count
// - PUT    /api/maintenance/{id}/status        - Update request status
// - PUT    /api/maintenance/{id}/assign        - Assign request to user
// - PUT    /api/maintenance/{id}/notes         - Add notes
// - DELETE /api/maintenance/{id}               - Cancel request
@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceRequestController {

    @Autowired
    private MaintenanceRequestService maintenanceRequestService;

    // Helper to get email from either header or query param
    private String getEmail(String headerEmail, String paramEmail) {
        return headerEmail != null && !headerEmail.isEmpty() ? headerEmail : paramEmail;
    }

    // Create a new maintenance request (submitted by tenant)
    @PostMapping
    public ResponseEntity<?> createRequest(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email,
            @RequestBody CreateMaintenanceRequestDTO request) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            MaintenanceRequestDTO created = maintenanceRequestService.createRequest(userEmail, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get a maintenance request by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable Long id) {
        try {
            MaintenanceRequestDTO request = maintenanceRequestService.getRequestById(id);
            return ResponseEntity.ok(request);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Get current user's maintenance requests (for tenants)
    @GetMapping("/tenant")
    public ResponseEntity<?> getTenantRequests(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            List<MaintenanceRequestDTO> requests = maintenanceRequestService.getRequestsByTenantEmail(userEmail);
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get maintenance requests for landlord's properties
    @GetMapping("/landlord")
    public ResponseEntity<?> getLandlordRequests(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            List<MaintenanceRequestDTO> requests = maintenanceRequestService.getRequestsByLandlordEmail(userEmail);
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get maintenance requests for a specific property
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<?> getPropertyRequests(@PathVariable Long propertyId) {
        try {
            List<MaintenanceRequestDTO> requests = maintenanceRequestService.getRequestsByPropertyId(propertyId);
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get all maintenance requests (for property managers and admins)
    @GetMapping("/all")
    public ResponseEntity<List<MaintenanceRequestDTO>> getAllRequests() {
        List<MaintenanceRequestDTO> requests = maintenanceRequestService.getAllRequests();
        return ResponseEntity.ok(requests);
    }

    // Get maintenance requests assigned to the current property manager
    @GetMapping("/assigned")
    public ResponseEntity<?> getAssignedRequests(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            List<MaintenanceRequestDTO> requests = maintenanceRequestService.getRequestsByAssigneeEmail(userEmail);
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get count of pending requests assigned to property manager
    @GetMapping("/assigned/pending-count")
    public ResponseEntity<?> getAssignedPendingCount(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            long count = maintenanceRequestService.countPendingForAssignee(userEmail);
            return ResponseEntity.ok(Map.of("count", count, "pendingCount", count));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get count of in-progress requests assigned to property manager
    @GetMapping("/assigned/in-progress-count")
    public ResponseEntity<?> getAssignedInProgressCount(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            long count = maintenanceRequestService.countInProgressForAssignee(userEmail);
            return ResponseEntity.ok(Map.of("count", count, "inProgressCount", count));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get high priority requests for landlord
    @GetMapping("/landlord/high-priority")
    public ResponseEntity<?> getLandlordHighPriorityRequests(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            List<MaintenanceRequestDTO> requests = maintenanceRequestService.getHighPriorityForLandlord(userEmail);
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get count of pending requests for landlord
    @GetMapping("/landlord/pending-count")
    public ResponseEntity<?> getLandlordPendingCount(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            long count = maintenanceRequestService.countPendingForLandlord(userEmail);
            return ResponseEntity.ok(Map.of("count", count, "pendingCount", count));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Update maintenance request status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateRequestStatus(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email,
            @RequestBody UpdateMaintenanceStatusDTO update) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            MaintenanceRequestDTO updated = maintenanceRequestService.updateRequestStatus(id, userEmail, update);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Assign maintenance request to a user
    @PutMapping("/{id}/assign")
    public ResponseEntity<?> assignRequest(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email,
            @RequestBody Map<String, Long> body) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            Long assignToUserId = body.get("assignToUserId");
            if (assignToUserId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "assignToUserId is required"));
            }
            MaintenanceRequestDTO updated = maintenanceRequestService.assignRequest(id, userEmail, assignToUserId);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Add notes to a maintenance request
    @PutMapping("/{id}/notes")
    public ResponseEntity<?> addNotes(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email,
            @RequestBody Map<String, String> body) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            String notes = body.get("notes");
            if (notes == null || notes.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "notes is required"));
            }
            MaintenanceRequestDTO updated = maintenanceRequestService.addNotes(id, userEmail, notes);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Cancel a maintenance request (DELETE method - more RESTful)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelRequest(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            MaintenanceRequestDTO cancelled = maintenanceRequestService.cancelRequest(id, userEmail);
            return ResponseEntity.ok(Map.of(
                "message", "Request cancelled successfully",
                "request", cancelled
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Cancel a maintenance request (PUT method - for backward compatibility)
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelRequestPut(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        return cancelRequest(id, headerEmail, email);
    }
}
