package com.rentmate.user;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rentmate.auth.AuthService;
import com.rentmate.landlord.Landlord;
import com.rentmate.propertymanager.PropertyManager;
import com.rentmate.tenant.Tenant;
import com.rentmate.user.userdto.UserProfileRequestDto;
import com.rentmate.user.userdto.UserProfileResponseDto;

@Service
public class UserServiceImpl implements UserService{

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserMapper mapper;
    @Autowired
    private AuthService authService;

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User save(User user){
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
   
    private UserProfileResponseDto userToDto(User user){
        if(user instanceof Tenant tenant){
            return mapper.tenantToUserProfileDto(tenant);
        } else if (user instanceof Landlord landlord){
            return mapper.landlordToUserProfileDto(landlord);
        } else if(user instanceof PropertyManager propertyManager){
            return mapper.propertyManagerToUserProfileDto(propertyManager);
        }
        return null;
    }


   

    
}
