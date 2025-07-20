package com.example.travelbookingbackend.profileservice.controller;

import com.example.travelbookingbackend.profileservice.dto.UserDTO;
import com.example.travelbookingbackend.common.exception.UnAuthorizedAccessException;
import com.example.travelbookingbackend.profileservice.dto.UserUpdateDTO;
import com.example.travelbookingbackend.profileservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/v1/private")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserDTO userDTO) {
        if(validateTokenWithRequest(userDTO.getUid()))
            throw new UnAuthorizedAccessException("Token uid and request uid do not match");
    return userService.createUser(userDTO);
    //note:after creating the user client should do getIdToken(true) to refresh the token and get token with claim
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getProfile(@RequestParam String uid) {
        if(validateTokenWithRequest(uid))
            throw new UnAuthorizedAccessException("Token uid and request uid do not match");
        return userService.getUser(uid);
    }

    @DeleteMapping("/deregister")
    public ResponseEntity<Void> deleteUser(@RequestParam String uid){
        if(validateTokenWithRequest(uid))
            throw new UnAuthorizedAccessException("Token uid and request uid do not match");
        return userService.deleteUser(uid);
    }

    @PatchMapping("/updateprofile")
    public ResponseEntity<UserDTO> updateProfile(@Valid @RequestBody UserUpdateDTO userUpdateDTO){
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String tokenUid = securityContext.getAuthentication().getPrincipal().toString();
        return userService.updateUser(tokenUid, userUpdateDTO);
    }

    @PatchMapping("/updateprofile/image")
    public ResponseEntity<String> updateProfileImage(@RequestParam("image") MultipartFile file){
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String tokenUid = securityContext.getAuthentication().getPrincipal().toString();
        String imageUrl = userService.uploadProfileImage(tokenUid, file);
        return ResponseEntity.ok(imageUrl);
    }


    private boolean validateTokenWithRequest(String requestUid) {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        String tokenUid = securityContext.getAuthentication().getPrincipal().toString();
        return !tokenUid.equals(requestUid);
    }

}
