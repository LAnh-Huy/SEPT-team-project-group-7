package com.rentmate.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.document.DocumentDTO;
import com.rentmate.enums.DocumentType;
import com.rentmate.models.Document;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.services.DocumentService;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final PropertyRepository propertyRepository;

    public DocumentController(DocumentService documentService, PropertyRepository propertyRepository) {
        this.documentService = documentService;
        this.propertyRepository = propertyRepository;
    }

    @PostMapping
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name,
            @RequestParam("type") DocumentType type,
            @RequestParam(value = "propertyId", required = false) Long propertyId,
            @RequestHeader(value = "X-User-Email", required = false) String email) {
        try {
            Document saved = documentService.upload(file, name, type, email, propertyId);
            DocumentDTO dto = DocumentDTO.fromEntity(saved);
            // Add property name if propertyId is set
            if (propertyId != null) {
                propertyRepository.findById(propertyId)
                    .ifPresent(p -> dto.setPropertyName(p.getPropertyName()));
            }
            return ResponseEntity.ok(Map.of(
                    "message", "Document uploaded successfully",
                    "document", dto
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to upload document"));
        }
    }

    @GetMapping
    public ResponseEntity<List<DocumentDTO>> list(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestParam(value = "propertyIds", required = false) List<Long> propertyIds) {
        
        List<Document> documents;
        if (propertyIds != null && !propertyIds.isEmpty()) {
            documents = documentService.listByPropertyIds(propertyIds, email);
        } else {
            documents = documentService.list(email);
        }
        
        // Get property names for all documents
        List<DocumentDTO> docs = new ArrayList<>();
        for (Document doc : documents) {
            DocumentDTO dto = DocumentDTO.fromEntity(doc);
            if (doc.getPropertyId() != null) {
                propertyRepository.findById(doc.getPropertyId())
                    .ifPresent(p -> dto.setPropertyName(p.getPropertyName()));
            }
            docs.add(dto);
        }
        
        return ResponseEntity.ok(docs);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable("id") Long id) {
        Document document = documentService.getById(id);

        Resource resource = documentService.loadAsResource(id);

        String contentType = document.getContentType();
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (contentType != null) {
            try {
                mediaType = MediaType.parseMediaType(contentType);
            } catch (Exception ignored) {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + document.getOriginalFilename().replace("\"", "") + "\"")
                .body(resource);
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<Resource> preview(@PathVariable("id") Long id) {
        Document document = documentService.getById(id);
        Resource resource = documentService.loadAsResource(id);

        String contentType = document.getContentType();
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (contentType != null) {
            try {
                mediaType = MediaType.parseMediaType(contentType);
            } catch (Exception ignored) {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + document.getOriginalFilename().replace("\"", "") + "\"")
                .body(resource);
    }
}
