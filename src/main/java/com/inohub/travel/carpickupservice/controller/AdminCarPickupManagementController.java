package com.inohub.travel.carpickupservice.controller;

import com.inohub.travel.carpickupservice.dto.AdminPickUpBookingDTO;
import com.inohub.travel.carpickupservice.dto.AdminPickUpCarDetailsDTO;
import com.inohub.travel.carpickupservice.service.AdminCarPickupService;
import com.inohub.travel.common.enums.BookingStatus;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin Car PickUp Booking Management Services", description = "APIs for authenticated admin to manage pickup bookings")
@RequestMapping("/v1/private/car-package-bookings") //todo: need to change to admin
public class AdminCarPickupManagementController {

    private final AdminCarPickupService adminCarPickupService;

    @GetMapping("/get-bookings")
    public ResponseEntity<List<AdminPickUpBookingDTO>> getAllBookings(@RequestParam BookingStatus status) {
        return ResponseEntity.ok(adminCarPickupService.getAllBookingsByStatus(status));
    }

    @GetMapping("/get-booking-count")
    public ResponseEntity<Long> getBookingPendingCount(@RequestParam BookingStatus status) {
        return ResponseEntity.ok(adminCarPickupService.countPendingBooking());
    }

    @GetMapping("/get-all-car")
    public ResponseEntity<List<AdminPickUpCarDetailsDTO>> getAllAvailableCarsByCapacity(@RequestParam int capacity) {
        return ResponseEntity.ok(adminCarPickupService.getAllAvailableCarsByCapacity(capacity));
    }

    @PatchMapping("/cancel-booking")
    public void cancelBooking(@RequestParam Long bookingId) {
        log.info("Cancelling booking {} by admin", bookingId);
        adminCarPickupService.cancelBooking(bookingId);
    }

    @PatchMapping("/assign-car")
    public ResponseEntity<String> assignCar(@RequestParam Long bookingId, @RequestParam Long carId) {
        log.info("Assigning car {} to booking {} by admin", carId, bookingId);
        adminCarPickupService.assignCar(bookingId, carId);
        return ResponseEntity.ok("Car assigned to the booking");
    }

}
