package com.rentmate.schedulers;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.rentmate.enums.AttentionLevel;
import com.rentmate.enums.ProgressStatus;
import com.rentmate.models.MaintenanceReminder;
import com.rentmate.models.MaintenanceRequest;
import com.rentmate.repositories.MaintenanceReminderRepository;
import com.rentmate.repositories.MaintenanceRequestRepository;
import com.rentmate.services.NotificationService;

/**
 * Scheduled tasks for maintenance request reminders.
 * Handles automatic notifications for:
 * - Pending maintenance requests that haven't been addressed
 * - Custom user-created reminders
 * - High priority items that need urgent attention
 */
@Component
public class MaintenanceReminderScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(MaintenanceReminderScheduler.class);
    
    @Autowired
    private MaintenanceRequestRepository maintenanceRequestRepository;
    
    @Autowired
    private MaintenanceReminderRepository reminderRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * Check for pending maintenance requests and send reminders to landlords.
     * Runs every day at 9 AM.
     * 
     * Reminder logic:
     * - URGENT priority: Remind if pending > 1 day
     * - HIGH priority: Remind if pending > 2 days
     * - MEDIUM priority: Remind if pending > 5 days
     * - LOW priority: Remind if pending > 7 days
     */
    @Scheduled(cron = "0 0 9 * * ?") // Every day at 9 AM
    @Transactional
    public void checkPendingMaintenanceRequests() {
        logger.info("Starting pending maintenance request check...");
        
        List<MaintenanceRequest> pendingRequests = maintenanceRequestRepository
                .findByStatusOrderByCreatedAtDesc(ProgressStatus.SUBMITTED);
        
        LocalDateTime now = LocalDateTime.now();
        
        for (MaintenanceRequest request : pendingRequests) {
            long daysPending = ChronoUnit.DAYS.between(request.getCreatedAt(), now);
            
            int thresholdDays = getThresholdDays(request.getPriority());
            
            if (daysPending >= thresholdDays) {
                logger.info("Sending reminder for request {} (pending {} days, priority: {})",
                        request.getRequestId(), daysPending, request.getPriority());
                
                try {
                    notificationService.notifyPendingMaintenance(
                            request.getRequestId(),
                            (int) daysPending
                    );
                } catch (Exception e) {
                    logger.error("Failed to send pending reminder for request {}: {}",
                            request.getRequestId(), e.getMessage());
                }
            }
        }
        
        logger.info("Completed pending maintenance request check.");
    }
    
    /**
     * Check for maintenance requests that are in progress but stalled.
     * Notify both landlord and tenant if no progress for extended period.
     * Runs every day at 10 AM.
     */
    @Scheduled(cron = "0 0 10 * * ?") // Every day at 10 AM
    @Transactional
    public void checkStalledMaintenanceRequests() {
        logger.info("Starting stalled maintenance request check...");
        
        List<MaintenanceRequest> inProgressRequests = maintenanceRequestRepository
                .findByStatusOrderByCreatedAtDesc(ProgressStatus.IN_PROGRESS);
        
        LocalDateTime now = LocalDateTime.now();
        
        for (MaintenanceRequest request : inProgressRequests) {
            // Calculate days since last update (either started date or updated date)
            LocalDateTime lastUpdate = request.getStartedDate();
            if (lastUpdate == null) {
                lastUpdate = request.getCreatedAt();
            }
            
            long daysSinceUpdate = ChronoUnit.DAYS.between(lastUpdate, now);
            
            // Notify if stalled for more than 7 days
            if (daysSinceUpdate >= 7) {
                logger.info("Sending stalled notification for request {} (stalled {} days)",
                        request.getRequestId(), daysSinceUpdate);
                
                try {
                    // Notify landlord
                    notificationService.notifyPendingMaintenance(
                            request.getRequestId(),
                            (int) daysSinceUpdate
                    );
                    
                    // Notify tenant
                    notificationService.notifyDelayedMaintenanceToTenant(
                            request.getRequestId(),
                            (int) daysSinceUpdate
                    );
                } catch (Exception e) {
                    logger.error("Failed to send stalled notification for request {}: {}",
                            request.getRequestId(), e.getMessage());
                }
            }
        }
        
        logger.info("Completed stalled maintenance request check.");
    }
    
    /**
     * Process custom user-created reminders.
     * Checks every 15 minutes for reminders that need to be triggered.
     */
    @Scheduled(fixedRate = 900000) // Every 15 minutes (900,000 ms)
    @Transactional
    public void processCustomReminders() {
        logger.info("Processing custom maintenance reminders...");
        
        LocalDateTime now = LocalDateTime.now();
        List<MaintenanceReminder> dueReminders = reminderRepository.findDueReminders(now);
        
        for (MaintenanceReminder reminder : dueReminders) {
            try {
                notificationService.createNotification(
                        reminder.getCreatedBy(),
                        com.rentmate.models.Notification.NotificationType.MAINTENANCE_REMINDER,
                        reminder.getTitle(),
                        reminder.getMessage(),
                        reminder.getMaintenanceRequest() != null ? 
                                reminder.getMaintenanceRequest().getRequestId() : null,
                        "MAINTENANCE_REQUEST"
                );
                
                // Mark reminder as sent
                reminderRepository.markAsSent(reminder.getReminderId());
                
                logger.info("Triggered custom reminder {} for user {}",
                        reminder.getReminderId(), reminder.getCreatedBy().getUserId());
            } catch (Exception e) {
                logger.error("Failed to process reminder {}: {}",
                        reminder.getReminderId(), e.getMessage());
            }
        }
        
        logger.info("Completed processing {} custom reminders.", dueReminders.size());
    }
    
    /**
     * Get threshold days for sending reminders based on priority level.
     */
    private int getThresholdDays(AttentionLevel priority) {
        switch (priority) {
            case URGENT:
                return 1;
            case HIGH:
                return 2;
            case MEDIUM:
                return 5;
            case LOW:
            default:
                return 7;
        }
    }
}
