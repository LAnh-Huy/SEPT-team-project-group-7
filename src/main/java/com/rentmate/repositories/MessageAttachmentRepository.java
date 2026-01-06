package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rentmate.models.MessageAttachment;

/**
 * Repository for MessageAttachment entity.
 * Handles database operations for message file attachments.
 */
@Repository
public interface MessageAttachmentRepository extends JpaRepository<MessageAttachment, Long> {
    
    /**
     * Find all attachments for a specific message
     * @param messageId The message ID
     * @return List of attachments
     */
    List<MessageAttachment> findByMessage_MessageId(Long messageId);
    
    /**
     * Delete all attachments for a specific message
     * @param messageId The message ID
     */
    void deleteByMessage_MessageId(Long messageId);
}
