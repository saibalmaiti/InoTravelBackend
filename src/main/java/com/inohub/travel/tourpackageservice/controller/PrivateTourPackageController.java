package com.inohub.travel.tourpackageservice.controller;

import com.inohub.travel.tourpackageservice.dto.CreateTourBookingQueryDTO;
import com.inohub.travel.tourpackageservice.service.PrivateTourPackageService;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Private Tour Service", description = "APIs for  authenticate users to search and view tours")
public class PrivateTourPackageController {
    private final PrivateTourPackageService privateTourPackageService;
    @PostMapping("/tour-booking/create-query")
    public ResponseEntity<ResponseUserQueryDTO> createTourBookingQuery(@Valid @RequestBody CreateTourBookingQueryDTO createTourBookingQueryDTO) {
        log.info("Create Tour Booking Query for package: {}", createTourBookingQueryDTO.getPackageId());
        return ResponseEntity.ok(privateTourPackageService.createTourBookingQuery(createTourBookingQueryDTO, getTokenUid()));
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
