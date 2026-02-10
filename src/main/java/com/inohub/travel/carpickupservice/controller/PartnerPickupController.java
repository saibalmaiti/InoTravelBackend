package com.inohub.travel.carpickupservice.controller;

import com.inohub.travel.carpickupservice.dto.PickUpCarCurrentBookingDTO;
import com.inohub.travel.carpickupservice.service.PartnerPickupService;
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
@Tag(name = "Partner Car PickUp Management Services", description = "APIs for authenticated partner/drivers to manage car for pickup")
@RequestMapping("/v1/partner/car-package-bookings")
public class PartnerPickupController {

    private final PartnerPickupService partnerPickupService;

    @PostMapping("/register")
    public ResponseEntity<?> registerCarForPickup(@RequestParam Long carId) {
        String partnerId = getTokenUid();
        partnerPickupService.registerCarForPickup(carId, partnerId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/update-location")
    public ResponseEntity<?> updateLocation(@RequestParam Long carId, @RequestParam double latitude, @RequestParam double longitude) {
        partnerPickupService.updateCarLocation(carId, latitude, longitude);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/update-status")
    public ResponseEntity<?> updateStatus(@RequestParam Long carId, @RequestParam Boolean status) {
        partnerPickupService.updateCarStatus(carId, status);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/finish-trip")
    public ResponseEntity<?> finishTrip(@RequestParam Long carId, @RequestParam String tripId) {
        partnerPickupService.finishTrip(carId, tripId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get-current-booking")
    public ResponseEntity<PickUpCarCurrentBookingDTO> getCurrentBooking(@RequestParam Long carId) {
        return ResponseEntity.ok().body(partnerPickupService.getCurrentBooking(carId));
    }

    @GetMapping("/get-all-bookings")
    public ResponseEntity<List<PickUpCarCurrentBookingDTO>> getAllBookings(@RequestParam Long carId) {
        return ResponseEntity.ok().body(partnerPickupService.getAllBookings(carId));
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
