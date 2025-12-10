package com.rentmate.user;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.services.CrudServiceInterface;
import com.rentmate.user.userdto.UserProfileRequestDto;
import com.rentmate.user.userdto.UserProfileResponseDto;

@Service
public interface UserService{

    //UserProfileResponseDto updateCurrentUserProfile(UserProfileRequestDto request);

    Optional<User> findByEmail(String email);

    Optional<User> findById(Long userId);

    User save(User user);

    List<User> getAllUsers();

    UserProfileResponseDto getCurrentUserProfile();
}
