package com.inohub.travel.carpickupservice.controller;

import com.google.api.client.util.DateTime;
import com.inohub.travel.carpickupservice.dto.BookingConfirmationDTO;
import com.inohub.travel.carpickupservice.service.PickUpBookingService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Private Car PickUp Route Booking Services", description = "APIs for authenticated user to book car")
@RequestMapping("/v1/private/car-package-bookings")
public class PrivateCarPickUpController {
    private final PickUpBookingService pickUpBookingService;

    @PostMapping("/create-booking")
    public ResponseEntity<BookingConfirmationDTO> bookCar(@RequestParam("routeid")Long routeId, @RequestParam("pickuplocation") Long pickupLocation, @RequestParam("droplocation") Long dropLocation, @RequestParam("pickUpTime") LocalDateTime pickUpTime){
        String uid = getTokenUid();
        BookingConfirmationDTO bookingConfirmationDTO = pickUpBookingService.bookCar(routeId, pickupLocation, dropLocation, pickUpTime, uid);
        return ResponseEntity.ok().body(bookingConfirmationDTO);
    }

    @GetMapping
    public ResponseEntity<List<BookingConfirmationDTO>> getAllBookings() {
        String uid = getTokenUid();
        List<BookingConfirmationDTO> bookingConfirmationDTOS = pickUpBookingService.getAllPickUpBookings(uid);
        return ResponseEntity.ok().body(bookingConfirmationDTOS);
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
