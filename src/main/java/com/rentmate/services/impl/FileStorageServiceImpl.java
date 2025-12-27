package com.rentmate.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.message.MessageAttachmentDTO;
import com.rentmate.services.FileStorageService;

/**
 * Implementation of FileStorageService for managing message attachments.
 * Handles file upload, validation, and storage.
 */
@Service
public class FileStorageServiceImpl implements FileStorageService {
    
    private final Path fileStorageLocation;
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    );
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
        "jpg", "jpeg", "png", "gif", "webp"
    );
    
    public FileStorageServiceImpl(@Value("${file.upload-dir:uploads/messages}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create upload directory!", ex);
        }
    }
    
    @Override
    public MessageAttachmentDTO storeFile(MultipartFile file, Long messageId) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Failed to store empty file");
        }
        
        // Validate file
        if (!isValidImageFile(file)) {
            throw new IOException("Invalid file type. Only JPG, PNG, GIF, and WEBP images are allowed.");
        }
        
        if (!isValidFileSize(file, 10)) { // 10MB limit
            throw new IOException("File size exceeds maximum limit of 10MB");
        }
        
        // Generate unique filename
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = getFileExtension(originalFilename);
        String newFilename = UUID.randomUUID().toString() + "." + fileExtension;
        
        // Copy file to target location
        Path targetLocation = this.fileStorageLocation.resolve(newFilename);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        // Create DTO
        MessageAttachmentDTO dto = new MessageAttachmentDTO();
        dto.setMessageId(messageId);
        dto.setFileName(originalFilename);
        dto.setFilePath(newFilename);
        dto.setFileType(file.getContentType());
        dto.setFileSize(file.getSize());
        
        return dto;
    }
    
    @Override
    public Path loadFile(String fileName) {
        return fileStorageLocation.resolve(fileName).normalize();
    }
    
    @Override
    public void deleteFile(String fileName) {
        try {
            Path filePath = loadFile(fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new RuntimeException("Could not delete file: " + fileName, ex);
        }
    }
    
    @Override
    public boolean isValidImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        
        if (contentType == null || filename == null) {
            return false;
        }
        
        // Check MIME type
        if (!ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            return false;
        }
        
        // Check file extension
        String extension = getFileExtension(filename);
        return ALLOWED_EXTENSIONS.contains(extension.toLowerCase());
    }
    
    @Override
    public boolean isValidFileSize(MultipartFile file, int maxSizeInMB) {
        long maxSizeInBytes = maxSizeInMB * 1024L * 1024L;
        return file.getSize() <= maxSizeInBytes;
    }
    
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
