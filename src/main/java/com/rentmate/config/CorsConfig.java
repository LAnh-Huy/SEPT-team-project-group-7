package com.rentmate.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// This class handles Cross-Origin Resource Sharing (CORS) settings.
// CORS is needed because our frontend (running on port 3000) needs to talk to our backend (running on port 8080).
// Without this, web browsers will block requests between different ports for security reasons.
//
// How the flow works:
// 1. User clicks a button in the frontend (React/Vite app on localhost:3000)
// 2. JavaScript makes an API request to our backend (Spring Boot on localhost:8080)
// 3. Browser checks: "Hey, are these two different origins allowed to talk?"
// 4. This configuration says "Yes! localhost:3000 is allowed to send requests"
// 5. Backend processes the request and sends back the response
// 6. Frontend receives the data and displays it to the user
//
// This configuration is tied to:
// - Frontend API calls in client/src/api/axiosInstance.ts
// - All backend controllers that handle HTTP requests
// - The security settings in SecurityConfig.java
@Configuration
public class CorsConfig {

    // Sets up CORS rules that apply to all backend endpoints.
    // Think of this as the gatekeeper that decides which frontend addresses can access our backend.
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                // Apply these CORS rules to all API endpoints (/** means everything)
                registry.addMapping("/**")
                        // List of frontend URLs that are allowed to make requests to our backend.
                        // We include different localhost variations because sometimes the browser
                        // uses 127.0.0.1 or 0.0.0.0 instead of localhost.
                        .allowedOrigins(
                                "http://localhost:3000", // Main development server (Vite)
                                "http://localhost:3001", // Alternative port if 3000 is in use
                                "http://localhost:3002", // Alternative port if 3000/3001 are in use
                                "http://127.0.0.1:3000", // Alternative localhost address
                                "http://127.0.0.1:3001", // Alternative localhost address
                                "http://127.0.0.1:3002", // Alternative localhost address
                                "http://0.0.0.0:3000", // All network interfaces
                                "http://3.104.89.222:3000", // Production server IP
                                "http://rentmate.click", // Custom domain
                                "https://rentmate.click", // Custom domain (HTTPS)
                                "http://rentmate.click:3000", // Custom domain with port
                                "https://rentmate.click:3000" // Custom domain with port (HTTPS)
                        )
                        // HTTP methods the frontend is allowed to use.
                        // GET = fetch data, POST = create new data, PUT = update existing data,
                        // DELETE = remove data, PATCH = partially update, OPTIONS = preflight checks
                        .allowedMethods(
                                "GET",
                                "POST",
                                "PUT",
                                "DELETE",
                                "PATCH",
                                "OPTIONS"
                        )
                        // Allow any headers in requests (like Authorization token, Content-Type, etc.)
                        .allowedHeaders("*")
                        // Tell the browser it's okay to read these specific headers from the response.
                        // This is important for JWT tokens and pagination info.
                        .exposedHeaders(
                                "Authorization", // JWT tokens are often sent in this header
                                "Content-Type", // Type of data being sent
                                "X-Total-Count" // Used for showing total items in lists/tables
                        )
                        // Allow cookies and authentication credentials to be sent with requests.
                        // This is necessary for JWT cookies and session management.
                        .allowCredentials(true)
                        // Cache the CORS check for 1 hour (3600 seconds).
                        // This means the browser doesn't have to ask "is this allowed?" for every single request.
                        .maxAge(3600);
            }
        };
    }
}
