package com.rentmate.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.dto.maintenance.CreateMaintenanceReminderDTO;
import com.rentmate.dto.maintenance.MaintenanceReminderDTO;
import com.rentmate.models.MaintenanceReminder;
import com.rentmate.models.MaintenanceRequest;
import com.rentmate.models.User;
import com.rentmate.repositories.MaintenanceReminderRepository;
import com.rentmate.repositories.MaintenanceRequestRepository;
import com.rentmate.repositories.UserRepository;

/**
 * REST Controller for Maintenance Reminder operations (PBI M3).
 * Allows landlords to create custom reminders for maintenance tasks.
 */
@RestController
@RequestMapping("/api/maintenance/reminders")
public class MaintenanceReminderController {

    @Autowired
    private MaintenanceReminderRepository reminderRepository;
    
    @Autowired
    private MaintenanceRequestRepository maintenanceRequestRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Helper to get email from either header or query param
    private String getEmail(String headerEmail, String paramEmail) {
        return headerEmail != null && !headerEmail.isEmpty() ? headerEmail : paramEmail;
    }
    
    /**
     * Create a new reminder for a maintenance request.
     * POST /api/maintenance/reminders
     */
    @PostMapping
    public ResponseEntity<?> createReminder(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email,
            @RequestBody CreateMaintenanceReminderDTO request) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            MaintenanceRequest maintenanceRequest = maintenanceRequestRepository
                    .findById(request.getRequestId())
                    .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
            
            // Verify user is landlord of this request
            if (!maintenanceRequest.getLandlord().getUserId().equals(user.getUserId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Not authorized to create reminders for this request"));
            }
            
            MaintenanceReminder reminder = new MaintenanceReminder();
            reminder.setCreatedBy(user);
            reminder.setMaintenanceRequest(maintenanceRequest);
            reminder.setTitle(request.getTitle());
            reminder.setMessage(request.getMessage());
            reminder.setReminderDate(LocalDateTime.parse(request.getReminderDate()));
            reminder.setIsSent(false);
            reminder.setIsActive(true);
            
            MaintenanceReminder saved = reminderRepository.save(reminder);
            return ResponseEntity.status(HttpStatus.CREATED).body(MaintenanceReminderDTO.fromEntity(saved));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Get all active reminders for the current user.
     * GET /api/maintenance/reminders
     */
    @GetMapping
    public ResponseEntity<?> getReminders(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            List<MaintenanceReminder> reminders = reminderRepository
                    .findByCreatedByUserIdAndIsActiveTrueOrderByReminderDateAsc(user.getUserId());
            
            List<MaintenanceReminderDTO> dtos = reminders.stream()
                    .map(MaintenanceReminderDTO::fromEntity)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(dtos);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Get upcoming reminders for the current user.
     * GET /api/maintenance/reminders/upcoming
     */
    @GetMapping("/upcoming")
    public ResponseEntity<?> getUpcomingReminders(
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            List<MaintenanceReminder> reminders = reminderRepository
                    .findUpcomingRemindersByUserId(user.getUserId(), LocalDateTime.now());
            
            List<MaintenanceReminderDTO> dtos = reminders.stream()
                    .map(MaintenanceReminderDTO::fromEntity)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(dtos);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Get reminders for a specific maintenance request.
     * GET /api/maintenance/reminders/request/{requestId}
     */
    @GetMapping("/request/{requestId}")
    public ResponseEntity<?> getRemindersByRequest(
            @PathVariable Long requestId,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            MaintenanceRequest maintenanceRequest = maintenanceRequestRepository.findById(requestId)
                    .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
            
            // Verify user is landlord of this request
            if (!maintenanceRequest.getLandlord().getUserId().equals(user.getUserId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Not authorized to view reminders for this request"));
            }
            
            List<MaintenanceReminder> reminders = reminderRepository
                    .findByMaintenanceRequestRequestIdAndIsActiveTrueOrderByReminderDateAsc(requestId);
            
            List<MaintenanceReminderDTO> dtos = reminders.stream()
                    .map(MaintenanceReminderDTO::fromEntity)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(dtos);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Delete (deactivate) a reminder.
     * DELETE /api/maintenance/reminders/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReminder(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            MaintenanceReminder reminder = reminderRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Reminder not found"));
            
            // Verify user owns this reminder
            if (!reminder.getCreatedBy().getUserId().equals(user.getUserId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Not authorized to delete this reminder"));
            }
            
            // Soft delete by setting isActive to false
            reminderRepository.deactivateReminder(id);
            
            return ResponseEntity.ok(Map.of("message", "Reminder deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
