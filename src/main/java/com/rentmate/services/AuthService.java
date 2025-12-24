package com.rentmate.services;

import org.springframework.stereotype.Service;

import com.rentmate.models.User;

// Service interface for authentication operations.
// This provides methods to get the currently logged-in user from Spring Security's authentication context.
//
// How it works:
// 1. User logs in through AuthController (POST /api/auth/login)
// 2. Spring Security stores their authentication in SecurityContextHolder
// 3. During API requests, controllers call getAuthenticatedUser() to see who's logged in
// 4. This returns the User object (Tenant, Landlord, or PropertyManager)
//
// This is used throughout the app when:
// - Checking if a user owns a property before allowing edits
// - Getting the current user's dashboard data
// - Sending messages (to know who the sender is)
// - Creating maintenance requests (to know which tenant submitted it)
//
// The implementation is in AuthServiceImpl which extracts the user from SecurityContextHolder.
//
// Related files:
// - AuthServiceImpl.java (implementation)
// - SecurityConfig.java (authentication setup)
// - JwtRequestFilter.java (authenticates each request)
@Service
public interface AuthService {

    // Get the currently logged-in user from Spring Security's authentication context
    User getAuthenticatedUser();
}
