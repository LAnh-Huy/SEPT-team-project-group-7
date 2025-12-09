package com.rentmate.user;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.services.CrudServiceInterface;

@Service
public interface UserService{
    Optional<User> findByEmail(String email);

    Optional<User> findByUserName(String username);

    User save(User user);
}
