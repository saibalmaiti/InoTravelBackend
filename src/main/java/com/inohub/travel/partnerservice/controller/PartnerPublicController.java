package com.inohub.travel.partnerservice.controller;

import com.inohub.travel.partnerservice.dto.PartnerRegistrationRequest;
import com.inohub.travel.partnerservice.dto.PartnerUpdateRequest;
import com.inohub.travel.partnerservice.dto.PublicPartnerResponse;
import com.inohub.travel.partnerservice.service.PartnerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private/partner")
public class PartnerPublicController {

    private final PartnerService partnerService;

    @PostMapping("/register")
    public ResponseEntity<PublicPartnerResponse> register(@RequestBody @Valid PartnerRegistrationRequest partnerRegistrationRequest) {
        String uid = getTokenUid();
        PublicPartnerResponse response = partnerService.registerPartner(uid, partnerRegistrationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/partner-profile")
    public ResponseEntity<PublicPartnerResponse> getPartnerProfile() {
        String uid = getTokenUid();
        PublicPartnerResponse response = partnerService.getPartnerProfile(uid);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/update-profile")
    public ResponseEntity<PublicPartnerResponse> updatePartnerProfile(@RequestBody PartnerUpdateRequest partnerUpdateRequest) {
        String uid = getTokenUid();
        PublicPartnerResponse response = partnerService.updatePartnerProfile(uid, partnerUpdateRequest);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
