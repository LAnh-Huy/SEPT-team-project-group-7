package com.rentmate.config;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// This class configures how we serve static files like images.
// In our app, property listings have images that need to be viewable by users.
//
// How the image serving flow works:
// 1. Landlord uploads a property image through PropertyImageController
// 2. The image file is saved to src/main/resources/img/properties/ folder
// 3. The file path is stored in the database (PropertyImage table)
// 4. When a user views properties, the frontend requests the image URL like /img/properties/house1.jpg
// 5. This configuration tells Spring where to look for files matching /img/**
// 6. Spring serves the actual file from the filesystem
// 7. The image displays in the user's browser
//
// This works with:
// - PropertyImageController.java (handles image uploads)
// - ImageService.java (saves images to disk)
// - PropertyImage.java (database model storing image paths)
// - Frontend components that display property images
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // Get the absolute path to the project directory
        String projectPath = Paths.get("").toAbsolutePath().toString();
        
        // Map URL pattern /img/** to physical folder src/main/resources/img/
        // For example: /img/properties/photo.jpg -> src/main/resources/img/properties/photo.jpg
        registry.addResourceHandler("/img/**")
                .addResourceLocations("file:" + projectPath + "/src/main/resources/img/")
                // Cache images for 1 hour (3600 seconds) to reduce server load
                // Browsers will store the image locally and reuse it instead of downloading again
                .setCachePeriod(3600);
        // Serve uploaded documents from src/main/resources/docs/
        // Example: /docs/manual.pdf -> src/main/resources/docs/manual.pdf
        registry.addResourceHandler("/docs/**")
            .addResourceLocations("file:" + projectPath + "/src/main/resources/docs/")
            .setCachePeriod(3600);
        // Serve uploaded files (proof of payments, etc.) from uploads/
        // Example: /uploads/payments/1/proof_123.jpg -> uploads/payments/1/proof_123.jpg
        registry.addResourceHandler("/uploads/**")
            .addResourceLocations("file:" + projectPath + "/uploads/")
            .setCachePeriod(3600);
    }
}
