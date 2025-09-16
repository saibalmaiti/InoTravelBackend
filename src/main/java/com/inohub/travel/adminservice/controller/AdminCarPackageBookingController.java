package com.inohub.travel.adminservice.controller;

import com.inohub.travel.adminservice.dto.AdminCarDetailsDTO;
import com.inohub.travel.adminservice.dto.AwaitingCarPackageBookingDTO;
import com.inohub.travel.adminservice.service.AdminCarPackageBookingService;
import com.inohub.travel.common.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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

    //todo: carId is required need to change after full impl
    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<String> confirmCarPackageBooking(@PathVariable Long bookingId, @RequestParam(required = false) Long carId) {
        log.info("Confirming hotel booking {} by {}", bookingId, getTokenUid());
        adminCarPackageBookingService.confirmCarPackageBooking(bookingId, carId);
        return ResponseEntity.ok().body("Car package booking confirmation successful");
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable long bookingId, @RequestParam String reason) {
        log.info("Canceling car package booking {} by {}", bookingId, getTokenUid());
        adminCarPackageBookingService.cancelBooking(bookingId, reason, getTokenUid());
        return ResponseEntity.ok().body("Car package booking cancel successful");
    }

    @GetMapping("/{bookingId}/search-car")
    public ResponseEntity<PaginatedResponse<AdminCarDetailsDTO>> searchCarPackageBooking(@PathVariable Long bookingId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        log.info("Searching car package booking {}", bookingId);
        return ResponseEntity.ok().body(adminCarPackageBookingService.searchCarPackageBooking(bookingId, page, size));
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }

}
