package com.rentmate.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.rentmate.models.User;
import com.rentmate.repositories.UserRepository;

// This service loads user information from the database during authentication.
// Spring Security needs this to verify login credentials and load user details.
//
// How it fits in the authentication flow:
// 1. User submits login form with email and password
// 2. AuthController receives the request
// 3. Spring Security's AuthenticationManager needs to verify the credentials
// 4. It calls this service's loadUserByUsername() method with the email
// 5. We query the database to find the user by email
// 6. If found, return the User object (which includes password hash and roles)
// 7. Spring Security compares the password hash with what the user entered
// 8. If they match, authentication succeeds and JWT token is created
//
// This service is used by:
// - Spring Security's authentication process during login
// - JwtRequestFilter (to load full user details when validating tokens)
// - AuthController (indirectly through AuthenticationManager)
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    // Repository to access user data from the database
    @Autowired
    private UserRepository userRepository;

    // Loads a user from the database by their email address.
    // Note: The method is called "loadUserByUsername" because that's what Spring Security expects,
    // but in our app, we use email as the username.
    // This is called every time someone tries to log in.
    @Override
    public User loadUserByUsername(String email) throws UsernameNotFoundException {

        final String errorMessage = "User not found with email";

        // Try to find the user in database by email
        // If not found, throw an exception which will result in login failure
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(errorMessage));
    }
}
