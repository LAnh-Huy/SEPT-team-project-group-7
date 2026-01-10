package com.rentmate.controllers;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.user.UserProfileRequestDto;
import com.rentmate.dto.user.UserProfileResponseDto;
import com.rentmate.models.User;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.AuthService;
import com.rentmate.services.UserService;

@RestController
@RequestMapping(value = "/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService AuthService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // Admin: Get all users with simplified response
    @GetMapping("/admin/all")
    public ResponseEntity<List<Map<String, Object>>> getAllUsersForAdmin() {
        try {
            List<User> users = userService.getAllUsers();
            List<Map<String, Object>> userList = users.stream()
                    .map(user -> Map.<String, Object>of(
                    "id", user.getUserId(),
                    "email", user.getEmail(),
                    "firstName", user.getFirstName() != null ? user.getFirstName() : "",
                    "lastName", user.getLastName() != null ? user.getLastName() : "",
                    "role", user.getUserType().toString(),
                    "isActive", Boolean.TRUE.equals(user.getIsActive()),
                    "phoneNumber", user.getPhoneNumber() != null ? user.getPhoneNumber() : "",
                    "profileImageUrl", user.getProfileImageUrl() != null ? user.getProfileImageUrl() : ""
            ))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(userList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Admin: Get user by ID
    @GetMapping("/admin/{userId}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long userId) {
        try {
            Optional<User> userOpt = userService.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            User user = userOpt.get();
            Map<String, Object> userData = Map.of(
                    "id", user.getUserId(),
                    "email", user.getEmail(),
                    "firstName", user.getFirstName() != null ? user.getFirstName() : "",
                    "lastName", user.getLastName() != null ? user.getLastName() : "",
                    "role", user.getUserType().toString(),
                    "isActive", Boolean.TRUE.equals(user.getIsActive()),
                    "phoneNumber", user.getPhoneNumber() != null ? user.getPhoneNumber() : "",
                    "profileImageUrl", user.getProfileImageUrl() != null ? user.getProfileImageUrl() : ""
            );
            return ResponseEntity.ok(userData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Admin: Update user
    @PutMapping("/admin/{userId}")
    public ResponseEntity<Map<String, Object>> updateUser(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> updates) {
        try {
            Optional<User> userOpt = userService.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            User user = userOpt.get();

            if (updates.containsKey("firstName")) {
                user.setFirstName((String) updates.get("firstName"));
            }
            if (updates.containsKey("lastName")) {
                user.setLastName((String) updates.get("lastName"));
            }
            if (updates.containsKey("phoneNumber")) {
                user.setPhoneNumber((String) updates.get("phoneNumber"));
            }
            if (updates.containsKey("isActive")) {
                user.setIsActive((Boolean) updates.get("isActive"));
            }
            if (updates.containsKey("role")) {
                String roleStr = (String) updates.get("role");
                user.setUserType(User.UserType.valueOf(roleStr.toUpperCase()));
            }

            User savedUser = userService.save(user);
            Map<String, Object> userData = Map.of(
                    "id", savedUser.getUserId(),
                    "email", savedUser.getEmail(),
                    "firstName", savedUser.getFirstName() != null ? savedUser.getFirstName() : "",
                    "lastName", savedUser.getLastName() != null ? savedUser.getLastName() : "",
                    "role", savedUser.getUserType().toString(),
                    "isActive", Boolean.TRUE.equals(savedUser.getIsActive()),
                    "phoneNumber", savedUser.getPhoneNumber() != null ? savedUser.getPhoneNumber() : "",
                    "profileImageUrl", savedUser.getProfileImageUrl() != null ? savedUser.getProfileImageUrl() : ""
            );
            return ResponseEntity.ok(userData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Admin: Delete (deactivate) user
    @DeleteMapping("/admin/{userId}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long userId) {
        try {
            Optional<User> userOpt = userService.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            User user = userOpt.get();
            user.setIsActive(false);
            userService.save(user);
            return ResponseEntity.ok(Map.of("message", "User deactivated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get all active property managers (for assignment dropdown).
     * Used by landlords when assigning maintenance requests.
     */
    @GetMapping("/property-managers")
    public ResponseEntity<List<Map<String, Object>>> getPropertyManagers() {
        try {
            // Use direct repository query to get only property managers
            List<User> propertyManagerUsers = userRepository.findByUserType(User.UserType.PROPERTY_MANAGER);
            List<Map<String, Object>> propertyManagers = propertyManagerUsers.stream()
                    .filter(user -> Boolean.TRUE.equals(user.getIsActive()))
                    .map(user -> {
                        String firstName = user.getFirstName() != null ? user.getFirstName().trim() : "";
                        String lastName = user.getLastName() != null ? user.getLastName().trim() : "";
                        String fullName = (firstName + " " + lastName).trim();
                        
                        java.util.Map<String, Object> result = new java.util.HashMap<>();
                        result.put("id", user.getUserId());
                        result.put("email", user.getEmail() != null ? user.getEmail() : "");
                        result.put("firstName", firstName);
                        result.put("lastName", lastName);
                        result.put("fullName", fullName);
                        return result;
                    })
                    .collect(Collectors.toList());
            return ResponseEntity.ok(propertyManagers);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(List.of(Map.of("error", e.getMessage() != null ? e.getMessage() : "Unknown error")));
        }
    }

    /**
     * Get all active users (for tenant assignment dropdown).
     * Used by landlords when assigning tenants to properties.
     * Returns all users so landlord can assign any user as a tenant.
     */
    @GetMapping("/tenants")
    public ResponseEntity<List<Map<String, Object>>> getTenants() {
        try {
            List<User> allUsers = userRepository.findAll();
            List<Map<String, Object>> tenants = allUsers.stream()
                    .filter(user -> Boolean.TRUE.equals(user.getIsActive()))
                    .map(user -> {
                        String firstName = user.getFirstName() != null ? user.getFirstName().trim() : "";
                        String lastName = user.getLastName() != null ? user.getLastName().trim() : "";
                        String fullName = (firstName + " " + lastName).trim();
                        
                        java.util.Map<String, Object> result = new java.util.HashMap<>();
                        result.put("id", user.getUserId());
                        result.put("email", user.getEmail() != null ? user.getEmail() : "");
                        result.put("firstName", firstName);
                        result.put("lastName", lastName);
                        result.put("fullName", fullName);
                        return result;
                    })
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tenants);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(List.of(Map.of("error", e.getMessage() != null ? e.getMessage() : "Unknown error")));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> getCurrentUserProfile() {
        try {
            UserProfileResponseDto profileResponseDto = userService.getCurrentUserProfile();
            return ResponseEntity.ok(profileResponseDto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> updateCurrentUserProfile(
            @RequestBody UserProfileRequestDto request) {

        try {
            UserProfileResponseDto profile = userService.updateCurrentUserProfile(request);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("profile/upload-image")
    public ResponseEntity<UserProfileResponseDto> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(userService.updateCurrentUserProfileImage(file));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

}
