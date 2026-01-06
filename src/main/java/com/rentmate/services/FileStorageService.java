package com.rentmate.services;

import java.io.IOException;
import java.nio.file.Path;

import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.message.MessageAttachmentDTO;

/**
 * Service interface for handling file uploads for message attachments.
 * Supports image file uploads with validation.
 */
public interface FileStorageService {
    
    /**
     * Store an uploaded file
     * @param file The uploaded file
     * @param messageId The message ID
     * @return MessageAttachmentDTO with file information
     * @throws IOException If file storage fails
     */
    MessageAttachmentDTO storeFile(MultipartFile file, Long messageId) throws IOException;
    
    /**
     * Load a file as Path
     * @param fileName The file name
     * @return Path to the file
     */
    Path loadFile(String fileName);
    
    /**
     * Delete a file
     * @param fileName The file name
     */
    void deleteFile(String fileName);
    
    /**
     * Validate file type (only images allowed)
     * @param file The file to validate
     * @return true if valid, false otherwise
     */
    boolean isValidImageFile(MultipartFile file);
    
    /**
     * Validate file size
     * @param file The file to validate
     * @param maxSizeInMB Maximum size in MB
     * @return true if valid, false otherwise
     */
    boolean isValidFileSize(MultipartFile file, int maxSizeInMB);
}
