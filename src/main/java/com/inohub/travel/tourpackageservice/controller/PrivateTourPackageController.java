package com.inohub.travel.tourpackageservice.controller;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.enums.QueryStatus;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping("/tour-booking/get-query")
    public ResponseEntity<PaginatedResponse<ResponseUserQueryDTO>> getTourBookingQuery(@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size, @RequestParam(required = false) List<QueryStatus> queryStatus) {
        String uid = getTokenUid();
        log.info("Get Tour Booking Query for user: {}", uid);
        return ResponseEntity.ok(privateTourPackageService.getTourBookingQuery(uid, page, size, queryStatus));
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
