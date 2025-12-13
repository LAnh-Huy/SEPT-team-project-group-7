package com.rentmate.temp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * =============================================================================
 * TEMPORARY SECURITY CONFIGURATION
 * =============================================================================
 * 
 * This is a minimal security configuration to allow the frontend and backend
 * to communicate during development. It provides:
 * 
 * 1. BCrypt password encoding for secure password storage
 * 2. Public access to health check and auth endpoints
 * 3. CSRF disabled for API usage (REST APIs typically use tokens instead)
 * 4. Stateless session management (for JWT-based auth later)
 * 
 * SECURITY NOTES:
 * - The /api/health endpoint is public for connectivity testing
 * - The /api/auth/** endpoints are public for login/registration
 * - All other endpoints are currently permitted for development
 * - Replace .permitAll() with proper role-based access later
 * 
 * TODO: When integrating full security:
 * - Enable JWT filter (JwtRequestFilter)
 * - Add role-based endpoint restrictions
 * - Configure proper authentication entry points
 * 
 * @author RentMate Team
 */
@Configuration
@EnableWebSecurity
public class TempSecurityConfig {

    /**
     * BCrypt password encoder for hashing passwords.
     * BCrypt automatically handles salt generation and is resistant
     * to rainbow table attacks.
     * 
     * Usage:
     *   String hashedPassword = passwordEncoder.encode("rawPassword");
     *   boolean matches = passwordEncoder.matches("rawPassword", hashedPassword);
     * 
     * @return BCryptPasswordEncoder instance
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Security filter chain configuration.
     * Defines which endpoints are public and which require authentication.
     * 
     * Current configuration (DEVELOPMENT):
     * - All endpoints are accessible
     * - CSRF is disabled for REST API compatibility
     * - Sessions are stateless (suitable for JWT)
     * 
     * @param http HttpSecurity builder
     * @return Configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF protection (REST APIs use token-based auth)
            .csrf(AbstractHttpConfigurer::disable)
            
            // Configure endpoint access rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - no authentication required
                .requestMatchers(
                    "/api/health/**",      // Health check endpoint
                    "/api/auth/**",        // Login, register, logout
                    "/api/mock/**",        // Mock data endpoints (DEV ONLY)
                    "/api/public/**"       // Any public resources
                ).permitAll()
                
                // TODO: Add role-based restrictions later:
                // .requestMatchers("/api/tenant/**").hasAuthority("TENANT")
                // .requestMatchers("/api/landlord/**").hasAuthority("LANDLORD")
                // .requestMatchers("/api/property-manager/**").hasAuthority("PROPERTY_MANAGER")
                
                // For development, allow all other requests
                // IMPORTANT: Change this to .authenticated() for production
                .anyRequest().permitAll()
            )
            
            // Use stateless session management (for JWT)
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );
        
        // TODO: Add JWT filter when implementing full authentication
        // .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }

    /**
     * Authentication manager bean.
     * Required for processing authentication requests.
     * 
     * @param config AuthenticationConfiguration
     * @return AuthenticationManager instance
     * @throws Exception if manager creation fails
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
