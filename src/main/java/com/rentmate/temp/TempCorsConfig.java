package com.rentmate.temp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * =============================================================================
 * CORS CONFIGURATION - ALLOWS FRONTEND TO CONNECT TO BACKEND
 * =============================================================================
 * 
 * This file is CRITICAL for the Frontend-Backend connection!
 * 
 * Without CORS configuration, browsers will BLOCK requests from the frontend
 * to the backend because they run on different ports (3000 vs 8080).
 * 
 * ┌─────────────────────────────────────────────────────────────────────────┐
 * │                         CORS FLOW DIAGRAM                               │
 * ├─────────────────────────────────────────────────────────────────────────┤
 * │                                                                         │
 * │   FRONTEND                           BACKEND                            │
 * │   localhost:3000                     localhost:8080                     │
 * │                                                                         │
 * │   ┌─────────────┐                    ┌─────────────┐                   │
 * │   │ Browser     │ ──── Request ────► │ Spring Boot │                   │
 * │   │ JavaScript  │                    │ Controller  │                   │
 * │   └─────────────┘                    └──────┬──────┘                   │
 * │         ▲                                   │                           │
 * │         │                                   ▼                           │
 * │         │                         ┌─────────────────┐                  │
 * │         │                         │ TempCorsConfig  │                  │
 * │         │                         │ checks if       │                  │
 * │         │                         │ origin allowed  │                  │
 * │         │                         └────────┬────────┘                  │
 * │         │                                  │                            │
 * │         │        ✓ Origin: localhost:3000  │                            │
 * │         │        ✓ Method: POST allowed    │                            │
 * │         │        ✓ Credentials: allowed    │                            │
 * │         │                                  │                            │
 * │         └─────────── Response ◄────────────┘                            │
 * │                                                                         │
 * └─────────────────────────────────────────────────────────────────────────┘
 * 
 * RELATED FILES:
 * - Frontend API calls: client/src/lib/api.ts
 * - Backend endpoints: TempAuthController.java, HealthController.java
 * - Database config: application.properties
 * 
 * @author RentMate Team
 */
@Configuration
public class TempCorsConfig {

    /**
     * Creates a WebMvcConfigurer bean that sets up CORS mappings.
     * This allows the frontend to make HTTP requests to the backend
     * without being blocked by browser security policies.
     * 
     * @return WebMvcConfigurer with CORS settings
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                registry.addMapping("/**")  // Apply CORS to all endpoints
                        // Allow requests from React development server
                        .allowedOrigins(
                            "http://localhost:3000",   // Vite dev server
                            "http://127.0.0.1:3000",    // Alternative localhost
                            "http://0.0.0.0:3000",           // IPv4 public address
                            "http://3.104.89.222:3000"            // IPv4 public ip
                        )
                        // HTTP methods that are allowed
                        .allowedMethods(
                            "GET",      // Read operations
                            "POST",     // Create operations
                            "PUT",      // Update operations
                            "DELETE",   // Delete operations
                            "PATCH",    // Partial update operations
                            "OPTIONS"   // Pre-flight requests
                        )
                        // Allow all headers (including Authorization for JWT)
                        .allowedHeaders("*")
                        // Expose headers that frontend might need to read
                        .exposedHeaders(
                            "Authorization",
                            "Content-Type",
                            "X-Total-Count"  // Useful for pagination
                        )
                        // Allow cookies/credentials to be sent
                        .allowCredentials(true)
                        // Cache preflight response for 1 hour (in seconds)
                        .maxAge(3600);
            }
        };
    }
}
