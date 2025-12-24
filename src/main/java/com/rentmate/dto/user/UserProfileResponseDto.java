package com.rentmate.dto.user;

import com.rentmate.models.User.UserType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Data Transfer Object for returning user profile data to the frontend.
// This is what the API sends back when fetching user profile - it's the JSON format.
//
// How profiles are returned:
// 1. Frontend calls GET /api/users/profile
// 2. UserService gets the logged-in user from SecurityContext
// 3. UserMapper converts User entity to this DTO
// 4. Controller returns it as JSON
//
// Contains:
// - userId: unique identifier
// - email: login email
// - passwordHash: hashed password (WARNING: this should NOT be returned to frontend!)
// - firstName/lastName: user's name
// - phoneNumber: contact info
// - userType: TENANT, LANDLORD, or PROPERTY_MANAGER
// - profileImageUrl: path to profile picture
//
// Security issue: Including passwordHash in the response DTO is a security risk.
// Passwords (even hashed) should never be sent to the frontend. This field should
// be removed or excluded from JSON serialization.
//
// Different user types get the same DTO structure, but might have different
// data depending on their role:
// - Tenants: basic profile
// - Landlords: could include property count
// - PropertyManagers: could include managed property count
//
// Related files:
// - UserController.java (GET /api/users/profile endpoint)
// - UserMapper.java (converts entities to this DTO)
// - User.java (entity model)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponseDto {

    private Long userId;

    private String email;

    private String passwordHash; // WARNING: Security risk - should not be returned to frontend!

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private UserType userType;

    private String profileImageUrl;

}
