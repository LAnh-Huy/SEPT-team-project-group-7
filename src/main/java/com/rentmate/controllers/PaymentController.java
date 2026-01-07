package com.rentmate.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.payment.PaymentDto;
import com.rentmate.dto.payment.PaymentSummaryDto;
import com.rentmate.services.PaymentService;

/**
 * REST Controller for payment operations.
 * 
 * Implements endpoints for:
 * - PBI AB1: Tenant view Rent payment
 * - PBI AB3: Tenant confirms rent payment
 * - PBI AB5: Landlord marks rent as paid
 * - PBI AB9: Landlord get alerts for late payments
 * - PBI AB10: Landlord view Proof of Payment
 * - PBI AB11: Landlord view all payment
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // ========================================================================
    // TENANT ENDPOINTS
    // ========================================================================

    /**
     * Get all payments for the current tenant.
     * PBI AB1: Tenant view Rent payment.
     * 
     * GET /api/payments/tenant?email={email}
     */
    @GetMapping("/tenant")
    public ResponseEntity<?> getTenantPayments(@RequestParam String email) {
        try {
            List<PaymentDto> payments = paymentService.getTenantPayments(email);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Unknown error"));
        }
    }

    /**
     * Get pending payments for tenant.
     * 
     * GET /api/payments/tenant/pending?email={email}
     */
    @GetMapping("/tenant/pending")
    public ResponseEntity<List<PaymentDto>> getTenantPendingPayments(@RequestParam String email) {
        try {
            List<PaymentDto> payments = paymentService.getTenantPendingPayments(email);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get payment summary for tenant.
     * PBI AB1: Shows total paid, pending, etc.
     * 
     * GET /api/payments/tenant/summary?email={email}
     */
    @GetMapping("/tenant/summary")
    public ResponseEntity<?> getTenantPaymentSummary(@RequestParam String email) {
        try {
            PaymentSummaryDto summary = paymentService.getTenantPaymentSummary(email);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage() != null ? e.getMessage() : "Unknown error"));
        }
    }

    /**
     * Tenant confirms a payment.
     * PBI AB3: Tenant confirms rent payment.
     * 
     * PUT /api/payments/{paymentId}/confirm?email={email}
     */
    @PutMapping("/{paymentId}/confirm")
    public ResponseEntity<PaymentDto> confirmPayment(
            @PathVariable Long paymentId,
            @RequestParam String email,
            @RequestBody(required = false) Map<String, String> request) {
        try {
            String paymentMethod = request != null ? request.get("paymentMethod") : null;
            String notes = request != null ? request.get("notes") : null;
            PaymentDto payment = paymentService.confirmPayment(paymentId, email, paymentMethod, notes);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Upload proof of payment.
     * PBI AB3: Tenant confirms rent payment with optional proof.
     * 
     * POST /api/payments/{paymentId}/proof?email={email}
     */
    @PostMapping("/{paymentId}/proof")
    public ResponseEntity<PaymentDto> uploadProofOfPayment(
            @PathVariable Long paymentId,
            @RequestParam String email,
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            byte[] fileData = file.getBytes();
            String fileName = file.getOriginalFilename();
            PaymentDto payment = paymentService.uploadProofOfPayment(paymentId, email, fileData, fileName);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========================================================================
    // LANDLORD ENDPOINTS
    // ========================================================================

    /**
     * Get all payments for the current landlord.
     * PBI AB11: Landlord view all payment.
     * 
     * GET /api/payments/landlord?email={email}
     */
    @GetMapping("/landlord")
    public ResponseEntity<List<PaymentDto>> getLandlordPayments(@RequestParam String email) {
        try {
            List<PaymentDto> payments = paymentService.getLandlordPayments(email);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get payments for a specific tenant.
     * PBI AB11: Landlord view all payments for a specific tenant.
     * 
     * GET /api/payments/landlord/tenant/{tenantId}?email={email}
     */
    @GetMapping("/landlord/tenant/{tenantId}")
    public ResponseEntity<List<PaymentDto>> getLandlordPaymentsByTenant(
            @PathVariable Long tenantId,
            @RequestParam String email) {
        try {
            List<PaymentDto> payments = paymentService.getLandlordPaymentsByTenant(email, tenantId);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get pending payments for landlord.
     * 
     * GET /api/payments/landlord/pending?email={email}
     */
    @GetMapping("/landlord/pending")
    public ResponseEntity<List<PaymentDto>> getLandlordPendingPayments(@RequestParam String email) {
        try {
            List<PaymentDto> payments = paymentService.getLandlordPendingPayments(email);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get overdue payments for landlord.
     * 
     * GET /api/payments/landlord/overdue?email={email}
     */
    @GetMapping("/landlord/overdue")
    public ResponseEntity<List<PaymentDto>> getLandlordOverduePayments(@RequestParam String email) {
        try {
            List<PaymentDto> payments = paymentService.getLandlordOverduePayments(email);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get late payments (3+ days overdue).
     * PBI AB9: Landlord get alerts for late payments.
     * 
     * GET /api/payments/landlord/late?email={email}
     */
    @GetMapping("/landlord/late")
    public ResponseEntity<List<PaymentDto>> getLandlordLatePayments(@RequestParam String email) {
        try {
            List<PaymentDto> payments = paymentService.getLandlordLatePayments(email);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get payment summary for landlord.
     * PBI AB11: Shows total collected, pending, etc.
     * 
     * GET /api/payments/landlord/summary?email={email}
     */
    @GetMapping("/landlord/summary")
    public ResponseEntity<PaymentSummaryDto> getLandlordPaymentSummary(@RequestParam String email) {
        try {
            PaymentSummaryDto summary = paymentService.getLandlordPaymentSummary(email);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Count late payments for landlord alerts.
     * PBI AB9: For notification badge.
     * 
     * GET /api/payments/landlord/late-count?email={email}
     */
    @GetMapping("/landlord/late-count")
    public ResponseEntity<Map<String, Long>> getLandlordLatePaymentCount(@RequestParam String email) {
        try {
            long lateCount = paymentService.countLatePayments(email);
            long overdueCount = paymentService.countOverduePayments(email);
            return ResponseEntity.ok(Map.of("lateCount", lateCount, "overdueCount", overdueCount));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Landlord marks a payment as paid.
     * PBI AB5: Landlord marks rent as paid.
     * 
     * PUT /api/payments/{paymentId}/mark-paid?email={email}
     */
    @PutMapping("/{paymentId}/mark-paid")
    public ResponseEntity<PaymentDto> markPaymentAsPaid(
            @PathVariable Long paymentId,
            @RequestParam String email,
            @RequestBody(required = false) Map<String, String> request) {
        try {
            String notes = request != null ? request.get("notes") : null;
            PaymentDto payment = paymentService.markPaymentAsPaid(paymentId, email, notes);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Landlord marks a payment as late.
     * 
     * PUT /api/payments/{paymentId}/mark-late?email={email}
     */
    @PutMapping("/{paymentId}/mark-late")
    public ResponseEntity<PaymentDto> markPaymentAsLate(
            @PathVariable Long paymentId,
            @RequestParam String email) {
        try {
            PaymentDto payment = paymentService.markPaymentAsLate(paymentId, email);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ========================================================================
    // COMMON ENDPOINTS
    // ========================================================================

    /**
     * Get a specific payment by ID.
     * 
     * GET /api/payments/{paymentId}
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentDto> getPaymentById(@PathVariable Long paymentId) {
        try {
            PaymentDto payment = paymentService.getPaymentById(paymentId);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
