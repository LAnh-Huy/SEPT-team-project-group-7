package com.rentmate.auth;

import org.springframework.stereotype.Service;

import com.rentmate.user.User;

public interface AuthService {
    User getAuthenticatedUser();
}
