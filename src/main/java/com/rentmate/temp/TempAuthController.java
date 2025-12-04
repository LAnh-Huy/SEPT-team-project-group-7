package com.rentmate.temp;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.landlord.Landlord;
import com.rentmate.propertymanager.PropertyManager;
import com.rentmate.tenant.Tenant;
import com.rentmate.user.User;
import com.rentmate.user.User.UserType;
import com.rentmate.user.UserRepository;

/**
 * =============================================================================
 * AUTHENTICATION CONTROLLER - RECEIVES REQUESTS FROM FRONTEND
 * =============================================================================
 * 
 * This controller handles authentication requests from the React frontend.
 * It is the BACKEND endpoint that the frontend's api.ts calls.
 * 
 * ┌────────────────────────────────────────────────────────────────────────┐
 * │                      LOGIN FLOW DIAGRAM                                │
 * ├────────────────────────────────────────────────────────────────────────┤
 * │                                                                        │
 * │   FRONTEND                    BACKEND                     DATABASE     │
 * │   ─────────                   ───────                     ────────     │
 * │                                                                        │
 * │   LoginPage.tsx              TempAuthController           MySQL        │
 * │       │                           │                         │          │
 * │       │  1. User clicks           │                         │          │
 * │       │     "Sign In"             │                         │          │
 * │       ▼                           │                         │          │
 * │   api.auth.login()                │                         │          │
 * │       │                           │                         │          │
 * │       │  2. POST /api/auth/login  │                         │          │
 * │       │     {email, password}     │                         │          │
 * │       └───────────────────────────►                         │          │
 * │                                   │                         │          │
 * │                             3. login() method               │          │
 * │                                   │                         │          │
 * │                                   │  4. SELECT * FROM users │          │
 * │                                   │     WHERE email = ?     │          │
 * │                                   └─────────────────────────►          │
 * │                                   ◄─────────────────────────┘          │
 * │                                   │  5. User data returned  │          │
 * │                             6. Verify password              │          │
 * │                             7. Build response               │          │
 * │       ◄───────────────────────────┘                         │          │
 * │       │  8. {success: true, user: {...}}                    │          │
 * │       ▼                                                     │          │
 * │   Show Dashboard                                            │          │
 * │                                                                        │
 * └────────────────────────────────────────────────────────────────────────┘
 * 
 * ENDPOINTS:
 * - POST /api/auth/login    - Called by: api.auth.login() in api.ts
 * - POST /api/auth/register - Called by: api.auth.register() in api.ts
 * 
 * RELATED FILES:
 * - Frontend API client: client/src/lib/api.ts
 * - Frontend Login UI: client/src/components/LoginPage.tsx
 * - Database Repository: com/rentmate/user/UserRepository.java
 * - User Entity: com/rentmate/user/User.java
 * - CORS Config: TempCorsConfig.java (allows frontend requests)
 * 
 * @author RentMate Team
 */
@RestController
@RequestMapping("/api/auth")
public class TempAuthController {

    // UserRepository connects to MySQL database to query users table
    // See: src/main/java/com/rentmate/user/UserRepository.java
    @Autowired
    private UserRepository userRepository;

    // BCrypt encoder for secure password hashing
    // Defined in: TempSecurityConfig.java
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * Login endpoint - authenticates a user and returns their profile.
     * 
     * Request Body:
     * {
     *   "email": "user@example.com",
     *   "password": "password123",
     *   "role": "TENANT" (optional, for frontend compatibility)
     * }
     * 
     * Success Response (200):
     * {
     *   "success": true,
     *   "user": {
     *     "id": 1,
     *     "email": "user@example.com",
     *     "name": "John Doe",
     *     "role": "tenant"
     *   }
     * }
     * 
     * Error Response (401):
     * {
     *   "success": false,
     *   "message": "Invalid email or password"
     * }
     * 
     * @param request Login credentials
     * @return User data on success, error message on failure
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> response = new HashMap<>();

        // Find user by email
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            // User not found
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        User user = userOptional.get();

        // Verify password using BCrypt
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            // Wrong password
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Authentication successful - build response
        response.put("success", true);
        response.put("user", buildUserResponse(user));
        
        // TODO: Add JWT token generation here for production
        // String token = jwtUtils.generateToken(user.getEmail());
        // response.put("token", token);

        return ResponseEntity.ok(response);
    }

    /**
     * Register endpoint - creates a new user account.
     * 
     * Request Body:
     * {
     *   "email": "newuser@example.com",
     *   "password": "password123",
     *   "firstName": "John",
     *   "lastName": "Doe",
     *   "phoneNumber": "123-456-7890",
     *   "role": "TENANT"
     * }
     * 
     * Success Response (201):
     * {
     *   "success": true,
     *   "message": "User registered successfully",
     *   "user": { ... }
     * }
     * 
     * Error Response (400):
     * {
     *   "success": false,
     *   "message": "Email already exists"
     * }
     * 
     * @param request Registration data
     * @return Created user data on success, error on failure
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            response.put("success", false);
            response.put("message", "Email already exists");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Convert string role to UserType enum
        UserType userType;
        try {
            userType = convertRole(request.getRole());
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", "Invalid role. Use: TENANT, LANDLORD, or PROPERTY_MANAGER");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Create the appropriate user subclass based on role
        // This is required because we use SINGLE_TABLE inheritance with discriminator values
        User newUser;
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        
        switch (userType) {
            case TENANT:
                newUser = new Tenant(
                    null,                          // userId (auto-generated)
                    request.getEmail(),            // email
                    hashedPassword,                // passwordHash
                    request.getFirstName(),        // firstName
                    request.getLastName(),         // lastName
                    request.getPhoneNumber(),      // phoneNumber
                    null,                          // profileImageUrl
                    true,                          // isActive
                    null,                          // createdAt (auto-set)
                    null                           // updatedAt (auto-set)
                );
                break;
            case LANDLORD:
                newUser = new Landlord(
                    null,                          // userId (auto-generated)
                    request.getEmail(),            // email
                    hashedPassword,                // passwordHash
                    request.getFirstName(),        // firstName
                    request.getLastName(),         // lastName
                    request.getPhoneNumber(),      // phoneNumber
                    null,                          // profileImageUrl
                    true,                          // isActive
                    null,                          // createdAt (auto-set)
                    null                           // updatedAt (auto-set)
                );
                break;
            case PROPERTY_MANAGER:
                newUser = new PropertyManager(
                    null,                          // userId (auto-generated)
                    request.getEmail(),            // email
                    hashedPassword,                // passwordHash
                    request.getFirstName(),        // firstName
                    request.getLastName(),         // lastName
                    request.getPhoneNumber(),      // phoneNumber
                    null,                          // profileImageUrl
                    true,                          // isActive
                    null,                          // createdAt (auto-set)
                    null                           // updatedAt (auto-set)
                );
                break;
            default:
                response.put("success", false);
                response.put("message", "Invalid role. Use: TENANT, LANDLORD, or PROPERTY_MANAGER");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Save to database
        User savedUser = userRepository.save(newUser);

        // Build success response
        response.put("success", true);
        response.put("message", "User registered successfully");
        response.put("user", buildUserResponse(savedUser));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Converts frontend role string to backend UserType enum.
     * Handles various formats for flexibility.
     * 
     * @param role Role string from frontend
     * @return UserType enum value
     * @throws IllegalArgumentException if role is invalid
     */
    private UserType convertRole(String role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        
        // Normalize the role string
        String normalizedRole = role.toUpperCase()
                                   .replace("-", "_")
                                   .replace(" ", "_");
        
        // Handle frontend role names
        switch (normalizedRole) {
            case "TENANT":
                return UserType.TENANT;
            case "LANDLORD":
                return UserType.LANDLORD;
            case "PROPERTY_MANAGER":
            case "PROPERTYMANAGER":
            case "PROPERTY-MANAGER":
                return UserType.PROPERTY_MANAGER;
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    /**
     * Builds a frontend-compatible user response object.
     * 
     * @param user User entity from database
     * @return Map with user data for frontend
     */
    private Map<String, Object> buildUserResponse(User user) {
        Map<String, Object> userResponse = new HashMap<>();
        
        userResponse.put("id", user.getUserId().toString());
        userResponse.put("email", user.getEmail());
        userResponse.put("name", user.getFirstName() + " " + user.getLastName());
        userResponse.put("firstName", user.getFirstName());
        userResponse.put("lastName", user.getLastName());
        
        // Convert backend role to frontend format
        // Backend: TENANT, LANDLORD, PROPERTY_MANAGER
        // Frontend: tenant, landlord, property-manager
        String frontendRole = user.getUserType().name()
                                  .toLowerCase()
                                  .replace("_", "-");
        userResponse.put("role", frontendRole);
        
        return userResponse;
    }

    // =========================================================================
    // REQUEST DTOs (Data Transfer Objects)
    // =========================================================================

    /**
     * Login request structure.
     */
    public static class LoginRequest {
        private String email;
        private String password;
        private String role; // Optional, for frontend compatibility

        // Getters and Setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }

    /**
     * Registration request structure.
     */
    public static class RegisterRequest {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String role;

        // Getters and Setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}
