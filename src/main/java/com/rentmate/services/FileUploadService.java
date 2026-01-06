package com.rentmate.services;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.message.MessageAttachmentDTO;

/**
 * Service interface for file upload operations. Handles uploading images and
 * documents for messages.
 */
public interface FileUploadService {

    /**
     * Upload a file for a message attachment
     *
     * @param file The file to upload
     * @param messageId The message ID to associate with
     * @return The created attachment DTO
     */
    MessageAttachmentDTO uploadMessageAttachment(MultipartFile file, Long messageId);

    /**
     * Upload multiple files for a message
     *
     * @param files List of files to upload
     * @param messageId The message ID to associate with
     * @return List of created attachment DTOs
     */
    List<MessageAttachmentDTO> uploadMessageAttachments(List<MultipartFile> files, Long messageId);

    /**
     * Delete an attachment
     *
     * @param attachmentId The attachment ID to delete
     */
    void deleteAttachment(Long attachmentId);

    /**
     * Get all attachments for a message
     *
     * @param messageId The message ID
     * @return List of attachment DTOs
     */
    List<MessageAttachmentDTO> getAttachmentsByMessageId(Long messageId);

    /**
     * Validate if a file is an allowed type (image or document)
     *
     * @param file The file to validate
     * @return true if the file type is allowed
     */
    boolean isValidFileType(MultipartFile file);
}
