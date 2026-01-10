package com.rentmate.services;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.enums.DocumentType;
import com.rentmate.models.Document;

public interface DocumentService {
    Document upload(MultipartFile file, String name, DocumentType type, String uploadedByEmail, Long propertyId) throws IOException;

    List<Document> list(String uploadedByEmail);

    List<Document> listByPropertyIds(List<Long> propertyIds, String email);

    List<Document> listAll();

    Document getById(Long documentId);

    Resource loadAsResource(Long documentId);

    void deleteDocument(Long documentId);
}
