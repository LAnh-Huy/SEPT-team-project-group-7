package com.rentmate.services.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.dto.payment.PaymentDto;
import com.rentmate.dto.payment.PaymentSummaryDto;
import com.rentmate.models.Payment;
import com.rentmate.models.Payment.PaymentMethod;
import com.rentmate.models.Payment.PaymentStatus;
import com.rentmate.models.User;
import com.rentmate.repositories.PaymentRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.NotificationService;
import com.rentmate.services.PaymentService;

/**
 * Implementation of PaymentService.
 * Handles all payment-related business logic.
 */
@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;

    @Value("${upload.path:uploads}")
    private String uploadPath;

    // ========== TENANT OPERATIONS ==========

    @Override
    public List<PaymentDto> getTenantPayments(String tenantEmail) {
        User tenant = userRepository.findByEmail(tenantEmail).orElse(null);
        if (tenant == null) {
            return List.of(); // Return empty list if user not found
        }
        List<Payment> payments = paymentRepository.findByTenantUserIdOrderByPaymentDueDateDesc(tenant.getUserId());
        return payments.stream()
                .map(PaymentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentDto> getTenantPendingPayments(String tenantEmail) {
        User tenant = userRepository.findByEmail(tenantEmail).orElse(null);
        if (tenant == null) {
            return List.of();
        }
        List<Payment> payments = paymentRepository.findByTenantUserIdAndPaymentStatusOrderByPaymentDueDateAsc(
                tenant.getUserId(), PaymentStatus.PENDING);
        return payments.stream()
                .map(PaymentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentSummaryDto getTenantPaymentSummary(String tenantEmail) {
        User tenant = userRepository.findByEmail(tenantEmail).orElse(null);
        if (tenant == null) {
            return PaymentSummaryDto.builder()
                    .totalPaid(BigDecimal.ZERO)
                    .totalPending(BigDecimal.ZERO)
                    .paidCount(0L)
                    .pendingCount(0L)
                    .overdueCount(0L)
                    .build();
        }
        Long tenantId = tenant.getUserId();

        BigDecimal totalPaid = paymentRepository.sumPaidByTenantId(tenantId);
        BigDecimal totalPending = paymentRepository.sumPendingByTenantId(tenantId);
        long pendingCount = paymentRepository.countPendingByTenantId(tenantId);

        // Count paid payments
        List<Payment> allPayments = paymentRepository.findByTenantUserIdOrderByPaymentDueDateDesc(tenantId);
        long paidCount = allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PAID)
                .count();
        long overdueCount = allPayments.stream()
                .filter(Payment::isOverdue)
                .count();

        return PaymentSummaryDto.builder()
                .totalPaid(totalPaid != null ? totalPaid : BigDecimal.ZERO)
                .totalPending(totalPending != null ? totalPending : BigDecimal.ZERO)
                .paidCount(paidCount)
                .pendingCount(pendingCount)
                .overdueCount(overdueCount)
                .build();
    }

    @Override
    public PaymentDto confirmPayment(Long paymentId, String tenantEmail, String paymentMethod, String notes) {
        User tenant = getUserByEmail(tenantEmail);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // Validate tenant owns this payment
        if (!payment.getTenant().getUserId().equals(tenant.getUserId())) {
            throw new RuntimeException("Unauthorized: You can only confirm your own payments");
        }

        // Update payment
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setPaymentDate(LocalDate.now());
        if (paymentMethod != null && !paymentMethod.isEmpty()) {
            payment.setPaymentMethod(PaymentMethod.valueOf(paymentMethod.toUpperCase()));
        }
        if (notes != null && !notes.isEmpty()) {
            payment.setNotes(notes);
        }
        // Generate transaction reference
        payment.setTransactionReference("TXN-" + System.currentTimeMillis());

        Payment saved = paymentRepository.save(payment);
        
        // Send payment received notification to both tenant and landlord
        try {
            notificationService.notifyPaymentReceived(saved.getPaymentId());
        } catch (Exception e) {
            // Log error but don't fail the payment confirmation
            System.err.println("Failed to send payment notification: " + e.getMessage());
        }
        
        return PaymentDto.fromEntity(saved);
    }

    @Override
    public PaymentDto uploadProofOfPayment(Long paymentId, String tenantEmail, byte[] fileData, String fileName) {
        User tenant = getUserByEmail(tenantEmail);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // Validate tenant owns this payment
        if (!payment.getTenant().getUserId().equals(tenant.getUserId())) {
            throw new RuntimeException("Unauthorized: You can only upload proof for your own payments");
        }

        try {
            // Create uploads directory if it doesn't exist
            Path uploadDir = Paths.get(uploadPath, "payments", paymentId.toString());
            Files.createDirectories(uploadDir);

            // Generate unique filename
            String extension = fileName.substring(fileName.lastIndexOf("."));
            String uniqueFileName = "proof_" + UUID.randomUUID().toString() + extension;
            Path filePath = uploadDir.resolve(uniqueFileName);

            // Save file
            Files.write(filePath, fileData);

            // Update payment with proof URL (use relative URL path for frontend)
            String relativeUrl = "/uploads/payments/" + paymentId + "/" + uniqueFileName;
            payment.setProofOfPaymentUrl(relativeUrl);
            Payment saved = paymentRepository.save(payment);
            return PaymentDto.fromEntity(saved);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload proof of payment: " + e.getMessage());
        }
    }

    // ========== LANDLORD OPERATIONS ==========

    @Override
    public List<PaymentDto> getLandlordPayments(String landlordEmail) {
        User landlord = getUserByEmail(landlordEmail);
        List<Payment> payments = paymentRepository.findByLandlordUserIdOrderByPaymentDueDateDesc(landlord.getUserId());
        return payments.stream()
                .map(PaymentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentDto> getLandlordPaymentsByTenant(String landlordEmail, Long tenantId) {
        User landlord = getUserByEmail(landlordEmail);
        List<Payment> allPayments = paymentRepository.findByLandlordUserIdOrderByPaymentDueDateDesc(landlord.getUserId());
        return allPayments.stream()
                .filter(p -> p.getTenant().getUserId().equals(tenantId))
                .map(PaymentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentDto> getLandlordPendingPayments(String landlordEmail) {
        User landlord = getUserByEmail(landlordEmail);
        List<Payment> payments = paymentRepository.findByLandlordUserIdAndPaymentStatusOrderByPaymentDueDateAsc(
                landlord.getUserId(), PaymentStatus.PENDING);
        return payments.stream()
                .map(PaymentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentDto> getLandlordOverduePayments(String landlordEmail) {
        User landlord = getUserByEmail(landlordEmail);
        List<Payment> payments = paymentRepository.findOverdueByLandlordId(landlord.getUserId(), LocalDate.now());
        return payments.stream()
                .map(PaymentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentDto> getLandlordLatePayments(String landlordEmail) {
        // Late = overdue by 3+ days (PBI AB9)
        LocalDate thresholdDate = LocalDate.now().minusDays(3);
        List<Payment> payments = paymentRepository.findLatePaymentsByThreshold(thresholdDate);
        
        User landlord = getUserByEmail(landlordEmail);
        return payments.stream()
                .filter(p -> p.getLandlord().getUserId().equals(landlord.getUserId()))
                .map(PaymentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentSummaryDto getLandlordPaymentSummary(String landlordEmail) {
        User landlord = getUserByEmail(landlordEmail);
        Long landlordId = landlord.getUserId();

        BigDecimal totalPaid = paymentRepository.sumPaidByLandlordId(landlordId);
        BigDecimal totalPending = paymentRepository.sumPendingByLandlordId(landlordId);
        long pendingCount = paymentRepository.countPendingByLandlordId(landlordId);
        long lateCount = paymentRepository.countLateByLandlordId(landlordId);

        // Calculate this month's income
        YearMonth currentMonth = YearMonth.now();
        LocalDate startOfMonth = currentMonth.atDay(1);
        LocalDate endOfMonth = currentMonth.atEndOfMonth();
        BigDecimal thisMonthAmount = paymentRepository.sumPaidByLandlordIdAndDateRange(
                landlordId, startOfMonth, endOfMonth);

        // Count paid payments
        List<Payment> allPayments = paymentRepository.findByLandlordUserIdOrderByPaymentDueDateDesc(landlordId);
        long paidCount = allPayments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PAID)
                .count();
        long overdueCount = allPayments.stream()
                .filter(Payment::isOverdue)
                .count();

        return PaymentSummaryDto.builder()
                .totalPaid(totalPaid != null ? totalPaid : BigDecimal.ZERO)
                .totalPending(totalPending != null ? totalPending : BigDecimal.ZERO)
                .thisMonthAmount(thisMonthAmount != null ? thisMonthAmount : BigDecimal.ZERO)
                .paidCount(paidCount)
                .pendingCount(pendingCount)
                .lateCount(lateCount)
                .overdueCount(overdueCount)
                .build();
    }

    @Override
    public PaymentDto markPaymentAsPaid(Long paymentId, String landlordEmail, String notes) {
        User landlord = getUserByEmail(landlordEmail);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // Validate landlord owns this payment
        if (!payment.getLandlord().getUserId().equals(landlord.getUserId())) {
            throw new RuntimeException("Unauthorized: You can only mark payments for your properties");
        }

        // Update payment
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setPaymentDate(LocalDate.now());
        if (notes != null && !notes.isEmpty()) {
            String existingNotes = payment.getNotes() != null ? payment.getNotes() + "\n" : "";
            payment.setNotes(existingNotes + "Landlord note: " + notes);
        }
        if (payment.getTransactionReference() == null) {
            payment.setTransactionReference("MANUAL-" + System.currentTimeMillis());
        }

        Payment saved = paymentRepository.save(payment);
        
        // Send payment received notification to both tenant and landlord
        try {
            notificationService.notifyPaymentReceived(saved.getPaymentId());
        } catch (Exception e) {
            // Log error but don't fail the payment update
            System.err.println("Failed to send payment notification: " + e.getMessage());
        }
        
        return PaymentDto.fromEntity(saved);
    }

    @Override
    public PaymentDto markPaymentAsLate(Long paymentId, String landlordEmail) {
        User landlord = getUserByEmail(landlordEmail);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // Validate landlord owns this payment
        if (!payment.getLandlord().getUserId().equals(landlord.getUserId())) {
            throw new RuntimeException("Unauthorized: You can only mark payments for your properties");
        }

        payment.setPaymentStatus(PaymentStatus.LATE);
        Payment saved = paymentRepository.save(payment);
        return PaymentDto.fromEntity(saved);
    }

    // ========== COMMON OPERATIONS ==========

    @Override
    public PaymentDto getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return PaymentDto.fromEntity(payment);
    }

    @Override
    public long countLatePayments(String landlordEmail) {
        User landlord = getUserByEmail(landlordEmail);
        return paymentRepository.countLateByLandlordId(landlord.getUserId());
    }

    @Override
    public long countOverduePayments(String landlordEmail) {
        User landlord = getUserByEmail(landlordEmail);
        List<Payment> overduePayments = paymentRepository.findOverdueByLandlordId(
                landlord.getUserId(), LocalDate.now());
        return overduePayments.size();
    }

    // ========== HELPER METHODS ==========

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
    }
}
