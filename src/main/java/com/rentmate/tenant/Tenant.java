package com.rentmate.tenant;

import java.time.LocalDateTime;

import com.rentmate.user.User;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * =============================================================================
 * TENANT ENTITY - Rental property occupant
 * =============================================================================
 * 
 * INHERITANCE: Extends User with discriminator value "TENANT"
 * No separate table - stored in 'users' table with user_type = 'TENANT'
 * 
 * =============================================================================
 */
@Entity
@DiscriminatorValue("TENANT")
@Getter
@Setter
@NoArgsConstructor
public class Tenant extends User {

    public Tenant(Long userId, String email, String passwordHash, String firstName, String lastName,
            String phoneNumber, String profileImageUrl, Boolean isActive,
            LocalDateTime createdAt, LocalDateTime updatedAt){
        super(userId, email, passwordHash, firstName, lastName, phoneNumber, UserType.TENANT, profileImageUrl, isActive, createdAt, updatedAt);
    }
}
