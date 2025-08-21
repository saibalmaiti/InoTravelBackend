package com.inohub.travel.adminservice.controller;

import com.inohub.travel.adminservice.dto.AwaitingHotelBookingDTO;
import com.inohub.travel.adminservice.service.AdminHotelBookingService;
import com.inohub.travel.hotelservice.repo.BookingGroupRepo;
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
@Tag(name = "Admin Hotel Booking Management Services", description = "APIs for authenticated admin to manage bookings (poll urls)")
@RequestMapping("/v1/private/bookings") //change private to admin later
public class AdminHotelBookingController {
    private final AdminHotelBookingService adminHotelBookingService;
    private final BookingGroupRepo bookingGroupRepo;

    @GetMapping("/poll/count-awaiting")
    public long countAwaitingHotelBookings() {
        log.info("Polling for count-awaiting hotel bookings");
        return adminHotelBookingService.countAwaitingHotelBookings();
    }

    @GetMapping("/poll/get-awaiting")
    public ResponseEntity<List<AwaitingHotelBookingDTO>> getAwaitingHotelBookings() {
        log.info("Polling for awaiting hotel bookings details");
        return ResponseEntity.ok().body(adminHotelBookingService.getAwaitingHotelBookings());
    }

    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<?> confirmBooking(@PathVariable long bookingId) {
        log.info("Confirming hotel booking {} by {}", bookingId, getTokenUid());
        adminHotelBookingService.confirmBooking(bookingId);
        return ResponseEntity.ok().body("Booking group confirmation successful");
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable long bookingId, @RequestParam String reason) {
        log.info("Canceling hotel booking {} by {}", bookingId, getTokenUid());
        adminHotelBookingService.cancelBooking(bookingId, reason, getTokenUid());
        return ResponseEntity.ok().body("Booking group cancel successful");
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }

}
