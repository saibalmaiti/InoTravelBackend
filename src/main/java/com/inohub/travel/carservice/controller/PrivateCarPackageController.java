package com.inohub.travel.carservice.controller;

import com.inohub.travel.carservice.dto.CarPackageBookingResponse;
import com.inohub.travel.carservice.dto.CreateCarPackageBookingDTO;
import com.inohub.travel.carservice.service.PrivateCarPackageService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/v1/private")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Private Car Package Booking Service", description = "APIs for authenticated user to create and manage car package bookings")
public class PrivateCarPackageController {
    private final PrivateCarPackageService privateCarPackageService;

    @PostMapping("/car-package-booking")
    public ResponseEntity<CarPackageBookingResponse> createCarPackageBooking(@RequestBody @Valid CreateCarPackageBookingDTO createCarPackageBookingDTO) {
        log.info("Create car package booking dto: {}", createCarPackageBookingDTO);
        return ResponseEntity.ok(privateCarPackageService.createCarPackageBooking(createCarPackageBookingDTO));
    }

}
