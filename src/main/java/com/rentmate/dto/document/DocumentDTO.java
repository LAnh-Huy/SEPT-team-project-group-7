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
    private Long propertyId;
    private String propertyName;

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
        dto.propertyId = document.getPropertyId();
        return dto;
    }

    public static DocumentDTO fromEntity(Document document, String propertyName) {
        DocumentDTO dto = fromEntity(document);
        dto.propertyName = propertyName;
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

    public Long getPropertyId() {
        return propertyId;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }
}
