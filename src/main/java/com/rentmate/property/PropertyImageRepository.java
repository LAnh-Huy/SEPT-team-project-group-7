package com.rentmate.property;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository for PropertyImage entity.
 * Handles database operations for property images.
 */
@Repository
public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {

    /**
     * Find all images for a specific property, ordered by display order.
     */
    List<PropertyImage> findByPropertyPropertyIdOrderByDisplayOrderAsc(Long propertyId);

    /**
     * Find the primary image for a property.
     */
    Optional<PropertyImage> findByPropertyPropertyIdAndIsPrimaryTrue(Long propertyId);

    /**
     * Count images for a property.
     */
    long countByPropertyPropertyId(Long propertyId);

    /**
     * Delete all images for a property.
     */
    void deleteByPropertyPropertyId(Long propertyId);

    /**
     * Find images by property.
     */
    @Query("SELECT pi FROM PropertyImage pi WHERE pi.property.propertyId = :propertyId ORDER BY pi.displayOrder ASC")
    List<PropertyImage> findByPropertyId(@Param("propertyId") Long propertyId);
}
