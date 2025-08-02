package com.inohub.travel.profileservice.service;

import com.google.cloud.storage.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.cloud.StorageClient;
import com.inohub.travel.common.enums.Role;
import com.inohub.travel.common.exception.FileValidationException;
import com.inohub.travel.common.exception.UserAlreadyExistsException;
import com.inohub.travel.common.exception.UserDoesnotExistsException;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.profileservice.dto.UserDTO;
import com.inohub.travel.profileservice.dto.UserUpdateDTO;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.mapper.UserMapper;
import com.inohub.travel.profileservice.repository.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private UserMapper userMapper;

    @Mock
    private NotificationPublisher notificationPublisher;

    @Mock
    private Storage storage;

    @Spy
    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserDTO userDTO;
    private UserUpdateDTO userUpdateDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUid("test-uid");
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPhoneNumber("1234567890");
        testUser.setAddress("Test Address");
        testUser.setRole(Role.USER);
        testUser.setImageUrl("https://example.com/image.jpg");

        userDTO = new UserDTO();
        userDTO.setUid("test-uid");
        userDTO.setName("Test User");
        userDTO.setEmail("test@example.com");
        userDTO.setPhoneNumber("1234567890");
        userDTO.setAddress("Test Address");
        userDTO.setRole(Role.USER);
        userDTO.setImageUrl("https://example.com/image.jpg");

        userUpdateDTO = new UserUpdateDTO();
        userUpdateDTO.setName("Updated User");
        userUpdateDTO.setPhone("9876543210");
        userUpdateDTO.setAddress("Updated Address");

        ReflectionTestUtils.setField(userService, "BUCKET_NAME", "test-bucket");
    }

    @Test
    void getUser_Success() {
        when(userRepo.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(userMapper.toDto(testUser)).thenReturn(userDTO);

        ResponseEntity<UserDTO> result = userService.getUser("test-uid");

        assertNotNull(result);
        assertEquals("test-uid", result.getBody().getUid());
        verify(userRepo).findById("test-uid");
        verify(userMapper).toDto(testUser);
    }

    @Test
    void getUser_UserNotFound_ThrowsException() {
        when(userRepo.findById("invalid-uid")).thenReturn(Optional.empty());

        assertThrows(UserDoesnotExistsException.class, () -> {
            userService.getUser("invalid-uid");
        });

        verify(userRepo).findById("invalid-uid");
    }

    @Test
    void updateUser_Success() {
        when(userRepo.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(userRepo.save(any(User.class))).thenReturn(testUser);
        when(userMapper.toDto(testUser)).thenReturn(userDTO);

        ResponseEntity<UserDTO> result = userService.updateUser("test-uid", userUpdateDTO);

        assertNotNull(result);
        assertEquals("test-uid", result.getBody().getUid());
        verify(userRepo).findById("test-uid");
        verify(userRepo).save(any(User.class));
        verify(userMapper).toDto(testUser);
    }

    @Test
    void updateUser_UserNotFound_ThrowsException() {
        when(userRepo.findById("invalid-uid")).thenReturn(Optional.empty());

        assertThrows(UserDoesnotExistsException.class, () -> {
            userService.updateUser("invalid-uid", userUpdateDTO);
        });

        verify(userRepo).findById("invalid-uid");
    }

    @Test
    void uploadProfileImage_Success() throws IOException {
        // Arrange
        String tokenUid = "test-uid";
        MockMultipartFile file = new MockMultipartFile(
                "image", "test.jpg", "image/jpeg", "dummy image content".getBytes()
        );

        User mockUser = new User();
        when(userRepo.findById(tokenUid)).thenReturn(Optional.of(mockUser));
        when(userRepo.save(any(User.class))).thenReturn(mockUser);

        Bucket mockBucket = mock(Bucket.class);
        Blob mockBlob = mock(Blob.class);

        when(mockBlob.getName()).thenReturn("profile-images/test-uid_random");

        try (MockedStatic<StorageClient> mockedStatic = mockStatic(StorageClient.class)) {
            StorageClient mockStorageClient = mock(StorageClient.class);

            mockedStatic.when(StorageClient::getInstance).thenReturn(mockStorageClient);
            when(mockStorageClient.bucket()).thenReturn(mockBucket);
            when(mockBucket.create(anyString(), any(InputStream.class), anyString())).thenReturn(mockBlob);

            doReturn("https://signed-url").when(userService).generateSignedUrl("profile-images/test-uid_random");

            // Act
            String result = userService.uploadProfileImage(tokenUid, file);

            // Assert
            assertNotNull(result);
            assertEquals("https://signed-url", result);
            verify(userRepo).findById(tokenUid);
            verify(userRepo).save(mockUser);
            verify(mockBucket).create(anyString(), any(InputStream.class), eq("image/jpeg"));
        }
    }

    @Test
    void uploadProfileImage_InvalidType_ThrowsException() {
        MockMultipartFile file = new MockMultipartFile(
                "image", "test.png", "image/png", "data".getBytes()
        );

        assertThrows(FileValidationException.class, () -> {
            userService.uploadProfileImage("test-uid", file);
        });
    }

    @Test
    void uploadProfileImage_FileTooLarge_ThrowsException() {
        byte[] largeFile = new byte[21 * 1024 * 1024]; // 21MB
        MockMultipartFile file = new MockMultipartFile(
                "image", "big.jpg", "image/jpeg", largeFile
        );
        assertThrows(FileValidationException.class, () -> {
            userService.uploadProfileImage("test-uid", file);
        });
    }

    @Test
    void uploadProfileImage_UserNotFound_ThrowsException() {
        MockMultipartFile file = new MockMultipartFile(
                "image", "test.jpg", "image/jpeg", "data".getBytes()
        );

        when(userRepo.findById("invalid-uid")).thenReturn(Optional.empty());

        assertThrows(UserDoesnotExistsException.class, () -> {
            userService.uploadProfileImage("invalid-uid", file);
        });

        verify(userRepo).findById("invalid-uid");
    }

    @Test
    void deleteUser_Success() {
        String uid = "user123";
        when(userRepo.existsById(uid)).thenReturn(true);

        ResponseEntity<Void> response = userService.deleteUser(uid);

        verify(userRepo).deleteById(uid);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    @Test
    void deleteUser_NullUid_ThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.deleteUser(null));

        assertEquals("User ID cannot be null or empty", exception.getMessage());
        verify(userRepo, never()).deleteById(anyString());
    }


    @Test
    void deleteUser_EmptyUid_ThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.deleteUser("   "));

        assertEquals("User ID cannot be null or empty", exception.getMessage());
        verify(userRepo, never()).deleteById(anyString());
    }

    @Test
    void deleteUser_UserNotExists_ThrowsException() {
        String uid = "nonexistent-user";
        when(userRepo.existsById(uid)).thenReturn(false);

        assertThrows(UserDoesnotExistsException.class, () -> userService.deleteUser(uid));
        verify(userRepo, never()).deleteById(anyString());
    }

    @Test
    void deleteUser_RepositoryThrowsException_ReturnsServerError() {
        String uid = "user123";
        when(userRepo.existsById(uid)).thenReturn(true);
        doThrow(new RuntimeException("DB error")).when(userRepo).deleteById(uid);

        ResponseEntity<Void> response = userService.deleteUser(uid);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(userRepo).deleteById(uid);
    }

    @Test
    void createUser_Success() throws FirebaseAuthException {
        userDTO.setUid("test-uid"); // ← ensure this matches
        testUser.setUid("test-uid");

        when(userMapper.toEntity(userDTO)).thenReturn(testUser);
        when(userRepo.findById("test-uid")).thenReturn(Optional.empty());
        when(userRepo.save(testUser)).thenReturn(testUser);
        when(userMapper.toDto(testUser)).thenReturn(userDTO);

        doNothing().when(userService).setUserRole("test-uid", Role.USER);
        doNothing().when(notificationPublisher).publishNotification(any(NotificationDTO.class));

        ResponseEntity<UserDTO> response = userService.createUser(userDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(userDTO, response.getBody());
        verify(userRepo).save(testUser);
        verify(notificationPublisher).publishNotification(any());
    }

    @Test
    void createUser_UserAlreadyExists() {
        when(userMapper.toEntity(userDTO)).thenReturn(testUser);
        when(userRepo.findById("test-uid")).thenReturn(Optional.of(testUser));

        assertThrows(UserAlreadyExistsException.class, () -> userService.createUser(userDTO));

        verify(userRepo, never()).save(any());
        verify(notificationPublisher, never()).publishNotification(any());
    }

    @Test
    void createUser_FirebaseAuthException_Thrown() throws FirebaseAuthException {
        when(userMapper.toEntity(userDTO)).thenReturn(testUser);
        when(userRepo.findById("test-uid")).thenReturn(Optional.empty());
        when(userRepo.save(testUser)).thenReturn(testUser);

        // Use mocked FirebaseAuthException to bypass constructor
        doThrow(mock(FirebaseAuthException.class)).when(userService).setUserRole("test-uid", Role.USER);

        assertThrows(RuntimeException.class, () -> userService.createUser(userDTO));

        verify(userRepo).save(testUser);
        verify(notificationPublisher, never()).publishNotification(any());
    }

    @Test
    void generateSignedUrl_Success() throws Exception {
        // Given
        String filePath = "profile-images/test-uid_abc123";
        String expectedUrl = "https://fake-signed-url.com";

        try (MockedStatic<StorageOptions> mockedStatic = mockStatic(StorageOptions.class)) {
            Storage mockedStorage = mock(Storage.class);
            StorageOptions mockedOptions = mock(StorageOptions.class);

            mockedStatic.when(StorageOptions::getDefaultInstance).thenReturn(mockedOptions);
            when(mockedOptions.getService()).thenReturn(mockedStorage);

            // Fix: Use any(BlobInfo.class) instead of eq(blobInfo)
            when(mockedStorage.signUrl(any(BlobInfo.class), eq(168L), eq(TimeUnit.HOURS), any()))
                    .thenReturn(new URL(expectedUrl));

            // When
            String result = userService.generateSignedUrl(filePath);

            // Then
            assertEquals(expectedUrl, result);
            verify(mockedStorage).signUrl(any(BlobInfo.class), eq(168L), eq(TimeUnit.HOURS), any());
        }
    }


    @Test
    void setUserRole_Success() throws FirebaseAuthException {
        // Given
        FirebaseAuth firebaseAuth = mock(FirebaseAuth.class);

        try (MockedStatic<FirebaseAuth> firebaseAuthStatic = mockStatic(FirebaseAuth.class)) {
            firebaseAuthStatic.when(FirebaseAuth::getInstance).thenReturn(firebaseAuth);

            // When
            userService.setUserRole("test-uid", Role.USER);

            // Then
            Map<String, Object> expectedClaims = Map.of("role", "USER");
            verify(firebaseAuth).setCustomUserClaims("test-uid", expectedClaims);
        }
    }


}
