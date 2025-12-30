package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentmate.models.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findAllByOrderByUploadedAtDesc();

    List<Document> findByUploadedByEmailOrderByUploadedAtDesc(String uploadedByEmail);
}
