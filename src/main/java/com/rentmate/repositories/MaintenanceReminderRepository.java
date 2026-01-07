package com.rentmate.repositories;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rentmate.models.MaintenanceReminder;

/**
 * Repository for MaintenanceReminder entity.
 * Provides database operations for custom maintenance reminders (PBI M3).
 */
@Repository
public interface MaintenanceReminderRepository extends JpaRepository<MaintenanceReminder, Long> {

    /**
     * Find all reminders created by a user
     */
    List<MaintenanceReminder> findByCreatedByUserIdAndIsActiveTrueOrderByReminderDateAsc(Long userId);
    
    /**
     * Find reminders that need to be sent (past due and not yet sent)
     */
    @Query("SELECT mr FROM MaintenanceReminder mr " +
           "WHERE mr.isActive = true AND mr.isSent = false AND mr.reminderDate <= :now")
    List<MaintenanceReminder> findDueReminders(@Param("now") LocalDateTime now);
    
    /**
     * Find upcoming reminders for a user
     */
    @Query("SELECT mr FROM MaintenanceReminder mr " +
           "WHERE mr.createdBy.userId = :userId AND mr.isActive = true AND mr.isSent = false " +
           "AND mr.reminderDate > :now ORDER BY mr.reminderDate ASC")
    List<MaintenanceReminder> findUpcomingRemindersByUserId(
            @Param("userId") Long userId, @Param("now") LocalDateTime now);
    
    /**
     * Find reminders for a specific maintenance request
     */
    List<MaintenanceReminder> findByMaintenanceRequestRequestIdAndIsActiveTrueOrderByReminderDateAsc(
            Long requestId);
    
    /**
     * Mark reminder as sent
     */
    @Modifying
    @Query("UPDATE MaintenanceReminder mr SET mr.isSent = true, mr.sentAt = CURRENT_TIMESTAMP " +
           "WHERE mr.reminderId = :reminderId")
    int markAsSent(@Param("reminderId") Long reminderId);
    
    /**
     * Deactivate a reminder
     */
    @Modifying
    @Query("UPDATE MaintenanceReminder mr SET mr.isActive = false " +
           "WHERE mr.reminderId = :reminderId")
    int deactivateReminder(@Param("reminderId") Long reminderId);
    
    /**
     * Delete old sent reminders (for cleanup)
     */
    @Modifying
    @Query("DELETE FROM MaintenanceReminder mr WHERE mr.isSent = true AND mr.sentAt < :cutoffDate")
    int deleteOldSentReminders(@Param("cutoffDate") LocalDateTime cutoffDate);
}
