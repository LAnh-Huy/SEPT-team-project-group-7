package com.rentmate.tenant;

import java.time.LocalDateTime;

import com.rentmate.user.User;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tenants")
@Getter
@Setter
public class Tenant extends User{

    public Tenant(String email, String passwordHash, String firstName, String lastName,
            String phoneNumber, UserType userType, String profileImageUrl, Boolean isActive,
            LocalDateTime createdAt, LocalDateTime updatedAt){
                super( email, passwordHash,firstName, lastName, email, phoneNumber, userType, profileImageUrl, createdAt, updatedAt);
            }

}
