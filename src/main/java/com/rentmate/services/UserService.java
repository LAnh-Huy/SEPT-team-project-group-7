package com.rentmate.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.user.UserProfileRequestDto;
import com.rentmate.dto.user.UserProfileResponseDto;
import com.rentmate.models.User;

// Service interface for user management and profile operations.
// This handles operations that apply to all user types (Tenant, Landlord, PropertyManager).
//
// How user profiles work:
// 1. User logs in through AuthController
// 2. They navigate to their profile page
// 3. Frontend calls GET /api/users/profile to fetch their info (getCurrentUserProfile)
// 4. User edits name, phone, bio, etc.
// 5. Frontend calls PUT /api/users/profile with changes (updateCurrentUserProfile)
// 6. User uploads a profile picture via POST /api/users/profile/image (updateCurrentUserProfileImage)
//
// Available operations:
// - findByEmail: Look up a user by email (used during login)
// - findById: Get a user by their ID
// - save: Create or update a user in the database
// - getAllUsers: Get all users (admin view)
// - getCurrentUserProfile: Get the logged-in user's profile
// - updateCurrentUserProfileImage: Upload/change profile picture
// - updateCurrentUserProfile: Edit profile details (name, phone, bio)
//
// Profile data is returned as DTOs (Data Transfer Objects) which:
// - Hide sensitive data like password
// - Include computed fields like property count for landlords
// - Format data for frontend consumption
//
// Related files:
// - UserController.java (API endpoints)
// - UserServiceImpl.java (implementation)
// - User.java (entity model)
// - UserRepository.java (database queries)
@Service
public interface UserService {

    // Find a user by their email address (login)
    Optional<User> findByEmail(String email);

    // Find a user by their ID
    Optional<User> findById(Long userId);

    // Save or update a user
    User save(User user);

    // Get all users (admin only)
    List<User> getAllUsers();

    // Get the current logged-in user's profile
    UserProfileResponseDto getCurrentUserProfile();

    // Upload or update profile picture
    UserProfileResponseDto updateCurrentUserProfileImage(MultipartFile file);

    // Update profile information (name, phone, bio, etc.)
    UserProfileResponseDto updateCurrentUserProfile(UserProfileRequestDto request);
}
