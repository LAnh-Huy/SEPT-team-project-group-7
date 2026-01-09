package com.rentmate.controllers;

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

import com.rentmate.models.Admin;
import com.rentmate.models.Landlord;
import com.rentmate.models.PropertyManager;
import com.rentmate.models.Tenant;
import com.rentmate.models.User;
import com.rentmate.models.User.UserType;
import com.rentmate.repositories.UserRepository;

// This controller handles user authentication - logging in and signing up.
// It's the entry point for users to access the system.
//
// How authentication flows through the app:
// 1. User fills out login/signup form on the frontend (LoginPage.tsx or SignupPage.tsx)
// 2. Frontend calls api.auth.login() or api.auth.register() (in api/auth/authApi.ts)
// 3. Request arrives here at one of the endpoints below
// 4. For login: we check if the email exists and if the password matches (using BCrypt)
// 5. For register: we check if email is available, hash the password, and create new user
// 6. If successful, we return user data to the frontend
// 7. Frontend stores the user info and redirects to their dashboard (Tenant/Landlord/PropertyManager)
//
// The app has three types of users:
// - Tenants: search for properties and manage their rentals
// - Landlords: create and manage property listings
// - Property Managers: oversee multiple properties for landlords
//
// This controller works with:
// - UserRepository.java (queries the database)
// - BCryptPasswordEncoder (SecurityConfig.java - encrypts passwords)
// - User.java, Tenant.java, Landlord.java, PropertyManager.java (user models)
// - Frontend auth API (client/src/api/auth/authApi.ts)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Repository to access user data from the database
    @Autowired
    private UserRepository userRepository;

    // Password encryptor - makes sure we never store plain text passwords
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // Handles user login requests.
    // The frontend sends email and password, we verify them and return user info if valid.
    // Returns 200 OK with user data if login succeeds, 401 Unauthorized if credentials are wrong.
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> response = new HashMap<>();

        // Step 1: Try to find a user with this email in the database
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());

        if (userOptional.isEmpty()) {
            // No user found with that email
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        User user = userOptional.get();

        // Step 2: Check if the user account is active
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            // User account has been deactivated by admin
            response.put("success", false);
            response.put("message", "Your account has been deactivated. Please contact support.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Step 3: Check if the password they entered matches the hashed password in database
        // BCrypt compares the plain text password with the stored hash
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            // Password doesn't match
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Step 4: Credentials are valid! Prepare the success response
        response.put("success", true);
        response.put("user", buildUserResponse(user));

        // Future: Add JWT token generation here for session management
        // String token = jwtUtils.generateToken(user.getEmail());
        // response.put("token", token);
        return ResponseEntity.ok(response);
    }

    // Handles new user registration.
    // Creates a new user account after validating the email isn't already taken.
    // Returns 201 Created with user data if successful, 400 Bad Request if email exists or invalid role.
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();

        // Step 1: Check if someone already has this email
        if (userRepository.existsByEmail(request.getEmail())) {
            response.put("success", false);
            response.put("message", "Email already exists");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Step 2: Convert the role string from frontend to our UserType enum
        UserType userType;
        try {
            userType = convertRole(request.getRole());
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", "Invalid role. Use: TENANT, LANDLORD, or PROPERTY_MANAGER");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Step 3: Create the correct type of user object based on their role
        // We use different classes (Tenant, Landlord, PropertyManager) because each has different capabilities
        // The password is hashed with BCrypt before storing - we never store plain text passwords
        User newUser;
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        switch (userType) {
            case TENANT:
                // Create a tenant user who can browse and rent properties
                newUser = new Tenant(
                        null, // userId - database will auto-generate this
                        request.getEmail(), // email address
                        hashedPassword, // encrypted password
                        request.getFirstName(),
                        request.getLastName(),
                        request.getPhoneNumber(),
                        null, // profileImageUrl - can be added later
                        true, // isActive - new users start active
                        null, // createdAt - database sets this automatically
                        null // updatedAt - database sets this automatically
                );
                break;
            case LANDLORD:
                // Create a landlord user who can list and manage properties
                newUser = new Landlord(
                        null,
                        request.getEmail(),
                        hashedPassword,
                        request.getFirstName(),
                        request.getLastName(),
                        request.getPhoneNumber(),
                        null,
                        true,
                        null,
                        null
                );
                break;
            case PROPERTY_MANAGER:
                // Create a property manager who can oversee multiple properties
                newUser = new PropertyManager(
                        null,
                        request.getEmail(),
                        hashedPassword,
                        request.getFirstName(),
                        request.getLastName(),
                        request.getPhoneNumber(),
                        null,
                        true,
                        null,
                        null
                );
                break;
            case ADMIN:
                // Create an admin user who has full system access
                newUser = new Admin(
                        request.getEmail(),
                        hashedPassword,
                        request.getFirstName(),
                        request.getLastName(),
                        request.getPhoneNumber()
                );
                break;
            default:
                response.put("success", false);
                response.put("message", "Invalid role. Use: TENANT, LANDLORD, PROPERTY_MANAGER, or ADMIN");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Step 4: Save the new user to the database
        User savedUser = userRepository.save(newUser);

        // Step 5: Send back confirmation with the user's info
        response.put("success", true);
        response.put("message", "User registered successfully");
        response.put("user", buildUserResponse(savedUser));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Converts role strings from the frontend into our UserType enum.
    // Handles different formats like "tenant", "TENANT", "property-manager", etc.
    private UserType convertRole(String role) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        // Clean up the role string - convert to uppercase and replace dashes/spaces with underscores
        String normalizedRole = role.toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");

        // Match it to one of our user types
        switch (normalizedRole) {
            case "TENANT":
                return UserType.TENANT;
            case "LANDLORD":
                return UserType.LANDLORD;
            case "PROPERTY_MANAGER":
            case "PROPERTYMANAGER":
            case "PROPERTY-MANAGER":
                return UserType.PROPERTY_MANAGER;
            case "ADMIN":
                return UserType.ADMIN;
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    // Converts a User database object into a simplified JSON response for the frontend.
    // The frontend needs specific fields in a specific format.
    private Map<String, Object> buildUserResponse(User user) {
        Map<String, Object> userResponse = new HashMap<>();

        userResponse.put("id", user.getUserId().toString());
        userResponse.put("email", user.getEmail());
        userResponse.put("name", user.getFirstName() + " " + user.getLastName());
        userResponse.put("firstName", user.getFirstName());
        userResponse.put("lastName", user.getLastName());

        // Convert role format from backend to frontend style
        // Backend stores: TENANT, LANDLORD, PROPERTY_MANAGER
        // Frontend expects: tenant, landlord, property-manager
        String frontendRole = user.getUserType().name()
                .toLowerCase()
                .replace("_", "-");
        userResponse.put("role", frontendRole);

        return userResponse;
    }

    // Data structure for login requests from the frontend
    public static class LoginRequest {

        private String email;
        private String password;
        private String role;  // Optional field for compatibility

        // Getters and setters - Spring uses these to parse JSON from frontend
        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }

    // Data structure for registration requests from the frontend
    public static class RegisterRequest {

        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String role;

        // Getters and setters - Spring uses these to automatically convert JSON to Java objects
        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public void setPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }
}
