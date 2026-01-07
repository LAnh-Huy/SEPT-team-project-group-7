package com.rentmate.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rentmate.models.User;

// Database access layer for User entities.
// This is the main repository for all user types (Tenant, Landlord, PropertyManager).
//
// How user queries work:
// - All user types are stored in the same "users" table
// - The user_type column determines if it's a TENANT, LANDLORD, or PROPERTY_MANAGER
// - When you query for a Tenant, Spring automatically filters for user_type='TENANT'
//
// Available queries:
// - findByEmail: Used during login to look up users by their email address
// - existsByEmail: Used during registration to check if an email is already taken
// - findByUserType: Used to get all users of a specific type (e.g., all property managers)
//
// These support:
// - Login process (AuthController checks email/password)
// - Registration validation (prevent duplicate emails)
// - Password reset functionality (find user by email)
// - Property manager assignment (list available managers)
//
// The User class is the base class that Tenant, Landlord, and PropertyManager all extend,
// so querying through UserRepository gives you access to all users regardless of type.
//
// Related files:
// - AuthController.java (login/registration)
// - UserDetailsServiceImpl.java (Spring Security authentication)
// - User.java (base entity model)
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find a user by their email address (used for login)
    Optional<User> findByEmail(String email);

    // Check if an email is already registered (used during signup)
    boolean existsByEmail(String email);

    // Find all users of a specific type (used for listing property managers)
    List<User> findByUserType(User.UserType userType);

}
