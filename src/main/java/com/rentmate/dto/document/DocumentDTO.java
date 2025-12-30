package com.rentmate.dto.document;

import java.time.LocalDateTime;

import com.rentmate.enums.DocumentType;
import com.rentmate.models.Document;

public class DocumentDTO {
    private Long id;
    private String name;
    private DocumentType type;
    private String originalFilename;
    private String contentType;
    private Long sizeBytes;
    private LocalDateTime uploadedAt;
    private String uploadedByEmail;
    private String downloadUrl;
    private String previewUrl;

    public static DocumentDTO fromEntity(Document document) {
        DocumentDTO dto = new DocumentDTO();
        dto.id = document.getDocumentId();
        dto.name = document.getDisplayName();
        dto.type = document.getDocumentType();
        dto.originalFilename = document.getOriginalFilename();
        dto.contentType = document.getContentType();
        dto.sizeBytes = document.getSizeBytes();
        dto.uploadedAt = document.getUploadedAt();
        dto.uploadedByEmail = document.getUploadedByEmail();
        dto.downloadUrl = "/api/documents/" + document.getDocumentId() + "/download";
        dto.previewUrl = "/api/documents/" + document.getDocumentId() + "/preview";
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public DocumentType getType() {
        return type;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getSizeBytes() {
        return sizeBytes;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public String getUploadedByEmail() {
        return uploadedByEmail;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public String getPreviewUrl() {
        return previewUrl;
    }
}
