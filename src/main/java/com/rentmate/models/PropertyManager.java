package com.rentmate.models;

import java.time.LocalDateTime;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Represents a property manager user - someone who manages multiple properties professionally.
// Extends the base User class and is stored in the same "users" table with user_type = "PROPERTY_MANAGER".
//
// Property managers have elevated permissions compared to landlords:
// - Can view and edit properties across multiple owners
// - Manage tenants and maintenance for properties they oversee
// - Generate reports and analytics
// - Handle multiple properties on behalf of landlords who hire them
//
// This is common in real estate where landlords hire professionals to handle day-to-day management.
@Entity
@DiscriminatorValue("PROPERTY_MANAGER")
@Getter
@Setter
@NoArgsConstructor
public class PropertyManager extends User {

    public PropertyManager(Long userId, String email, String passwordHash, String firstName, String lastName,
            String phoneNumber, String profileImageUrl, Boolean isActive,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        super(userId, email, passwordHash, firstName, lastName, phoneNumber, UserType.PROPERTY_MANAGER, profileImageUrl, isActive, createdAt, updatedAt);
    }
}
