package com.rentmate.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rentmate.dto.payment.PaymentDto;
import com.rentmate.dto.payment.PaymentSummaryDto;
import com.rentmate.models.LeaseAgreement;
import com.rentmate.models.Payment;
import com.rentmate.models.Payment.PaymentStatus;
import com.rentmate.models.Property;
import com.rentmate.models.User;
import com.rentmate.repositories.PaymentRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.impl.PaymentServiceImpl;

/**
 * Unit tests for PaymentService.
 * 
 * Tests functionality for:
 * - PBI AB1: Tenant view Rent payment
 * - PBI AB3: Tenant confirms rent payment
 * - PBI AB5: Landlord marks rent as paid
 * - PBI AB9: Landlord get alerts for late payments
 * - PBI AB11: Landlord view all payment
 */
@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private User testTenant;
    private User testLandlord;
    private Property testProperty;
    private LeaseAgreement testLease;
    private Payment testPayment;

    @BeforeEach
    void setUp() {
        // Set up test tenant
        testTenant = new User();
        testTenant.setUserId(1L);
        testTenant.setEmail("tenant@test.com");
        testTenant.setFirstName("John");
        testTenant.setLastName("Tenant");

        // Set up test landlord
        testLandlord = new User();
        testLandlord.setUserId(2L);
        testLandlord.setEmail("landlord@test.com");
        testLandlord.setFirstName("Jane");
        testLandlord.setLastName("Landlord");

        // Set up test property
        testProperty = new Property();
        testProperty.setPropertyId(1L);
        testProperty.setPropertyName("Test Property");
        testProperty.setAddressLine1("123 Test St");

        // Set up test lease
        testLease = new LeaseAgreement();
        testLease.setLeaseId(1L);
        testLease.setProperty(testProperty);
        testLease.setTenant(testTenant);
        testLease.setLandlord(testLandlord);
        testLease.setMonthlyRent(new BigDecimal("1500.00"));

        // Set up test payment
        testPayment = new Payment();
        testPayment.setPaymentId(1L);
        testPayment.setLease(testLease);
        testPayment.setTenant(testTenant);
        testPayment.setLandlord(testLandlord);
        testPayment.setPaymentAmount(new BigDecimal("1500.00"));
        testPayment.setPaymentDueDate(LocalDate.now().plusDays(5));
        testPayment.setPaymentStatus(PaymentStatus.PENDING);
        testPayment.setCreatedAt(LocalDateTime.now());
        testPayment.setUpdatedAt(LocalDateTime.now());
    }

    // ========== PBI AB1: Tenant view Rent payment ==========

    @Test
    @DisplayName("PBI AB1: Tenant can view all their payments")
    void testGetTenantPayments() {
        // Arrange
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
        when(paymentRepository.findByTenantUserIdOrderByPaymentDueDateDesc(1L))
                .thenReturn(Arrays.asList(testPayment));

        // Act
        List<PaymentDto> payments = paymentService.getTenantPayments("tenant@test.com");

        // Assert
        assertNotNull(payments);
        assertEquals(1, payments.size());
        assertEquals(testPayment.getPaymentId(), payments.get(0).getPaymentId());
        assertEquals(testPayment.getPaymentAmount(), payments.get(0).getPaymentAmount());
        verify(paymentRepository).findByTenantUserIdOrderByPaymentDueDateDesc(1L);
    }

    @Test
    @DisplayName("PBI AB1: Tenant can view payment summary with total due and history")
    void testGetTenantPaymentSummary() {
        // Arrange
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
        when(paymentRepository.sumPaidByTenantId(1L)).thenReturn(new BigDecimal("3000.00"));
        when(paymentRepository.sumPendingByTenantId(1L)).thenReturn(new BigDecimal("1500.00"));
        when(paymentRepository.countPendingByTenantId(1L)).thenReturn(1L);
        when(paymentRepository.findByTenantUserIdOrderByPaymentDueDateDesc(1L))
                .thenReturn(Arrays.asList(testPayment));

        // Act
        PaymentSummaryDto summary = paymentService.getTenantPaymentSummary("tenant@test.com");

        // Assert
        assertNotNull(summary);
        assertEquals(new BigDecimal("3000.00"), summary.getTotalPaid());
        assertEquals(new BigDecimal("1500.00"), summary.getTotalPending());
        assertEquals(1L, summary.getPendingCount());
    }

    @Test
    @DisplayName("PBI AB1: Tenant can view pending payments")
    void testGetTenantPendingPayments() {
        // Arrange
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
        when(paymentRepository.findByTenantUserIdAndPaymentStatusOrderByPaymentDueDateAsc(1L, PaymentStatus.PENDING))
                .thenReturn(Arrays.asList(testPayment));

        // Act
        List<PaymentDto> payments = paymentService.getTenantPendingPayments("tenant@test.com");

        // Assert
        assertNotNull(payments);
        assertEquals(1, payments.size());
        assertEquals(PaymentStatus.PENDING.name(), payments.get(0).getPaymentStatus());
    }

    // ========== PBI AB3: Tenant confirms rent payment ==========

    @Test
    @DisplayName("PBI AB3: Tenant can confirm payment with method and notes")
    void testConfirmPayment() {
        // Arrange
        when(userRepository.findByEmail("tenant@test.com")).thenReturn(Optional.of(testTenant));
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentDto result = paymentService.confirmPayment(1L, "tenant@test.com", "BANK_TRANSFER", "Paid via online banking");

        // Assert
        assertNotNull(result);
        assertEquals(PaymentStatus.PAID.name(), result.getPaymentStatus());
        assertNotNull(result.getTransactionReference());
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("PBI AB3: Tenant cannot confirm another tenant's payment")
    void testConfirmPaymentUnauthorized() {
        // Arrange
        User otherTenant = new User();
        otherTenant.setUserId(99L);
        otherTenant.setEmail("other@test.com");

        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(otherTenant));
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            paymentService.confirmPayment(1L, "other@test.com", "BANK_TRANSFER", null);
        });
        assertTrue(exception.getMessage().contains("Unauthorized"));
    }

    // ========== PBI AB5: Landlord marks rent as paid ==========

    @Test
    @DisplayName("PBI AB5: Landlord can mark payment as paid")
    void testMarkPaymentAsPaid() {
        // Arrange
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        PaymentDto result = paymentService.markPaymentAsPaid(1L, "landlord@test.com", "Received via cash");

        // Assert
        assertNotNull(result);
        assertEquals(PaymentStatus.PAID.name(), result.getPaymentStatus());
        assertNotNull(result.getPaymentDate());
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("PBI AB5: Landlord cannot mark another landlord's payment")
    void testMarkPaymentAsPaidUnauthorized() {
        // Arrange
        User otherLandlord = new User();
        otherLandlord.setUserId(99L);
        otherLandlord.setEmail("other.landlord@test.com");

        when(userRepository.findByEmail("other.landlord@test.com")).thenReturn(Optional.of(otherLandlord));
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            paymentService.markPaymentAsPaid(1L, "other.landlord@test.com", null);
        });
        assertTrue(exception.getMessage().contains("Unauthorized"));
    }

    // ========== PBI AB9: Landlord get alerts for late payments ==========

    @Test
    @DisplayName("PBI AB9: Landlord can view late payments (3+ days overdue)")
    void testGetLandlordLatePayments() {
        // Arrange
        Payment latePayment = new Payment();
        latePayment.setPaymentId(2L);
        latePayment.setLease(testLease);
        latePayment.setTenant(testTenant);
        latePayment.setLandlord(testLandlord);
        latePayment.setPaymentAmount(new BigDecimal("1500.00"));
        latePayment.setPaymentDueDate(LocalDate.now().minusDays(5)); // 5 days overdue
        latePayment.setPaymentStatus(PaymentStatus.PENDING);
        latePayment.setCreatedAt(LocalDateTime.now());
        latePayment.setUpdatedAt(LocalDateTime.now());

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
        when(paymentRepository.findLatePaymentsByThreshold(any(LocalDate.class)))
                .thenReturn(Arrays.asList(latePayment));

        // Act
        List<PaymentDto> latePayments = paymentService.getLandlordLatePayments("landlord@test.com");

        // Assert
        assertNotNull(latePayments);
        assertEquals(1, latePayments.size());
        assertTrue(latePayments.get(0).getDaysOverdue() >= 3);
    }

    @Test
    @DisplayName("PBI AB9: Landlord can count overdue payments")
    void testCountOverduePayments() {
        // Arrange
        Payment overduePayment = new Payment();
        overduePayment.setPaymentId(2L);
        overduePayment.setLease(testLease);
        overduePayment.setTenant(testTenant);
        overduePayment.setLandlord(testLandlord);
        overduePayment.setPaymentDueDate(LocalDate.now().minusDays(1));
        overduePayment.setPaymentStatus(PaymentStatus.PENDING);

        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
        when(paymentRepository.findOverdueByLandlordId(eq(2L), any(LocalDate.class)))
                .thenReturn(Arrays.asList(overduePayment));

        // Act
        long count = paymentService.countOverduePayments("landlord@test.com");

        // Assert
        assertEquals(1L, count);
    }

    // ========== PBI AB11: Landlord view all payment ==========

    @Test
    @DisplayName("PBI AB11: Landlord can view all payments")
    void testGetLandlordPayments() {
        // Arrange
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
        when(paymentRepository.findByLandlordUserIdOrderByPaymentDueDateDesc(2L))
                .thenReturn(Arrays.asList(testPayment));

        // Act
        List<PaymentDto> payments = paymentService.getLandlordPayments("landlord@test.com");

        // Assert
        assertNotNull(payments);
        assertEquals(1, payments.size());
        verify(paymentRepository).findByLandlordUserIdOrderByPaymentDueDateDesc(2L);
    }

    @Test
    @DisplayName("PBI AB11: Landlord can view payments by specific tenant")
    void testGetLandlordPaymentsByTenant() {
        // Arrange
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
        when(paymentRepository.findByLandlordUserIdOrderByPaymentDueDateDesc(2L))
                .thenReturn(Arrays.asList(testPayment));

        // Act
        List<PaymentDto> payments = paymentService.getLandlordPaymentsByTenant("landlord@test.com", 1L);

        // Assert
        assertNotNull(payments);
        assertEquals(1, payments.size());
        assertEquals(testTenant.getUserId(), payments.get(0).getTenantId());
    }

    @Test
    @DisplayName("PBI AB11: Landlord can view payment summary")
    void testGetLandlordPaymentSummary() {
        // Arrange
        when(userRepository.findByEmail("landlord@test.com")).thenReturn(Optional.of(testLandlord));
        when(paymentRepository.sumPaidByLandlordId(2L)).thenReturn(new BigDecimal("10000.00"));
        when(paymentRepository.sumPendingByLandlordId(2L)).thenReturn(new BigDecimal("3000.00"));
        when(paymentRepository.countPendingByLandlordId(2L)).thenReturn(2L);
        when(paymentRepository.countLateByLandlordId(2L)).thenReturn(1L);
        when(paymentRepository.sumPaidByLandlordIdAndDateRange(eq(2L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("3000.00"));
        when(paymentRepository.findByLandlordUserIdOrderByPaymentDueDateDesc(2L))
                .thenReturn(Arrays.asList(testPayment));

        // Act
        PaymentSummaryDto summary = paymentService.getLandlordPaymentSummary("landlord@test.com");

        // Assert
        assertNotNull(summary);
        assertEquals(new BigDecimal("10000.00"), summary.getTotalPaid());
        assertEquals(new BigDecimal("3000.00"), summary.getTotalPending());
        assertEquals(2L, summary.getPendingCount());
        assertEquals(1L, summary.getLateCount());
    }

    // ========== Common Operations ==========

    @Test
    @DisplayName("Get payment by ID returns correct payment")
    void testGetPaymentById() {
        // Arrange
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        // Act
        PaymentDto result = paymentService.getPaymentById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testPayment.getPaymentId(), result.getPaymentId());
    }

    @Test
    @DisplayName("Get payment by non-existent ID throws exception")
    void testGetPaymentByIdNotFound() {
        // Arrange
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            paymentService.getPaymentById(999L);
        });
        assertTrue(exception.getMessage().contains("not found"));
    }
}
