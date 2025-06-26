package com.example.travelbookingbackend.partnerService.controller;

import com.example.travelbookingbackend.partnerService.dto.PartnerRegistrationRequest;
import com.example.travelbookingbackend.partnerService.dto.PartnerResponseDTO;
import com.example.travelbookingbackend.partnerService.service.PartnerService;
import com.example.travelbookingbackend.profileservice.dto.UserDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private/partner")
public class PartnerPublicController {

    private final PartnerService partnerService;

    @PostMapping("/register")
    public ResponseEntity<PartnerResponseDTO> register(@RequestBody @Valid PartnerRegistrationRequest partnerRegistrationRequest) {
        String uid = getTokenUid();
        PartnerResponseDTO response = partnerService.registerPartner(uid, partnerRegistrationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
