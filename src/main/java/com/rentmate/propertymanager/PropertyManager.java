package com.rentmate.propertymanager;

import java.time.LocalDateTime;

import com.rentmate.user.User;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "propertymanagers")
@Getter
@Setter
public class PropertyManager extends User {
    public PropertyManager(String email, String passwordHash, String firstName, String lastName,
            String phoneNumber, UserType userType, String profileImageUrl, Boolean isActive,
            LocalDateTime createdAt, LocalDateTime updatedAt){
                super( email, passwordHash,firstName, lastName, email, phoneNumber, userType, profileImageUrl, createdAt, updatedAt);
            }
}
