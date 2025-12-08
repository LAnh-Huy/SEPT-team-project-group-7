package com.rentmate.user;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.rentmate.services.CrudServiceInterface;

@Service
public interface UserService extends CrudServiceInterface<User,UserDto,Long> {
    
}
