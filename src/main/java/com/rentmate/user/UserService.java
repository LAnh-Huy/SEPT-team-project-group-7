package com.rentmate.user;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.user.userdto.UserProfileRequestDto;
import com.rentmate.user.userdto.UserProfileResponseDto;

@Service
public interface UserService{

    Optional<User> findByEmail(String email);

    Optional<User> findById(Long userId);

    User save(User user);

    List<User> getAllUsers();

    UserProfileResponseDto getCurrentUserProfile();

    UserProfileResponseDto updateCurrentUserProfileImage(MultipartFile file);

    UserProfileResponseDto updateCurrentUserProfile(UserProfileRequestDto request);
}
