package com.rentmate.user.userdto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileRequestDto {

    private String email;

    private String passwordHash;

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private String profileImageUrl;
}
