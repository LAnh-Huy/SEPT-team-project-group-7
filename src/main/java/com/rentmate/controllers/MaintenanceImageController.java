package com.rentmate.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.maintenance.MaintenanceImageDTO;
import com.rentmate.models.MaintenanceImage;
import com.rentmate.models.MaintenanceRequest;
import com.rentmate.models.User;
import com.rentmate.repositories.MaintenanceImageRepository;
import com.rentmate.repositories.MaintenanceRequestRepository;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.ImageService;

/**
 * REST Controller for Maintenance Image operations (PBI M4).
 * Allows tenants to upload photos when submitting maintenance requests.
 */
@RestController
@RequestMapping("/api/maintenance/{requestId}/images")
public class MaintenanceImageController {

    @Autowired
    private MaintenanceImageRepository imageRepository;
    
    @Autowired
    private MaintenanceRequestRepository maintenanceRequestRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ImageService imageService;
    
    private static final int MAX_IMAGES_PER_REQUEST = 5;
    
    // Helper to get email from either header or query param
    private String getEmail(String headerEmail, String paramEmail) {
        return headerEmail != null && !headerEmail.isEmpty() ? headerEmail : paramEmail;
    }
    
    /**
     * Upload images for a maintenance request.
     * POST /api/maintenance/{requestId}/images
     * 
     * Accepts multipart/form-data with one or more files.
     */
    @PostMapping
    public ResponseEntity<?> uploadImages(
            @PathVariable Long requestId,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email,
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(required = false) String description) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            MaintenanceRequest request = maintenanceRequestRepository.findById(requestId)
                    .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
            
            // Verify user is the tenant who created the request or the landlord
            boolean isTenant = request.getTenant().getUserId().equals(user.getUserId());
            boolean isLandlord = request.getLandlord().getUserId().equals(user.getUserId());
            
            if (!isTenant && !isLandlord) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Not authorized to upload images for this request"));
            }
            
            // Check existing image count
            long existingCount = imageRepository.countByMaintenanceRequestRequestId(requestId);
            if (existingCount + files.size() > MAX_IMAGES_PER_REQUEST) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Maximum " + MAX_IMAGES_PER_REQUEST + " images allowed per request. " +
                                 "Current: " + existingCount + ", Trying to add: " + files.size()
                ));
            }
            
            List<MaintenanceImageDTO> savedImages = new ArrayList<>();
            
            for (MultipartFile file : files) {
                // Validate file type
                String contentType = file.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    continue; // Skip non-image files
                }
                
                // Save the image file
                String imageUrl = imageService.saveImage(file);
                
                // Create database record
                MaintenanceImage image = new MaintenanceImage(request, imageUrl, description, user);
                MaintenanceImage saved = imageRepository.save(image);
                savedImages.add(MaintenanceImageDTO.fromEntity(saved));
            }
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", savedImages.size() + " image(s) uploaded successfully",
                    "images", savedImages
            ));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to save image: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Get all images for a maintenance request.
     * GET /api/maintenance/{requestId}/images
     */
    @GetMapping
    public ResponseEntity<?> getImages(
            @PathVariable Long requestId,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Use eager fetch to avoid lazy loading issues with tenant and landlord
            MaintenanceRequest request = maintenanceRequestRepository.findByIdWithUsers(requestId)
                    .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
            
            // Verify user is the tenant, landlord, or property manager
            boolean isTenant = request.getTenant().getUserId().equals(user.getUserId());
            boolean isLandlord = request.getLandlord().getUserId().equals(user.getUserId());
            boolean isPropertyManager = user.getUserType() == User.UserType.PROPERTY_MANAGER;
            
            if (!isTenant && !isLandlord && !isPropertyManager) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Not authorized to view images for this request"));
            }
            
            // Use the query that eagerly fetches uploadedBy to avoid lazy loading issues
            List<MaintenanceImage> images = imageRepository.findByRequestIdWithUploader(requestId);
            
            List<MaintenanceImageDTO> dtos = images.stream()
                    .map(MaintenanceImageDTO::fromEntity)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(dtos);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Delete an image from a maintenance request.
     * DELETE /api/maintenance/{requestId}/images/{imageId}
     */
    @DeleteMapping("/{imageId}")
    public ResponseEntity<?> deleteImage(
            @PathVariable Long requestId,
            @PathVariable Long imageId,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            MaintenanceImage image = imageRepository.findById(imageId)
                    .orElseThrow(() -> new RuntimeException("Image not found"));
            
            // Verify image belongs to the specified request
            if (!image.getMaintenanceRequest().getRequestId().equals(requestId)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Image does not belong to this maintenance request"));
            }
            
            // Verify user is the uploader or landlord
            boolean isUploader = image.getUploadedBy().getUserId().equals(user.getUserId());
            boolean isLandlord = image.getMaintenanceRequest().getLandlord().getUserId().equals(user.getUserId());
            
            if (!isUploader && !isLandlord) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Not authorized to delete this image"));
            }
            
            // Delete the file from storage
            try {
                imageService.deleteImage(image.getImageUrl());
            } catch (IOException e) {
                // Log but don't fail - the file might already be gone
                System.err.println("Warning: Could not delete image file: " + e.getMessage());
            }
            
            // Delete from database
            imageRepository.delete(image);
            
            return ResponseEntity.ok(Map.of("message", "Image deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Download/view an image file.
     * GET /api/maintenance/{requestId}/images/{imageId}/download
     */
    @GetMapping("/{imageId}/download")
    public ResponseEntity<?> downloadImage(
            @PathVariable Long requestId,
            @PathVariable Long imageId,
            @RequestHeader(value = "X-User-Email", required = false) String headerEmail,
            @RequestParam(required = false) String email) {
        try {
            String userEmail = getEmail(headerEmail, email);
            if (userEmail == null || userEmail.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Use eager fetch to avoid lazy loading issues
            MaintenanceImage image = imageRepository.findByIdWithRelations(imageId)
                    .orElseThrow(() -> new RuntimeException("Image not found"));
            
            // Verify image belongs to the specified request
            if (!image.getMaintenanceRequest().getRequestId().equals(requestId)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Image does not belong to this maintenance request"));
            }
            
            MaintenanceRequest request = image.getMaintenanceRequest();
            
            // Verify user has access to this request
            boolean isTenant = request.getTenant().getUserId().equals(user.getUserId());
            boolean isLandlord = request.getLandlord().getUserId().equals(user.getUserId());
            boolean isPropertyManager = user.getUserType() == User.UserType.PROPERTY_MANAGER;
            
            if (!isTenant && !isLandlord && !isPropertyManager) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Not authorized to view this image"));
            }
            
            // Read and return the file
            String imageUrl = image.getImageUrl();
            Path imagePath;
            
            // Handle both absolute and relative paths
            if (imageUrl.startsWith("/") || imageUrl.contains(":")) {
                // Absolute path
                imagePath = Paths.get(imageUrl);
            } else {
                // Relative path - resolve from working directory
                imagePath = Paths.get(System.getProperty("user.dir"), imageUrl);
            }
            
            if (!Files.exists(imagePath)) {
                // Try alternate path resolution
                Path altPath = Paths.get(imageUrl);
                if (Files.exists(altPath)) {
                    imagePath = altPath;
                } else {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("error", "Image file not found at: " + imagePath.toString()));
                }
            }
            
            Resource resource = new UrlResource(imagePath.toUri());
            
            // Determine content type
            String contentType = Files.probeContentType(imagePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + imagePath.getFileName() + "\"")
                    .body(resource);
                    
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to read image: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
