package com.example.travelbookingbackend.profileservice.service;

import com.example.travelbookingbackend.profileservice.dto.UserDTO;
import com.example.travelbookingbackend.profileservice.dto.UserUpdateDTO;
import com.example.travelbookingbackend.profileservice.entity.User;
import com.example.travelbookingbackend.exception.UserAlreadyExistsException;
import com.example.travelbookingbackend.exception.UserDoesnotExistsException;
import com.example.travelbookingbackend.profileservice.mapper.UserMapper;
import com.example.travelbookingbackend.profileservice.repository.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepo userRepo;
    private final UserMapper userMapper;

    public ResponseEntity<UserDTO> createUser(UserDTO userDTO) {
        User user = userMapper.toEntity(userDTO);
        boolean isExisting = userRepo.findById(user.getUid()).isPresent();
        if(isExisting)
            throw new UserAlreadyExistsException("User with "+ user.getUid() +" uid already exists");
        User createdUser = userRepo.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toDto(createdUser));
    }

    @Transactional
    public ResponseEntity<Void> deleteUser(String uid) {
        if (uid == null || uid.trim().isEmpty())
            throw new IllegalArgumentException("User ID cannot be null or empty");
        if(!userRepo.existsById(uid))
            throw new UserDoesnotExistsException("User doesn't exists");
        try {
            userRepo.deleteById(uid);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        catch (Exception e) {
            log.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    public ResponseEntity<UserDTO> getUser(String uid) {
        if (uid == null || uid.trim().isEmpty())
            throw new IllegalArgumentException("User ID cannot be null or empty");
        Optional<User> user = userRepo.findById(uid);
        if(user.isEmpty())
            throw new UserDoesnotExistsException("User doesn't exists");
        return ResponseEntity.ok(userMapper.toDto(user.get()));
    }

    public ResponseEntity<UserDTO> updateUser(String tokenUid, UserUpdateDTO userUpdateDTO) {

    }
}
