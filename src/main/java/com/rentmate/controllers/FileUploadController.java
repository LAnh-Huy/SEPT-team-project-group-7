package com.rentmate.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.message.MessageAttachmentDTO;
import com.rentmate.services.FileUploadService;

import jakarta.persistence.EntityNotFoundException;

/**
 * Controller for handling file uploads and downloads. Supports image and
 * document attachments for messages.
 *
 * Endpoints: - POST /api/uploads/messages/{messageId} - Upload files for a
 * message - GET /api/uploads/messages/{filename} - Download/view a file -
 * DELETE /api/uploads/attachments/{attachmentId} - Delete an attachment - GET
 * /api/uploads/attachments/message/{messageId} - Get attachments for a message
 */
@RestController
@RequestMapping("/api/uploads")
public class FileUploadController {

    private final FileUploadService fileUploadService;
    private final Path uploadPath;

    @Autowired
    public FileUploadController(FileUploadService fileUploadService) {
        this.fileUploadService = fileUploadService;
        this.uploadPath = Paths.get("src/main/resources/uploads/messages").toAbsolutePath().normalize();
    }

    /**
     * Upload files to attach to a message POST
     * /api/uploads/messages/{messageId}
     */
    @PostMapping("/messages/{messageId}")
    public ResponseEntity<?> uploadFiles(
            @PathVariable Long messageId,
            @RequestParam("files") List<MultipartFile> files) {
        try {
            if (files == null || files.isEmpty()) {
                return ResponseEntity.badRequest().body(errorResponse("No files provided"));
            }

            List<MessageAttachmentDTO> attachments = fileUploadService.uploadMessageAttachments(files, messageId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Files uploaded successfully");
            response.put("attachments", attachments);
            response.put("count", attachments.size());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(errorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to upload files: " + e.getMessage()));
        }
    }

    /**
     * Serve a file GET /api/uploads/messages/{filename}
     */
    @GetMapping("/messages/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        try {
            Path filePath = uploadPath.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            // Determine content type
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .header("X-Frame-Options", "SAMEORIGIN")
                    .header("Content-Security-Policy", "frame-ancestors 'self'")
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete an attachment DELETE /api/uploads/attachments/{attachmentId}
     */
    @DeleteMapping("/attachments/{attachmentId}")
    public ResponseEntity<?> deleteAttachment(@PathVariable Long attachmentId) {
        try {
            fileUploadService.deleteAttachment(attachmentId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Attachment deleted successfully");

            return ResponseEntity.ok(response);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to delete attachment: " + e.getMessage()));
        }
    }

    /**
     * Get all attachments for a message GET
     * /api/uploads/attachments/message/{messageId}
     */
    @GetMapping("/attachments/message/{messageId}")
    public ResponseEntity<?> getAttachmentsByMessage(@PathVariable Long messageId) {
        try {
            List<MessageAttachmentDTO> attachments = fileUploadService.getAttachmentsByMessageId(messageId);
            return ResponseEntity.ok(attachments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse("Failed to get attachments: " + e.getMessage()));
        }
    }

    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        return error;
    }
}
