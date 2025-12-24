package com.rentmate.models;

import java.time.LocalDateTime;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Represents a landlord user - someone who owns and rents out properties.
// Extends the base User class and is stored in the same "users" table with user_type = "LANDLORD".
//
// Landlords can:
// - Create and manage property listings
// - View applications and inquiries from tenants
// - Respond to maintenance requests
// - Track rent payments
// - Message with tenants
//
// Each property in the database has a landlordId that links back to the landlord who owns it.
@Entity
@DiscriminatorValue("LANDLORD")
@Getter
@Setter
@NoArgsConstructor
public class Landlord extends User {

    public Landlord(Long userId, String email, String passwordHash, String firstName, String lastName,
            String phoneNumber, String profileImageUrl, Boolean isActive,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        super(userId, email, passwordHash, firstName, lastName, phoneNumber, UserType.LANDLORD, profileImageUrl, isActive, createdAt, updatedAt);
    }
}
