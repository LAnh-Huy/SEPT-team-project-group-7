package com.rentmate.services.impl;

import org.springframework.stereotype.Service;

import com.rentmate.models.User;
import com.rentmate.services.AuthService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Override
    public User getAuthenticatedUser() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAuthenticatedUser'");
    }

}
