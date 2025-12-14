package com.rentmate.user;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import com.rentmate.auth.AuthService;
import com.rentmate.user.userdto.UserProfileRequestDto;
import com.rentmate.user.userdto.UserProfileResponseDto;





@RestController
@RequestMapping(value = "/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private AuthService AuthService;
    
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> getCurrentUserProfile() {
        try {
            UserProfileResponseDto profileResponseDto = userService.getCurrentUserProfile();
            return ResponseEntity.ok(profileResponseDto);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> updateCurrentUserProfile(
     @RequestBody UserProfileRequestDto request) {

        try{
            UserProfileResponseDto profile = userService.updateCurrentUserProfile(request);
            return ResponseEntity.ok(profile);
        } catch (Exception e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
     }

     @PostMapping("profile/upload-image")
     public ResponseEntity<UserProfileResponseDto> uploadImage(@RequestParam("file") MultipartFile file){
        try {
            return ResponseEntity.ok(userService.updateCurrentUserProfileImage(file));
        } catch (RuntimeException e){
            return ResponseEntity.badRequest().build();
        }
     }
    
}
