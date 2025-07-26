package com.example.travelbookingbackend.profileservice.service;

import com.example.travelbookingbackend.common.enums.NotificationEventType;
import com.example.travelbookingbackend.common.enums.Role;
import com.example.travelbookingbackend.common.exception.FileValidationException;
import com.example.travelbookingbackend.notificationservice.dto.NotificationDTO;
import com.example.travelbookingbackend.notificationservice.pubsub.NotificationPublisher;
import com.example.travelbookingbackend.profileservice.dto.UserDTO;
import com.example.travelbookingbackend.profileservice.dto.UserUpdateDTO;
import com.example.travelbookingbackend.profileservice.entity.User;
import com.example.travelbookingbackend.common.exception.UserAlreadyExistsException;
import com.example.travelbookingbackend.common.exception.UserDoesnotExistsException;
import com.example.travelbookingbackend.profileservice.mapper.UserMapper;
import com.example.travelbookingbackend.profileservice.repository.UserRepo;
import com.google.cloud.storage.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.cloud.StorageClient;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024;

    @Value(("${firebase.storage.bucket}"))
    private String BUCKET_NAME;

    private final UserRepo userRepo;
    private final UserMapper userMapper;

    private final NotificationPublisher notificationPublisher;
    @Transactional
    public ResponseEntity<UserDTO> createUser(UserDTO userDTO) {
        User user = userMapper.toEntity(userDTO);
        boolean isExisting = userRepo.findById(user.getUid()).isPresent();
        if(isExisting)
            throw new UserAlreadyExistsException("User with "+ user.getUid() +" uid already exists");
        User createdUser = userRepo.save(user);
        try {
            setUserRole(createdUser.getUid(), Role.USER);
        } catch (FirebaseAuthException e) {
            log.error("Error while adding user claim in firebase {}",e.getMessage());
            //todo:need to add good exception for usuful error handling
            throw new RuntimeException(e);
        }
        //create a welcome notification to user
        NotificationDTO notificationDTO = new NotificationDTO();
        notificationDTO.setReceiverName(createdUser.getName());
        notificationDTO.setEmail(createdUser.getEmail());
        notificationDTO.setMobileNumber(createdUser.getPhoneNumber());
        notificationDTO.setNotificationEventType(NotificationEventType.USER_REGISTERED);
        notificationPublisher.publishNotification(notificationDTO);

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
        User user = userRepo.findById(uid)
                .orElseThrow(() -> new UserDoesnotExistsException("User doesn't exists"));
        if(user.getImageUrl() != null && !user.getImageUrl().matches("^(https?|ftp)://[^\\s/$.?#].[^\\s]*$"))
            user.setImageUrl(generateSignedUrl(user.getImageUrl()));
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    public ResponseEntity<UserDTO> updateUser(String tokenUid, UserUpdateDTO userUpdateDTO) {
        if(tokenUid == null || tokenUid.trim().isEmpty())
            throw new IllegalArgumentException("User ID cannot be null or empty");
        User user = userRepo.findById(tokenUid)
                .orElseThrow(() -> new UserDoesnotExistsException("User doesn't exists"));
        if(userUpdateDTO.getName() !=null) user.setName(userUpdateDTO.getName());
        if(userUpdateDTO.getPhone() != null) user.setPhoneNumber(userUpdateDTO.getPhone());
        if(userUpdateDTO.getAddress() != null) user.setAddress(userUpdateDTO.getAddress());
        return ResponseEntity.ok(userMapper.toDto(userRepo.save(user)));
    }

    public String uploadProfileImage(String tokenUid, MultipartFile file) {
        // Validate file
        validateImageFile(file);
        User user = userRepo.findById(tokenUid)
                .orElseThrow(() -> new UserDoesnotExistsException("User doesn't exists"));

        String fileName = "profile-images/" + tokenUid + "_" + UUID.randomUUID();
        try{
            Bucket bucket = StorageClient.getInstance().bucket();
            Blob blob = bucket.create(fileName, file.getInputStream(), file.getContentType());
            user.setImageUrl(blob.getName());
            userRepo.save(user);
            return generateSignedUrl(blob.getName());

        } catch (IOException e) {
            log.error("Error updating profile picture {}",e.getMessage());
            //todo: good exception
            throw new RuntimeException(e);
        }
    }

    private void validateImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileValidationException("Image file is required");
        }

        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg") || contentType.equalsIgnoreCase("image/jpg"))) {
            throw new FileValidationException("Only JPG/JPEG images are allowed");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new FileValidationException("File size must not exceed 20MB");
        }

        String fileName = file.getOriginalFilename();
        if (fileName != null &&
                !(fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg"))) {
            throw new FileValidationException("File must have .jpg or .jpeg extension");
        }
    }

    private String generateSignedUrl(String filePath) {
        BlobInfo blobInfo = BlobInfo.newBuilder(BUCKET_NAME, filePath).build();
        URL signedUrl = StorageOptions.getDefaultInstance().getService()
                .signUrl(blobInfo, 168, TimeUnit.HOURS, Storage.SignUrlOption.withV4Signature());
        return signedUrl.toString();
    }

    public void setUserRole(String firebaseUid, Role role) throws FirebaseAuthException {
        Map<String, Object> claims = Map.of("role", role.toString());

        FirebaseAuth.getInstance().setCustomUserClaims(firebaseUid, claims);
    }
}
