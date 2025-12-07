package com.rentmate.auth;

import com.rentmate.user.User;

public interface AuthService {
    User getAuthenticatedUser();
}
