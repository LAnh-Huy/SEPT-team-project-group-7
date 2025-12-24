package com.rentmate.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rentmate.models.PropertyImage;

// Database access layer for PropertyImage entities.
// Provides queries for managing property photos.
//
// How property images are organized:
// - Each property can have 1-10 images
// - One image is marked as "primary" (shown in property listings)
// - Images have a displayOrder field (1, 2, 3...) that determines their sequence in galleries
// - Images are stored on disk, this repository manages the metadata
//
// Available queries:
// - findByPropertyPropertyIdOrderByDisplayOrderAsc: Get all images for a property in display order
// - findByPropertyPropertyIdAndIsPrimaryTrue: Find the primary/featured image
// - countByPropertyPropertyId: Check how many images a property has (validate max 10)
// - deleteByPropertyPropertyId: Remove all images when a property is deleted
//
// These support:
// - Property listings showing the primary image
// - Image galleries on property detail pages
// - Image upload validation (max 10 per property)
// - Bulk deletion when properties are removed
//
// Related files:
// - PropertyImageController.java (upload/delete endpoints)
// - PropertyImageService.java (business logic)
// - PropertyImage.java (entity model)
@Repository
public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {

    // Get all images for a property, sorted by display order (1, 2, 3...)
    List<PropertyImage> findByPropertyPropertyIdOrderByDisplayOrderAsc(Long propertyId);

    // Find the primary/featured image for a property
    Optional<PropertyImage> findByPropertyPropertyIdAndIsPrimaryTrue(Long propertyId);

    // Count how many images a property has (for validation - max 10 allowed)
    long countByPropertyPropertyId(Long propertyId);

    // Delete all images when a property is removed
    void deleteByPropertyPropertyId(Long propertyId);

    // Alternative way to get images by property ID using JPQL query
    @Query("SELECT pi FROM PropertyImage pi WHERE pi.property.propertyId = :propertyId ORDER BY pi.displayOrder ASC")
    List<PropertyImage> findByPropertyId(@Param("propertyId") Long propertyId);
}
