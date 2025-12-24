package com.rentmate.services.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.dto.user.UserMapper;
import com.rentmate.dto.user.UserProfileRequestDto;
import com.rentmate.dto.user.UserProfileResponseDto;
import com.rentmate.models.Landlord;
import com.rentmate.models.PropertyManager;
import com.rentmate.models.Tenant;
import com.rentmate.models.User;
import com.rentmate.repositories.UserRepository;
import com.rentmate.services.AuthService;
import com.rentmate.services.ImageService;
import com.rentmate.services.UserService;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserMapper mapper;
    @Autowired
    private AuthService authService;
    @Autowired
    private ImageService imageService;

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public Optional<User> findById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public UserProfileResponseDto getCurrentUserProfile() {
        return userToDto(authService.getAuthenticatedUser());
    }

    private UserProfileResponseDto userToDto(User user) {
        if (user instanceof Tenant tenant) {
            return mapper.tenantToUserProfileDto(tenant);
        } else if (user instanceof Landlord landlord) {
            return mapper.landlordToUserProfileDto(landlord);
        } else if (user instanceof PropertyManager propertyManager) {
            return mapper.propertyManagerToUserProfileDto(propertyManager);
        }
        return null;
    }

    @Override
    public UserProfileResponseDto updateCurrentUserProfileImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }
        User user = authService.getAuthenticatedUser();
        String imageUrl;
        try {
            imageUrl = imageService.saveImage(file);
            user.setProfileImageUrl(imageUrl);
            userRepository.save(user);
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage());
        }
        return userToDto(user);
    }

    @Override
    public UserProfileResponseDto updateCurrentUserProfile(UserProfileRequestDto request) {
        User user = authService.getAuthenticatedUser();
        try {
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());
            user.setPhoneNumber(request.getPhoneNumber());
        } catch (Exception e) {
            throw new RuntimeException("Failed to update profile " + e.getMessage());
        }
        return userToDto(userRepository.save(user));
    }

}
