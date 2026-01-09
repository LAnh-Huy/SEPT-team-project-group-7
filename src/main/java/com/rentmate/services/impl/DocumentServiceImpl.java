package com.rentmate.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.enums.DocumentType;
import com.rentmate.models.Document;
import com.rentmate.repositories.DocumentRepository;
import com.rentmate.services.DocumentService;
import com.rentmate.services.NotificationService;

@Service
public class DocumentServiceImpl implements DocumentService {

    private static final long MAX_FILE_SIZE = 10L * 1024L * 1024L; // 10MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx");

    private final DocumentRepository documentRepository;
    private final NotificationService notificationService;

    // Configurable upload directory; defaults to src/main/resources/docs/
    @Value("${app.documents.upload-dir:src/main/resources/docs}")
    private String uploadDir;

    public DocumentServiceImpl(DocumentRepository documentRepository, NotificationService notificationService) {
        this.documentRepository = documentRepository;
        this.notificationService = notificationService;
    }

    @Override
    public Document upload(MultipartFile file, String name, DocumentType type, String uploadedByEmail, Long propertyId) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        if (!StringUtils.hasText(name)) {
            throw new IllegalArgumentException("Document name is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Document type is required");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds 10MB limit");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        if (!StringUtils.hasText(originalFilename)) {
            throw new IllegalArgumentException("Original filename is missing");
        }

        String extension = getExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Only PDF, DOC, or DOCX files are allowed");
        }

        Path uploadRoot = Paths.get(uploadDir);
        Files.createDirectories(uploadRoot);

        String storedFilename = UUID.randomUUID().toString() + "." + extension;
        Path destination = uploadRoot.resolve(storedFilename).normalize();

        // Basic path traversal protection
        if (!destination.startsWith(uploadRoot.normalize())) {
            throw new IllegalArgumentException("Invalid filename");
        }

        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        Document document = new Document();
        document.setDisplayName(name.trim());
        document.setDocumentType(type);
        document.setStoredFilename(storedFilename);
        document.setOriginalFilename(originalFilename);
        document.setContentType(file.getContentType());
        document.setSizeBytes(file.getSize());
        document.setUploadedAt(LocalDateTime.now());
        document.setUploadedByEmail(StringUtils.hasText(uploadedByEmail) ? uploadedByEmail.trim() : null);
        document.setPropertyId(propertyId);

        Document savedDocument = documentRepository.save(document);
        
        // Send notifications to property members (landlord, tenant, manager)
        if (propertyId != null && StringUtils.hasText(uploadedByEmail)) {
            try {
                notificationService.notifyDocumentUploaded(
                        savedDocument.getDocumentId(), 
                        propertyId, 
                        uploadedByEmail.trim(), 
                        name.trim()
                );
            } catch (Exception e) {
                // Log but don't fail the upload if notification fails
                System.err.println("Failed to send document upload notification: " + e.getMessage());
            }
        }
        
        return savedDocument;
    }

    @Override
    public List<Document> list(String uploadedByEmail) {
        if (StringUtils.hasText(uploadedByEmail)) {
            return documentRepository.findByUploadedByEmailOrderByUploadedAtDesc(uploadedByEmail.trim());
        }
        return documentRepository.findAllByOrderByUploadedAtDesc();
    }

    @Override
    public List<Document> listByPropertyIds(List<Long> propertyIds, String email) {
        if (propertyIds == null || propertyIds.isEmpty()) {
            // Return only documents uploaded by this user
            if (StringUtils.hasText(email)) {
                return documentRepository.findByUploadedByEmailOrderByUploadedAtDesc(email.trim());
            }
            return List.of();
        }
        // Return documents shared with these properties OR uploaded by the user
        if (StringUtils.hasText(email)) {
            return documentRepository.findByPropertyIdsOrUploadedByEmail(propertyIds, email.trim());
        }
        return documentRepository.findByPropertyIdInOrderByUploadedAtDesc(propertyIds);
    }

    @Override
    public Document getById(Long documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));
    }

    @Override
    public Resource loadAsResource(Long documentId) {
        Document document = getById(documentId);

        Path filePath = Paths.get(uploadDir).resolve(document.getStoredFilename()).normalize();
        Resource resource = new FileSystemResource(filePath);
        if (!resource.exists()) {
            throw new IllegalArgumentException("File not found on disk");
        }
        return resource;
    }

    @Override
    public List<Document> listAll() {
        return documentRepository.findAllByOrderByUploadedAtDesc();
    }

    @Override
    public void deleteDocument(Long documentId) {
        Document document = getById(documentId);
        
        // Delete the file from disk
        try {
            Path filePath = Paths.get(uploadDir).resolve(document.getStoredFilename()).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log but don't fail - we still want to delete the DB record
        }
        
        // Delete from database
        documentRepository.delete(document);
    }

    private static String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
