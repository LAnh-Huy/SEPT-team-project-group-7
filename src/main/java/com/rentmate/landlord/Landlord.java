package com.rentmate.landlord;

import com.rentmate.user.User;
import com.rentmate.user.UserRole;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "landlords")
@Getter
@Setter
@NoArgsConstructor
public class Landlord extends User {
    public Landlord(String username,
            String email, String password,
            UserRole role){
                super(username,email,password,role);
            }
}
