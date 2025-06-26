package com.example.travelbookingbackend.partnerService.service;

import com.example.travelbookingbackend.common.enums.PartnerStatus;
import com.example.travelbookingbackend.common.enums.Role;
import com.example.travelbookingbackend.common.exception.UserDoesnotExistsException;
import com.example.travelbookingbackend.partnerService.dto.PartnerRegistrationRequest;
import com.example.travelbookingbackend.partnerService.dto.PartnerResponseDTO;
import com.example.travelbookingbackend.partnerService.entity.Partner;
import com.example.travelbookingbackend.partnerService.mapper.PartnerRegistrationRequestMapper;
import com.example.travelbookingbackend.partnerService.repository.PartnerRepository;
import com.example.travelbookingbackend.profileservice.entity.User;
import com.example.travelbookingbackend.profileservice.repository.UserRepo;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerService {

    private final UserRepo userRepository;
    private final PartnerRepository partnerRepository;
    private final PartnerRegistrationRequestMapper partnerRegistrationRequestMapper;

    public PartnerResponseDTO registerPartner(String firebaseUid, PartnerRegistrationRequest request) {
        User user = userRepository.findById(firebaseUid)
                .orElseThrow(() -> new UserDoesnotExistsException("User not found"));

        if (user.getPartner() != null) {
            //todo:better exception handling
            throw new IllegalStateException("Partner profile already exists");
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

        return new PartnerResponseDTO(createdPartner.getStatus(), createdPartner.getUser().getEmail());
    }

    public void setUserRole(String firebaseUid, Role role) {
        Map<String, Object> claims = Map.of("role", role.toString());
        try {
            FirebaseAuth.getInstance().setCustomUserClaims(firebaseUid, claims);
        } catch (FirebaseAuthException e) {
            log.error("Error setting partner claim, {}", e.getMessage());
            throw new RuntimeException("Failed to set custom claim", e);
        }
    }
}