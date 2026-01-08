package com.rentmate.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Admin user entity.
 * Admins have full system access and can manage all aspects of the platform.
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    /**
     * No-argument constructor required for JPA
     */
    public Admin() {
        super();
    }

    /**
     * Constructor for creating a new Admin
     */
    public Admin(String email, String passwordHash, String firstName, String lastName, String phoneNumber) {
        super();
        setEmail(email);
        setPasswordHash(passwordHash);
        setFirstName(firstName);
        setLastName(lastName);
        setPhoneNumber(phoneNumber);
        setUserType(UserType.ADMIN);
    }
}
