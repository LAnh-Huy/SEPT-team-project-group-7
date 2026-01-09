package com.rentmate.config;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import com.rentmate.models.User;

import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// This is the security guard of our application.
// Every time someone makes a request to our backend, this filter checks if they have a valid JWT token.
// Think of it like a bouncer checking IDs before letting people into a club.
//
// How the authentication flow works:
// 1. User logs in through AuthController and receives a JWT token stored in a cookie
// 2. For every subsequent request, this filter automatically runs first
// 3. It looks for the JWT cookie in the request
// 4. It validates the token to make sure it's legitimate and not expired
// 5. If valid, it tells Spring Security "this user is authenticated" 
// 6. The request continues to the actual controller (like PropertyController or TenantController)
// 7. If invalid or missing, it sends back a 401 Unauthorized error
//
// Note: Some endpoints like /auth/login don't need this check (you can't be logged in to log in!)
// Those are listed in excludedEndpoints below.
//
// This filter works with:
// - JwtUtils.java (creates and validates tokens)
// - SecurityConfig.java (registers this filter in the security chain)
// - AuthController.java (creates JWT tokens when users log in)
// - UserDetailsServiceImpl.java (loads user info from database)
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    // Helper to match URL patterns (like checking if "/auth/login" matches "/auth/**")
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    // List of endpoints that don't need authentication.
    // These are public endpoints anyone can access without logging in.
    private final List<String> excludedEndpoints = Arrays.asList(
            "/api/auth/**", // All authentication endpoints (login, register, logout)
            "/api/health/**", // Health check endpoints
            "/api/mock/**", // Mock data endpoints for testing
            "/api/public/**", // Any other public resources
            "/api/messages/**", // Message endpoints (temporarily public for development)
            "/api/properties/**", // Property endpoints (temporarily public for development)
            "/api/users/**", // User endpoints (temporarily public for development)
            "/api/tenants/**", // Tenant endpoints (temporarily public for development)
            "/api/landlords/**", // Landlord endpoints (temporarily public for development)
            "/user/**", // User controller endpoints (profile, property-managers)
            "/img/**", // Static property images
            "/uploads/**", // Uploaded files (payments, messages, etc.)
            "/docs/**", // Documents
            "/api/**" // ALL endpoints public during development
    );

    // Utility class that handles all JWT token operations (create, validate, extract data)
    @Autowired
    private JwtUtils jwtUtils;

    // Service that loads user information from the database
    @Autowired
    private UserDetailsService userDetailsService;

    // Name of the cookie that stores the JWT token (defined in application.properties)
    @Value("${jwt.cookie-name}")
    private String cookieName;

    // This method runs for every single request to our API (except the excluded endpoints).
    // It's our main security checkpoint.
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        try {
            String email, jwt;

            // Step 1: Look for the JWT token in the cookies
            Cookie cookie = WebUtils.getCookie(request, cookieName);

            if (cookie != null) {
                // Found the token cookie, extract its value
                jwt = cookie.getValue();
            } else {
                // No token found - user isn't logged in
                throw new BadCredentialsException("Expired or missing JWT");
            }

            // Step 2: Extract the user's email from the token
            email = jwtUtils.getEmail(jwt);

            // Step 3: If we got an email and no one is authenticated yet in this request
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Load the full user details from database using their email
                User userDetails = (User) userDetailsService.loadUserByUsername(email);

                // Step 4a: Check if the user account is still active
                if (!Boolean.TRUE.equals(userDetails.getIsActive())) {
                    // User has been deactivated by admin - clear cookie and reject
                    Cookie clearCookie = new Cookie(cookieName, null);
                    clearCookie.setPath("/");
                    clearCookie.setHttpOnly(true);
                    clearCookie.setMaxAge(0); // Delete the cookie
                    response.addCookie(clearCookie);
                    throw new BadCredentialsException("Your account has been deactivated");
                }

                // Step 4b: Verify the token is still valid (not expired, not tampered with)
                if (jwtUtils.isTokenValid(jwt, userDetails.getUsername())) {
                    // Token is good! Create an authentication object for Spring Security
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    // Tell Spring Security this user is authenticated for this request
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    // Token exists but it's not valid (expired or modified)
                    throw new BadCredentialsException("Invalid JWT");
                }
            }

            // Step 5: Everything checked out, let the request continue to the controller
            filterChain.doFilter(request, response);

        } catch (BadCredentialsException | UsernameNotFoundException | SignatureException e) {
            // Authentication failed - send back 401 Unauthorized with JSON response
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            // Something unexpected went wrong - send back 500 Internal Server Error with JSON response
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"Error processing the JWT: " + e.getMessage() + "\"}");
        }
    }

    // Determines if this filter should skip checking certain endpoints.
    // Returns true if the request is going to a public endpoint (like /auth/login).
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        final String uri = request.getRequestURI();
        // Check if the request URL matches any of our excluded endpoints
        return excludedEndpoints.stream().anyMatch(p -> antPathMatcher.match(p, uri));
    }
}
