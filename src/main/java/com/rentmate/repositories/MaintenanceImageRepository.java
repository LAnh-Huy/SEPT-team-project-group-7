package com.rentmate.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rentmate.models.MaintenanceImage;

/**
 * Repository for MaintenanceImage entity.
 * Provides database operations for maintenance request images.
 */
@Repository
public interface MaintenanceImageRepository extends JpaRepository<MaintenanceImage, Long> {

    /**
     * Find all images for a maintenance request
     */
    List<MaintenanceImage> findByMaintenanceRequestRequestIdOrderByUploadedAtAsc(Long requestId);
    
    /**
     * Find all images for a maintenance request with eager fetching of uploadedBy
     */
    @Query("SELECT mi FROM MaintenanceImage mi " +
           "JOIN FETCH mi.uploadedBy " +
           "JOIN FETCH mi.maintenanceRequest " +
           "WHERE mi.maintenanceRequest.requestId = :requestId " +
           "ORDER BY mi.uploadedAt ASC")
    List<MaintenanceImage> findByRequestIdWithUploader(@Param("requestId") Long requestId);
    
    /**
     * Count images for a maintenance request (for enforcing 5 image limit)
     */
    long countByMaintenanceRequestRequestId(Long requestId);
    
    /**
     * Delete all images for a maintenance request
     */
    void deleteByMaintenanceRequestRequestId(Long requestId);
    
    /**
     * Find images uploaded by a specific user
     */
    List<MaintenanceImage> findByUploadedByUserIdOrderByUploadedAtDesc(Long userId);
    
    /**
     * Find an image by ID with eager fetching of relationships
     */
    @Query("SELECT mi FROM MaintenanceImage mi " +
           "JOIN FETCH mi.uploadedBy " +
           "JOIN FETCH mi.maintenanceRequest mr " +
           "JOIN FETCH mr.tenant " +
           "JOIN FETCH mr.landlord " +
           "WHERE mi.imageId = :imageId")
    java.util.Optional<MaintenanceImage> findByIdWithRelations(@Param("imageId") Long imageId);
    
    /**
     * Check if a user uploaded a specific image
     */
    @Query("SELECT CASE WHEN COUNT(mi) > 0 THEN true ELSE false END " +
           "FROM MaintenanceImage mi WHERE mi.imageId = :imageId AND mi.uploadedBy.userId = :userId")
    boolean isImageUploadedByUser(@Param("imageId") Long imageId, @Param("userId") Long userId);
}
