package com.rentmate.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.rentmate.user.User;
import com.rentmate.user.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService{

    @Autowired
    private UserRepository userRepository;

    @Override
    public User loadUserByUsername(String email) throws UsernameNotFoundException {
      
        final String errorMessage = "User not found with email";

        return userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(errorMessage));
    }
    
}
