package com.rentmate.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.message.MessageAttachmentDTO;
import com.rentmate.models.Message;
import com.rentmate.models.MessageAttachment;
import com.rentmate.repositories.MessageAttachmentRepository;
import com.rentmate.repositories.MessageRepository;
import com.rentmate.services.FileUploadService;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;

/**
 * Implementation of FileUploadService. Handles file uploads for message
 * attachments. Files are stored in src/main/resources/uploads/messages/
 */
@Service
@Transactional
public class FileUploadServiceImpl implements FileUploadService {

    // Allowed MIME types for images
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp"
    );

    // Allowed MIME types for documents
    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain",
            "text/csv"
    );

    // Maximum file size: 10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final MessageAttachmentRepository attachmentRepository;
    private final MessageRepository messageRepository;

    // Upload directory path - relative to src/main/resources
    private Path uploadPath;

    @Autowired
    public FileUploadServiceImpl(MessageAttachmentRepository attachmentRepository,
            MessageRepository messageRepository) {
        this.attachmentRepository = attachmentRepository;
        this.messageRepository = messageRepository;
    }

    @PostConstruct
    public void init() {
        // Set upload path to src/main/resources/uploads/messages
        this.uploadPath = Paths.get("src/main/resources/uploads/messages").toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory: " + uploadPath, e);
        }
    }

    @Override
    public MessageAttachmentDTO uploadMessageAttachment(MultipartFile file, Long messageId) {
        // Validate file
        validateFile(file);

        // Find the message
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found with ID: " + messageId));

        // Generate unique filename
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = getFileExtension(originalFilename);
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

        try {
            // Save file to disk
            Path targetLocation = this.uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Create attachment entity
            MessageAttachment attachment = new MessageAttachment();
            attachment.setMessage(message);
            attachment.setFileName(originalFilename);
            attachment.setFilePath("/api/uploads/messages/" + uniqueFilename);
            attachment.setFileType(file.getContentType());
            attachment.setFileSize(file.getSize());

            MessageAttachment saved = attachmentRepository.save(attachment);
            return MessageAttachmentDTO.fromEntity(saved);

        } catch (IOException e) {
            throw new RuntimeException("Could not store file " + originalFilename, e);
        }
    }

    @Override
    public List<MessageAttachmentDTO> uploadMessageAttachments(List<MultipartFile> files, Long messageId) {
        List<MessageAttachmentDTO> attachments = new ArrayList<>();
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                attachments.add(uploadMessageAttachment(file, messageId));
            }
        }
        return attachments;
    }

    @Override
    public void deleteAttachment(Long attachmentId) {
        MessageAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new EntityNotFoundException("Attachment not found with ID: " + attachmentId));

        // Delete file from disk
        try {
            String filename = attachment.getFilePath().replace("/api/uploads/messages/", "");
            Path filePath = this.uploadPath.resolve(filename);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log error but continue with database deletion
            System.err.println("Could not delete file: " + e.getMessage());
        }

        // Delete from database
        attachmentRepository.delete(attachment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageAttachmentDTO> getAttachmentsByMessageId(Long messageId) {
        return attachmentRepository.findByMessage_MessageId(messageId).stream()
                .map(MessageAttachmentDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isValidFileType(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null
                && (ALLOWED_IMAGE_TYPES.contains(contentType) || ALLOWED_DOCUMENT_TYPES.contains(contentType));
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum limit of 10MB");
        }

        if (!isValidFileType(file)) {
            throw new IllegalArgumentException("File type not allowed. Allowed types: images (JPEG, PNG, GIF, WEBP, BMP) and documents (PDF, DOC, DOCX, XLS, XLSX, TXT, CSV)");
        }

        // Check for potentially dangerous file names
        String filename = file.getOriginalFilename();
        if (filename != null && (filename.contains("..") || filename.contains("/"))) {
            throw new IllegalArgumentException("Invalid file name");
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}
