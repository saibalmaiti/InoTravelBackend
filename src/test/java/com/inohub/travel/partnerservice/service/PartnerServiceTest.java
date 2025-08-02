package com.inohub.travel.partnerservice.service;

import com.inohub.travel.common.enums.NotificationEventType;
import com.inohub.travel.common.enums.PartnerStatus;
import com.inohub.travel.common.enums.Role;
import com.inohub.travel.common.exception.PartnerDoesNotExsistException;
import com.inohub.travel.common.exception.UserDoesnotExistsException;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.partnerservice.dto.PartnerRegistrationRequest;
import com.inohub.travel.partnerservice.dto.PartnerUpdateRequest;
import com.inohub.travel.partnerservice.dto.PublicPartnerResponse;
import com.inohub.travel.partnerservice.entity.Partner;
import com.inohub.travel.partnerservice.mapper.PartnerRegistrationRequestMapper;
import com.inohub.travel.partnerservice.mapper.PublicPartnerResponseMapper;
import com.inohub.travel.partnerservice.repository.PartnerRepository;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartnerServiceTest {

    @Mock
    private UserRepo userRepository;

    @Mock
    private PartnerRepository partnerRepository;

    @Mock
    private PartnerRegistrationRequestMapper partnerRegistrationRequestMapper;

    @Mock
    private PublicPartnerResponseMapper publicPartnerResponseMapper;

    @Mock
    private NotificationPublisher notificationPublisher;

    @InjectMocks
    private PartnerService partnerService;

    private User testUser;
    private Partner testPartner;
    private PartnerRegistrationRequest registrationRequest;
    private PartnerUpdateRequest updateRequest;
    private PublicPartnerResponse publicPartnerResponse;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUid("test-uid");
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPhoneNumber("1234567890");
        testUser.setRole(Role.USER);

        testPartner = new Partner();
        testPartner.setId("test-uid");
        testPartner.setUser(testUser);
        testPartner.setGstNumber("GST123456789");
        testPartner.setPanNumber("ABCDE1234F");
        testPartner.setStatus(PartnerStatus.PENDING);

        registrationRequest = new PartnerRegistrationRequest();
        registrationRequest.setGstNumber("GST123456789");
        registrationRequest.setPanNumber("ABCDE1234F");
        registrationRequest.setPhone("1234567890");
        registrationRequest.setAddress("Test Address");

        updateRequest = new PartnerUpdateRequest();
        updateRequest.setGstNumber("GST987654321");
        updateRequest.setPanNumber("FEDCB4321A");

        publicPartnerResponse = new PublicPartnerResponse();
        publicPartnerResponse.setUid("test-uid");
        publicPartnerResponse.setGstNumber("GST123456789");
        publicPartnerResponse.setPanNumber("ABCDE1234F");
        publicPartnerResponse.setStatus(PartnerStatus.PENDING);
    }

    @Test
    void registerPartner_Success() {
        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(partnerRegistrationRequestMapper.toEntity(registrationRequest)).thenReturn(testPartner);
        when(partnerRepository.save(any(Partner.class))).thenReturn(testPartner);
        when(publicPartnerResponseMapper.toPublicPartnerResponse(testPartner)).thenReturn(publicPartnerResponse);

        PublicPartnerResponse result = partnerService.registerPartner("test-uid", registrationRequest);

        assertNotNull(result);
        assertEquals("test-uid", result.getUid());
        assertEquals(PartnerStatus.PENDING, result.getStatus());

        verify(userRepository).findById("test-uid");
        verify(partnerRegistrationRequestMapper).toEntity(registrationRequest);
        verify(partnerRepository).save(any(Partner.class));
        verify(publicPartnerResponseMapper).toPublicPartnerResponse(testPartner);

        ArgumentCaptor<NotificationDTO> captor = ArgumentCaptor.forClass(NotificationDTO.class);
        verify(notificationPublisher).publishNotification(captor.capture());

        NotificationDTO notification = captor.getValue();
        assertEquals("Test User", notification.getReceiverName());
        assertEquals("test@example.com", notification.getEmail());
        assertEquals("1234567890", notification.getMobileNumber());
        assertEquals(NotificationEventType.PARTNER_REGISTERED, notification.getNotificationEventType());
    }

    @Test
    void registerPartner_UserNotFound_ThrowsException() {
        when(userRepository.findById("invalid-uid")).thenReturn(Optional.empty());

        assertThrows(UserDoesnotExistsException.class, () ->
                partnerService.registerPartner("invalid-uid", registrationRequest));

        verify(userRepository).findById("invalid-uid");
        verifyNoMoreInteractions(partnerRegistrationRequestMapper, partnerRepository,
                publicPartnerResponseMapper, notificationPublisher);
    }

    @Test
    void registerPartner_PartnerAlreadyExists_ThrowsException() {
        testUser.setPartner(testPartner);
        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));

        assertThrows(IllegalArgumentException.class, () ->
                partnerService.registerPartner("test-uid", registrationRequest));

        verify(userRepository).findById("test-uid");
        verifyNoMoreInteractions(partnerRegistrationRequestMapper, partnerRepository,
                publicPartnerResponseMapper, notificationPublisher);
    }

    @Test
    void getPartnerProfile_Success() {
        testUser.setPartner(testPartner);
        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(publicPartnerResponseMapper.toPublicPartnerResponse(testPartner)).thenReturn(publicPartnerResponse);

        PublicPartnerResponse result = partnerService.getPartnerProfile("test-uid");

        assertNotNull(result);
        assertEquals("test-uid", result.getUid());
        assertEquals("GST123456789", result.getGstNumber());
        assertEquals("ABCDE1234F", result.getPanNumber());
    }

    @Test
    void getPartnerProfile_UserNotFound_ThrowsException() {
        when(userRepository.findById("invalid-uid")).thenReturn(Optional.empty());

        assertThrows(UserDoesnotExistsException.class, () ->
                partnerService.getPartnerProfile("invalid-uid"));
    }

    @Test
    void getPartnerProfile_NoPartnerProfile_ThrowsException() {
        testUser.setPartner(null);
        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));

        assertThrows(PartnerDoesNotExsistException.class, () ->
                partnerService.getPartnerProfile("test-uid"));
    }

    @Test
    void updatePartnerProfile_Success() {
        testPartner.setStatus(PartnerStatus.PENDING);
        testUser.setPartner(testPartner);
        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(partnerRepository.save(any(Partner.class))).thenReturn(testPartner);
        when(publicPartnerResponseMapper.toPublicPartnerResponse(testPartner)).thenReturn(publicPartnerResponse);

        PublicPartnerResponse result = partnerService.updatePartnerProfile("test-uid", updateRequest);

        assertNotNull(result);
        assertEquals("test-uid", result.getUid());
    }

    @Test
    void updatePartnerProfile_UserNotFound_ThrowsException() {
        when(userRepository.findById("invalid-uid")).thenReturn(Optional.empty());

        assertThrows(UserDoesnotExistsException.class, () ->
                partnerService.updatePartnerProfile("invalid-uid", updateRequest));
    }

    @Test
    void updatePartnerProfile_NoPartnerProfile_ThrowsException() {
        testUser.setPartner(null);
        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));

        assertThrows(PartnerDoesNotExsistException.class, () ->
                partnerService.updatePartnerProfile("test-uid", updateRequest));
    }

    @Test
    void updatePartnerProfile_PartnerNotPending_ThrowsException() {
        testPartner.setStatus(PartnerStatus.APPROVED);
        testUser.setPartner(testPartner);
        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));

        assertThrows(IllegalStateException.class, () ->
                partnerService.updatePartnerProfile("test-uid", updateRequest));
    }

    @Test
    void updatePartnerProfile_OnlyGstNumberUpdated() {
        testPartner.setStatus(PartnerStatus.PENDING);
        testUser.setPartner(testPartner);
        updateRequest.setPanNumber(null); // Only GST

        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(partnerRepository.save(any(Partner.class))).thenReturn(testPartner);
        when(publicPartnerResponseMapper.toPublicPartnerResponse(testPartner)).thenReturn(publicPartnerResponse);

        PublicPartnerResponse result = partnerService.updatePartnerProfile("test-uid", updateRequest);

        assertNotNull(result);
        assertEquals("test-uid", result.getUid());
    }

    @Test
    void updatePartnerProfile_OnlyPanNumberUpdated() {
        testPartner.setStatus(PartnerStatus.PENDING);
        testUser.setPartner(testPartner);
        updateRequest.setGstNumber(null); // Only PAN

        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(partnerRepository.save(any(Partner.class))).thenReturn(testPartner);
        when(publicPartnerResponseMapper.toPublicPartnerResponse(testPartner)).thenReturn(publicPartnerResponse);

        PublicPartnerResponse result = partnerService.updatePartnerProfile("test-uid", updateRequest);

        assertNotNull(result);
        assertEquals("test-uid", result.getUid());
    }

    @Test
    void updatePartnerProfile_NoFieldUpdated() {
        testPartner.setStatus(PartnerStatus.PENDING);
        testUser.setPartner(testPartner);
        updateRequest.setGstNumber(null);
        updateRequest.setPanNumber(null);

        when(userRepository.findById("test-uid")).thenReturn(Optional.of(testUser));
        when(partnerRepository.save(any(Partner.class))).thenReturn(testPartner);
        when(publicPartnerResponseMapper.toPublicPartnerResponse(testPartner)).thenReturn(publicPartnerResponse);

        PublicPartnerResponse result = partnerService.updatePartnerProfile("test-uid", updateRequest);

        assertNotNull(result);
        assertEquals("test-uid", result.getUid());
    }
}
