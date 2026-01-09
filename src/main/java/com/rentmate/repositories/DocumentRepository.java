package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rentmate.models.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findAllByOrderByUploadedAtDesc();

    List<Document> findByUploadedByEmailOrderByUploadedAtDesc(String uploadedByEmail);

    List<Document> findByPropertyIdOrderByUploadedAtDesc(Long propertyId);

    List<Document> findByPropertyIdInOrderByUploadedAtDesc(List<Long> propertyIds);

    @Query("SELECT d FROM Document d WHERE d.propertyId IN :propertyIds OR d.uploadedByEmail = :email ORDER BY d.uploadedAt DESC")
    List<Document> findByPropertyIdsOrUploadedByEmail(@Param("propertyIds") List<Long> propertyIds, @Param("email") String email);
}
