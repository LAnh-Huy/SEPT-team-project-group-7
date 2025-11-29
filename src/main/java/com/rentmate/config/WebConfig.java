package com.rentmate.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration for serving static resources like property images.
 * Images stored in src/main/resources/img/ will be accessible via /img/ URL path.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // Serve property images from src/main/resources/img/
        registry.addResourceHandler("/img/**")
                .addResourceLocations("file:src/main/resources/img/")
                .setCachePeriod(3600); // Cache for 1 hour
    }
}
