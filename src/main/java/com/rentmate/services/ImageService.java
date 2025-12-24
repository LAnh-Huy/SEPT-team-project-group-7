package com.rentmate.services;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

// Service interface for handling image uploads and storage.
// This manages saving property images and user profile pictures to the server's file system.
//
// How image uploads work:
// 1. User uploads an image through the frontend (FormData with multipart/form-data)
// 2. Spring receives it as a MultipartFile object
// 3. saveImage() generates a unique filename (UUID + file extension)
// 4. Image is saved to src/main/resources/img/properties/{propertyId}/ or similar
// 5. Returns the file path that gets stored in the database
//
// Available methods:
// - saveImage: Save a single image file
// - updateImage: Replace an existing image (deletes old one)
// - saveMultipleImages: Save multiple images at once (for property galleries)
// - deleteImage: Remove an image from disk
// - findImage: Get the full path to an image file
// - generateFileName: Create unique filename to avoid collisions
//
// Image validation (done before calling this service):
// - Max file size: 5MB
// - Allowed formats: JPEG, PNG, GIF, WebP
// - Max images per property: 10
//
// Note: There's commented-out Firebase Storage code - this app currently uses local file storage
// but could be migrated to cloud storage in the future.
//
// Related files:
// - PropertyImageController.java (property image uploads)
// - UserController.java (profile picture uploads)
// - WebConfig.java (serves image files)
@Service
public interface ImageService {

    // Save a single image and return its file path
    String saveImage(MultipartFile file) throws IOException;

    // Update an image by deleting the old one and saving the new one
    String updateImage(MultipartFile file, String currentImageUrl) throws IOException;

    // Save multiple images at once (for property galleries)
    List<String> saveMultipleImages(List<MultipartFile> files) throws IOException;

    // Delete an image file from disk
    void deleteImage(String name) throws IOException;

    // Find the full path to an image
    String findImage(String imageName);

    // Generate a unique filename: UUID + original file extension
    default String generateFileName(String originalFileName) {
        return UUID.randomUUID() + "." + StringUtils.getFilenameExtension(originalFileName);
    }

    // Commented out - Firebase Storage integration (cloud storage alternative)
    /* 
    default String getImageUrl(String bucketName, String name) {
        return String.format("https://firebasestorage.googleapis.com/v0/b/%s/o/%s?alt=media", bucketName, name);
    }*/
    // Extract filename from a full image URL
    default String getFileNameFromUrl(String imageUrl) {
        return imageUrl.substring(imageUrl.lastIndexOf("/") + 1).split("\\?")[0];
    }

}
