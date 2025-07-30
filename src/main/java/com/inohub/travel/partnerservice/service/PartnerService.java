package com.inohub.travel.partnerservice.service;

import com.inohub.travel.common.enums.NotificationEventType;
import com.inohub.travel.common.enums.PartnerStatus;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerService {

    private final UserRepo userRepository;
    private final PartnerRepository partnerRepository;
    private final PartnerRegistrationRequestMapper partnerRegistrationRequestMapper;
    private final PublicPartnerResponseMapper publicPartnerResponseMapper;

    private final NotificationPublisher notificationPublisher;

    public PublicPartnerResponse registerPartner(String firebaseUid, PartnerRegistrationRequest request) {
        User user = userRepository.findById(firebaseUid)
                .orElseThrow(() -> new UserDoesnotExistsException("User not found"));

        if (user.getPartner() != null) {
            //todo:better exception handling
            throw new IllegalArgumentException("Partner profile already exists");
        }
        //create user with partner
        Partner partner = partnerRegistrationRequestMapper.toEntity(request);
        partner.setUser(user);
        user.setPhoneNumber(request.getPhone());
        user.setAddress(request.getAddress());
//        user.setRole(Role.PARTNER); //update the role but status is still pending here
        partner.setStatus(PartnerStatus.PENDING);

        Partner createdPartner = partnerRepository.save(partner);
//        setUserRole(firebaseUid, Role.PARTNER);

        //Generate a partner registration event
        NotificationDTO notificationDTO = new NotificationDTO();
        notificationDTO.setReceiverName(user.getName());
        notificationDTO.setEmail(user.getEmail());
        notificationDTO.setMobileNumber(user.getPhoneNumber());
        notificationDTO.setNotificationEventType(NotificationEventType.PARTNER_REGISTERED);
        notificationPublisher.publishNotification(notificationDTO);

        return publicPartnerResponseMapper.toPublicPartnerResponse(createdPartner);
    }

    public PublicPartnerResponse getPartnerProfile(String uid) {
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new UserDoesnotExistsException("User not found"));
        if(user.getPartner() == null) {
            throw new PartnerDoesNotExsistException("No associated partner profile exists");
        }
        return publicPartnerResponseMapper.toPublicPartnerResponse(user.getPartner());
    }

    public PublicPartnerResponse updatePartnerProfile(String uid, PartnerUpdateRequest partnerUpdateRequest) {
        User user = userRepository.findById(uid)
                .orElseThrow(() -> new UserDoesnotExistsException("User not found"));
        if(user.getPartner() == null) {
            throw new PartnerDoesNotExsistException("No associated partner profile exists");
        }
        Partner partner = user.getPartner();
        if(!partner.getStatus().equals(PartnerStatus.PENDING))
            throw new IllegalStateException("Partner status should be PENDING");
        if(partnerUpdateRequest.getGstNumber() != null)
            partner.setGstNumber(partnerUpdateRequest.getGstNumber());
        if(partnerUpdateRequest.getPanNumber() != null)
            partner.setPanNumber(partnerUpdateRequest.getPanNumber());
        Partner updatedPartner = partnerRepository.save(partner);
        return publicPartnerResponseMapper.toPublicPartnerResponse(updatedPartner);
    }

}