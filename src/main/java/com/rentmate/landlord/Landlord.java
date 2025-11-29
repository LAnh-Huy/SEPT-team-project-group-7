package com.rentmate.landlord;

import java.time.LocalDateTime;

import com.rentmate.user.User;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * =============================================================================
 * LANDLORD ENTITY - Property owner/manager
 * =============================================================================
 * 
 * INHERITANCE: Extends User with discriminator value "LANDLORD"
 * No separate table - stored in 'users' table with user_type = 'LANDLORD'
 * 
 * =============================================================================
 */
@Entity
@DiscriminatorValue("LANDLORD")
@Getter
@Setter
@NoArgsConstructor
public class Landlord extends User {
    
    public Landlord(Long userId, String email, String passwordHash, String firstName, String lastName,
            String phoneNumber, String profileImageUrl, Boolean isActive,
            LocalDateTime createdAt, LocalDateTime updatedAt){
        super(userId, email, passwordHash, firstName, lastName, phoneNumber, UserType.LANDLORD, profileImageUrl, isActive, createdAt, updatedAt);
    }
}
