package com.rentmate.schedulers;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.models.LeaseAgreement;
import com.rentmate.models.Payment;
import com.rentmate.repositories.LeaseAgreementRepository;
import com.rentmate.repositories.PaymentRepository;
import com.rentmate.services.NotificationService;

/**
 * Scheduled tasks for payment and lease reminders.
 * Implements PBI U5: Notification panel and badges - alerts for payments
 * 
 * Handles automatic notifications for:
 * - Payment due date reminders (3 days before)
 * - Overdue payment alerts
 * - Lease expiration warnings (30 days, 14 days, 7 days before)
 */
@Component
public class PaymentReminderScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentReminderScheduler.class);
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private LeaseAgreementRepository leaseRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * Check for upcoming payment due dates and send reminders.
     * Runs every day at 8 AM.
     * 
     * Reminder schedule:
     * - 3 days before due date: First reminder
     * - 1 day before due date: Final reminder
     * - On due date: Payment due today
     */
    @Scheduled(cron = "0 0 8 * * ?") // Every day at 8 AM
    @Transactional
    public void checkUpcomingPaymentDueDates() {
        logger.info("Starting upcoming payment due date check...");
        
        LocalDate today = LocalDate.now();
        
        // Get all pending payments
        List<Payment> pendingPayments = paymentRepository.findByPaymentStatusOrderByPaymentDueDateAsc(
                Payment.PaymentStatus.PENDING);
        
        for (Payment payment : pendingPayments) {
            LocalDate dueDate = payment.getPaymentDueDate();
            long daysUntilDue = ChronoUnit.DAYS.between(today, dueDate);
            
            try {
                if (daysUntilDue == 3) {
                    // 3-day reminder
                    logger.info("Sending 3-day payment reminder for payment {} to tenant {}", 
                            payment.getPaymentId(), payment.getTenant().getEmail());
                    notificationService.notifyPaymentDueSoon(payment.getPaymentId(), 3);
                } else if (daysUntilDue == 1) {
                    // 1-day reminder
                    logger.info("Sending 1-day payment reminder for payment {} to tenant {}", 
                            payment.getPaymentId(), payment.getTenant().getEmail());
                    notificationService.notifyPaymentDueSoon(payment.getPaymentId(), 1);
                } else if (daysUntilDue == 0) {
                    // Due today
                    logger.info("Sending due today notification for payment {} to tenant {}", 
                            payment.getPaymentId(), payment.getTenant().getEmail());
                    notificationService.notifyPaymentDueToday(payment.getPaymentId());
                }
            } catch (Exception e) {
                logger.error("Failed to send payment reminder for payment {}: {}", 
                        payment.getPaymentId(), e.getMessage());
            }
        }
        
        logger.info("Completed upcoming payment due date check.");
    }
    
    /**
     * Check for overdue payments and send alerts to both tenant and landlord.
     * Runs every day at 9 AM.
     * 
     * Alert schedule:
     * - 1 day overdue: First overdue alert
     * - 3+ days overdue: Late payment warning (daily until paid)
     */
    @Scheduled(cron = "0 0 9 * * ?") // Every day at 9 AM
    @Transactional
    public void checkOverduePayments() {
        logger.info("Starting overdue payment check...");
        
        LocalDate today = LocalDate.now();
        
        // Find payments that are overdue (past due date and still pending)
        List<Payment> overduePayments = paymentRepository.findLatePaymentsByThreshold(today);
        
        for (Payment payment : overduePayments) {
            LocalDate dueDate = payment.getPaymentDueDate();
            long daysOverdue = ChronoUnit.DAYS.between(dueDate, today);
            
            try {
                // Notify only on specific days to avoid spam
                if (daysOverdue == 1 || daysOverdue == 3 || daysOverdue == 7 || 
                    daysOverdue == 14 || daysOverdue % 7 == 0) {
                    
                    logger.info("Sending overdue payment alert for payment {} ({} days overdue)", 
                            payment.getPaymentId(), daysOverdue);
                    
                    // Notify tenant
                    notificationService.notifyPaymentOverdue(payment.getPaymentId(), (int) daysOverdue);
                    
                    // Notify landlord about late payment (PBI AB9)
                    notificationService.notifyLandlordLatePayment(payment.getPaymentId(), (int) daysOverdue);
                }
            } catch (Exception e) {
                logger.error("Failed to send overdue payment alert for payment {}: {}", 
                        payment.getPaymentId(), e.getMessage());
            }
        }
        
        logger.info("Completed overdue payment check.");
    }
    
    /**
     * Check for leases that are about to expire and send warnings.
     * Runs every day at 10 AM.
     * 
     * Warning schedule:
     * - 30 days before: Early notice
     * - 14 days before: Two week warning
     * - 7 days before: One week warning
     * - 3 days before: Urgent renewal reminder
     */
    @Scheduled(cron = "0 0 10 * * ?") // Every day at 10 AM
    @Transactional
    public void checkExpiringLeases() {
        logger.info("Starting lease expiration check...");
        
        LocalDate today = LocalDate.now();
        
        // Get all active leases
        List<LeaseAgreement> activeLeases = leaseRepository.findByLeaseStatus(
                LeaseAgreement.LeaseStatus.ACTIVE);
        
        for (LeaseAgreement lease : activeLeases) {
            LocalDate endDate = lease.getEndDate();
            long daysUntilExpiry = ChronoUnit.DAYS.between(today, endDate);
            
            try {
                if (daysUntilExpiry == 30 || daysUntilExpiry == 14 || 
                    daysUntilExpiry == 7 || daysUntilExpiry == 3) {
                    
                    logger.info("Sending lease expiration warning for lease {} ({} days until expiry)", 
                            lease.getLeaseId(), daysUntilExpiry);
                    
                    // Notify both tenant and landlord
                    notificationService.notifyLeaseExpiringSoon(lease.getLeaseId(), (int) daysUntilExpiry);
                }
            } catch (Exception e) {
                logger.error("Failed to send lease expiration warning for lease {}: {}", 
                        lease.getLeaseId(), e.getMessage());
            }
        }
        
        logger.info("Completed lease expiration check.");
    }
}
