package com.rentmate.propertymanager;

import java.time.LocalDateTime;

import com.rentmate.user.User;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * =============================================================================
 * PROPERTY MANAGER ENTITY - Professional property management
 * =============================================================================
 * 
 * INHERITANCE: Extends User with discriminator value "PROPERTY_MANAGER"
 * No separate table - stored in 'users' table with user_type = 'PROPERTY_MANAGER'
 * 
 * =============================================================================
 */
@Entity
@DiscriminatorValue("PROPERTY_MANAGER")
@Getter
@Setter
@NoArgsConstructor
public class PropertyManager extends User {
    
    public PropertyManager(String email, String passwordHash, String firstName, String lastName,
            String phoneNumber, UserType userType, String profileImageUrl, Boolean isActive,
            LocalDateTime createdAt, LocalDateTime updatedAt){
        super(email, passwordHash, firstName, lastName, email, phoneNumber, userType, profileImageUrl, createdAt, updatedAt);
    }
}
