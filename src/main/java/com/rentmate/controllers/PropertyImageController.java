package com.rentmate.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.property.PropertyImageDTO;
import com.rentmate.models.Property;
import com.rentmate.models.PropertyImage;
import com.rentmate.models.User;
import com.rentmate.repositories.PropertyImageRepository;
import com.rentmate.repositories.PropertyRepository;
import com.rentmate.repositories.UserRepository;

/**
 * Controller for managing property images. Handles image upload, retrieval, and
 * deletion.
 */
@RestController
@RequestMapping("/api/properties")
public class PropertyImageController {

    private static final String UPLOAD_DIR = "src/main/resources/img/properties/";
    private static final int MAX_IMAGES = 10;
    private static final int MIN_IMAGES = 1;
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png", "image/gif", "image/webp");

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private PropertyImageRepository propertyImageRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Upload images for a property. Minimum 1 image, maximum 10 images.
     */
    @PostMapping("/{propertyId}/images")
    public ResponseEntity<?> uploadImages(
            @PathVariable Long propertyId,
            @RequestHeader("X-User-Email") String email,
            @RequestParam("images") List<MultipartFile> images,
            @RequestParam(value = "primaryIndex", defaultValue = "0") int primaryIndex) {

        // Validate user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate property exists and belongs to user
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        // Check ownership (landlord or property manager)
        if (!property.getLandlordId().equals(user.getUserId())
                && !user.getUserType().equals(User.UserType.PROPERTY_MANAGER)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized to modify this property"));
        }

        // Check current image count
        long currentCount = propertyImageRepository.countByPropertyPropertyId(propertyId);
        if (currentCount + images.size() > MAX_IMAGES) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Maximum " + MAX_IMAGES + " images allowed per property. Current: " + currentCount
            ));
        }

        // Validate images
        if (images.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "At least " + MIN_IMAGES + " image is required"));
        }

        for (MultipartFile image : images) {
            if (image.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Empty file not allowed"));
            }
            if (image.getSize() > MAX_FILE_SIZE) {
                return ResponseEntity.badRequest().body(Map.of("error", "File size exceeds 5MB limit"));
            }
            String contentType = image.getContentType();
            if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Only JPEG, PNG, GIF, and WebP images are allowed"));
            }
        }

        // Create upload directory if not exists
        Path uploadPath = Paths.get(UPLOAD_DIR + propertyId);
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to create upload directory"));
        }

        List<PropertyImageDTO> savedImages = new ArrayList<>();
        int currentOrder = (int) currentCount;

        for (int i = 0; i < images.size(); i++) {
            MultipartFile image = images.get(i);
            try {
                // Generate unique filename
                String originalFilename = image.getOriginalFilename();
                String extension = originalFilename != null
                        ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
                String newFilename = UUID.randomUUID().toString() + extension;

                // Save file
                Path filePath = uploadPath.resolve(newFilename);
                Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                // Create database record
                PropertyImage propertyImage = new PropertyImage();
                propertyImage.setProperty(property);
                propertyImage.setImageUrl("/img/properties/" + propertyId + "/" + newFilename);
                propertyImage.setDisplayOrder(currentOrder + i);
                propertyImage.setIsPrimary(i == primaryIndex && currentCount == 0);

                PropertyImage saved = propertyImageRepository.save(propertyImage);
                savedImages.add(PropertyImageDTO.fromEntity(saved));

                // Set as primary image in property if it's the first image or marked as primary
                if (propertyImage.getIsPrimary()) {
                    property.setPrimaryImageUrl(propertyImage.getImageUrl());
                    propertyRepository.save(property);
                }

            } catch (IOException e) {
                return ResponseEntity.internalServerError().body(Map.of("error", "Failed to save image: " + e.getMessage()));
            }
        }

        return ResponseEntity.ok(Map.of(
                "message", "Images uploaded successfully",
                "images", savedImages
        ));
    }

    /**
     * Get all images for a property.
     */
    @GetMapping("/{propertyId}/images")
    public ResponseEntity<List<PropertyImageDTO>> getPropertyImages(@PathVariable Long propertyId) {
        List<PropertyImage> images = propertyImageRepository.findByPropertyId(propertyId);
        List<PropertyImageDTO> imageDTOs = images.stream()
                .map(PropertyImageDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(imageDTOs);
    }

    /**
     * Delete an image from a property.
     */
    @DeleteMapping("/{propertyId}/images/{imageId}")
    public ResponseEntity<?> deleteImage(
            @PathVariable Long propertyId,
            @PathVariable Long imageId,
            @RequestHeader("X-User-Email") String email) {

        // Validate user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate property
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        // Check ownership
        if (!property.getLandlordId().equals(user.getUserId())
                && !user.getUserType().equals(User.UserType.PROPERTY_MANAGER)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized to modify this property"));
        }

        // Find and validate image
        PropertyImage image = propertyImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        if (!image.getProperty().getPropertyId().equals(propertyId)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Image does not belong to this property"));
        }

        // Check minimum image count
        long currentCount = propertyImageRepository.countByPropertyPropertyId(propertyId);
        if (currentCount <= MIN_IMAGES) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cannot delete. At least " + MIN_IMAGES + " image is required"));
        }

        // Delete file from filesystem
        try {
            String imageUrl = image.getImageUrl();
            Path filePath = Paths.get("src/main/resources" + imageUrl);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log but continue - file might not exist
        }

        // If deleting primary image, set another one as primary
        if (Boolean.TRUE.equals(image.getIsPrimary())) {
            propertyImageRepository.delete(image);
            List<PropertyImage> remainingImages = propertyImageRepository.findByPropertyId(propertyId);
            if (!remainingImages.isEmpty()) {
                PropertyImage newPrimary = remainingImages.get(0);
                newPrimary.setIsPrimary(true);
                propertyImageRepository.save(newPrimary);
                property.setPrimaryImageUrl(newPrimary.getImageUrl());
                propertyRepository.save(property);
            }
        } else {
            propertyImageRepository.delete(image);
        }

        return ResponseEntity.ok(Map.of("message", "Image deleted successfully"));
    }

    /**
     * Set an image as primary for a property.
     */
    @PostMapping("/{propertyId}/images/{imageId}/primary")
    public ResponseEntity<?> setPrimaryImage(
            @PathVariable Long propertyId,
            @PathVariable Long imageId,
            @RequestHeader("X-User-Email") String email) {

        // Validate user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate property
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        // Check ownership
        if (!property.getLandlordId().equals(user.getUserId())
                && !user.getUserType().equals(User.UserType.PROPERTY_MANAGER)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized to modify this property"));
        }

        // Find and validate image
        PropertyImage newPrimary = propertyImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        if (!newPrimary.getProperty().getPropertyId().equals(propertyId)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Image does not belong to this property"));
        }

        // Remove current primary
        propertyImageRepository.findByPropertyPropertyIdAndIsPrimaryTrue(propertyId)
                .ifPresent(current -> {
                    current.setIsPrimary(false);
                    propertyImageRepository.save(current);
                });

        // Set new primary
        newPrimary.setIsPrimary(true);
        propertyImageRepository.save(newPrimary);

        // Update property primary image URL
        property.setPrimaryImageUrl(newPrimary.getImageUrl());
        propertyRepository.save(property);

        return ResponseEntity.ok(Map.of(
                "message", "Primary image updated",
                "image", PropertyImageDTO.fromEntity(newPrimary)
        ));
    }
}
