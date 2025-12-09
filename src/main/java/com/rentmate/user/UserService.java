package com.rentmate.user;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.services.CrudServiceInterface;


public interface UserService{
    Optional<User> findByEmail(String email);

    User save(User user);
}
