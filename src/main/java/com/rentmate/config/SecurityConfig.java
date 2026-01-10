package com.rentmate.config;

import java.io.PrintWriter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// This is the main security configuration for our entire application.
// It controls what endpoints are public vs protected, and how authentication works.
//
// How security flows through the app:
// 1. User tries to access an endpoint (like /api/properties)
// 2. Spring Security checks the rules defined in filterChain() below
// 3. If the endpoint is public (/api/health, /api/auth/login), let them through
// 4. If the endpoint needs authentication, check if they have a valid JWT token (via JwtRequestFilter)
// 5. If authenticated, forward to the controller; if not, return 401 Unauthorized
//
// We use JWT (token-based) authentication instead of traditional sessions because:
// - It's stateless (backend doesn't need to remember who's logged in)
// - Works better for REST APIs and mobile apps
// - The token itself contains the user info (no database lookup needed every request)
//
// This configuration works with:
// - JwtRequestFilter.java (checks tokens on protected endpoints)
// - JwtUtils.java (creates and validates tokens)
// - AuthController.java (handles login/register/logout)
// - All other controllers (protected by these rules)
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Password encoder using BCrypt algorithm.
    // BCrypt is a secure way to hash passwords - it automatically adds "salt" (random data)
    // so even if two users have the same password, the hashes will be different.
    // When a user registers, we hash their password before storing it.
    // When they log in, we hash what they typed and compare it to the stored hash.
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Main security configuration - defines which endpoints need authentication and which are public.
    // This is like setting up security rules for different parts of our building.
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF protection.
                // CSRF is for traditional form-based websites, but we use JWT tokens instead.
                // JWT tokens in HTTP-only cookies provide protection against CSRF naturally.
                .csrf(AbstractHttpConfigurer::disable)
                // Disable HTTP Basic authentication popup
                .httpBasic(AbstractHttpConfigurer::disable)
                // Disable form login
                .formLogin(AbstractHttpConfigurer::disable)
                // Define which endpoints require authentication and which are public
                .authorizeHttpRequests(auth -> auth
                // These endpoints are PUBLIC - anyone can access without logging in
                .requestMatchers(
                        "/api/health/**", // Check if server is running
                        "/api/auth/**", // Login, register, logout
                        "/api/mock/**", // Test data endpoints (should be removed in production)
                        "/api/public/**", // Any other public resources
                        "/img/**", // Property images
                        "/uploads/**", // Uploaded files (payments, etc.)
                        "/docs/**" // Documents
                ).permitAll()
                // Future: Add role-based restrictions here
                // For example, only landlords should access landlord endpoints:
                // .requestMatchers("/api/landlord/**").hasAuthority("LANDLORD")
                // .requestMatchers("/api/tenant/**").hasAuthority("TENANT")
                // .requestMatchers("/api/property-manager/**").hasAuthority("PROPERTY_MANAGER")

                // For now in development, all other endpoints are open
                // In production, change this to .authenticated() so users must log in
                .anyRequest().permitAll()
                )
                // Use stateless sessions (don't store session data on server).
                //
                // Handle authentication errors by returning JSON instead of HTML
                .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    PrintWriter writer = response.getWriter();
                    writer.write("{\"success\":false,\"message\":\"Authentication required\"}");
                    writer.flush();
                })
                ) // Each request must include a JWT token to prove identity.
                // This is different from traditional web apps that use session cookies.
                .sessionManagement(session
                        -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // Allow iframes from same origin (needed for PDF preview)
                .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin())
                );

        // Future: Add JWT filter here to check tokens on protected endpoints
        // .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // Provides the authentication manager that handles login requests.
    // When a user tries to log in, this manager coordinates checking their credentials.
    // It works with UserDetailsServiceImpl to load user data and BCryptPasswordEncoder to check passwords.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
