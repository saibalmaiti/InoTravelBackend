package com.inohub.travel.adminservice.controller;

import com.inohub.travel.adminservice.dto.AwaitingCarPackageBookingDTO;
import com.inohub.travel.adminservice.dto.AwaitingHotelBookingDTO;
import com.inohub.travel.adminservice.service.AdminCarPackageBookingService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin Car Package Booking Management Services", description = "APIs for authenticated admin to manage bookings (poll urls)")
@RequestMapping("/v1/private/car-package-bookings") //change private to admin later
public class AdminCarPackageBookingController {
    private final AdminCarPackageBookingService adminCarPackageBookingService;

    @GetMapping("/poll/count-awaiting")
    public long countAwaitingHotelBookings() {
        log.info("Polling for count-awaiting car-package bookings");
        return adminCarPackageBookingService.countAwaitingCarPackageBookings();
    }

    @GetMapping("/poll/get-awaiting")
    public ResponseEntity<List<AwaitingCarPackageBookingDTO>> getAwaitingHotelBookings() {
        log.info("Polling for awaiting car-package bookings details");
        return ResponseEntity.ok().body(adminCarPackageBookingService.getAwaitingCarPackageBookings());
    }


}
