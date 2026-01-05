package com.rentmate.dto.message;

import java.time.LocalDateTime;

import com.rentmate.models.MessageAttachment;

/**
 * DTO for message attachment information. Contains file metadata for displaying
 * and downloading attachments.
 */
public class MessageAttachmentDTO {

    private Long attachmentId;
    private Long messageId;
    private String fileName;
    private String filePath;
    private String fileType;
    private Long fileSize;
    private LocalDateTime uploadedAt;
    private boolean isImage;

    public MessageAttachmentDTO() {
    }

    public MessageAttachmentDTO(Long attachmentId, Long messageId, String fileName,
            String filePath, String fileType, Long fileSize,
            LocalDateTime uploadedAt) {
        this.attachmentId = attachmentId;
        this.messageId = messageId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.uploadedAt = uploadedAt;
        this.isImage = fileType != null && fileType.startsWith("image/");
    }

    /**
     * Convert a MessageAttachment entity to DTO
     */
    public static MessageAttachmentDTO fromEntity(MessageAttachment attachment) {
        MessageAttachmentDTO dto = new MessageAttachmentDTO();
        dto.setAttachmentId(attachment.getAttachmentId());
        dto.setMessageId(attachment.getMessage().getMessageId());
        dto.setFileName(attachment.getFileName());
        dto.setFilePath(attachment.getFilePath());
        dto.setFileType(attachment.getFileType());
        dto.setFileSize(attachment.getFileSize());
        dto.setUploadedAt(attachment.getUploadedAt());
        String fileType = attachment.getFileType();
        dto.setImage(fileType != null && fileType.startsWith("image/"));
        return dto;
    }

    // Getters and Setters
    public Long getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(Long attachmentId) {
        this.attachmentId = attachmentId;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public boolean isImage() {
        return isImage;
    }

    public void setImage(boolean image) {
        isImage = image;
    }
}
