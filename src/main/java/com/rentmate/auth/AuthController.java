package com.rentmate.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rentmate.user.UserRepository;

@RestController
public class AuthController {
    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository UserRepository;

    
}
