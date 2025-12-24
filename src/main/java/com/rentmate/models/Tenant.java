package com.rentmate.models;

import java.time.LocalDateTime;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Represents a tenant user - someone who rents properties.
// Extends the base User class and is stored in the same "users" table with user_type = "TENANT".
//
// Tenants can:
// - Search for available properties
// - Save favorite properties
// - Send messages to landlords
// - Submit maintenance requests
// - View their rental history and payments
//
// This is a simple subclass of User with no additional fields - all tenant-specific data
// like lease agreements and payments are in separate tables linked by the user_id.
@Entity
@DiscriminatorValue("TENANT")
@Getter
@Setter
@NoArgsConstructor
public class Tenant extends User {

    public Tenant(Long userId, String email, String passwordHash, String firstName, String lastName,
            String phoneNumber, String profileImageUrl, Boolean isActive,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        super(userId, email, passwordHash, firstName, lastName, phoneNumber, UserType.TENANT, profileImageUrl, isActive, createdAt, updatedAt);
    }
}
