package com.rentmate.user.userdto;

import com.rentmate.user.User.UserType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponseDto {
    private Long userId;

    private String email;

    private String passwordHash;

    private String firstName;

    private String lastName;

    private String phoneNumber;

    private UserType userType;

    private String profileImageUrl;

}
