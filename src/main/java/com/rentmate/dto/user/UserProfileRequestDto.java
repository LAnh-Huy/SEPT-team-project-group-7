package com.rentmate.dto.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Data Transfer Object for updating user profile information.
// This is the JSON format the frontend sends when users edit their profile.
//
// How profile updates work:
// 1. User clicks "Edit Profile" in the frontend
// 2. Current profile loads from GET /api/users/profile
// 3. User modifies their name, phone, email, etc.
// 4. Frontend sends PUT /api/users/profile with this JSON structure
// 5. Backend receives it as UserProfileRequestDto
// 6. UserService validates and updates the User entity
// 7. Updated profile is returned as UserProfileResponseDto
//
// Fields that can be updated:
// - email: user's email address (must be unique)
// - passwordHash: for password changes (should be hashed on frontend)
// - firstName/lastName: user's name
// - phoneNumber: contact number
// - profileImageUrl: path to uploaded profile picture
//
// Note: passwordHash should NOT be sent as plain text - it should be hashed
// on the client side or the field name is misleading. Typically password changes
// would be a separate API endpoint.
//
// Related files:
// - UserController.java (PUT /api/users/profile endpoint)
// - UserService.java (processes the update)
// - UserProfileResponseDto.java (returned after update)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileRequestDto {

    private String email;

    private String passwordHash;

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private String profileImageUrl;
}
