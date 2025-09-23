package com.inohub.travel.adminservice.controller;

import com.inohub.travel.adminservice.service.AdminTourPackageBookingService;
import com.inohub.travel.common.enums.QueryStatus;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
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
@Tag(name = "Admin Tour Package Booking Management Services", description = "APIs for authenticated admin to manage tour bookings (poll urls)")
@RequestMapping("/v1/private/tour-package-bookings") //todo:change to admin
public class AdminTourPackageBookingController {
    private final AdminTourPackageBookingService adminTourPackageBookingService;

    @GetMapping("/poll/count-awaiting")
    public long countAwaitingTourPackageBookings() {
        log.info("Polling for count-awaiting tour bookings");
        return adminTourPackageBookingService.countAwaitingNewBookings();
    }

    @GetMapping("/poll/get-awaiting")
    public ResponseEntity<List<ResponseUserQueryDTO>> getAwaitingTourPackageBookings() {
        log.info("Polling for awaiting tour bookings");
        return ResponseEntity.ok(adminTourPackageBookingService.getAwaitingNewBookings());
    }

    @PatchMapping("/change-status")
    public ResponseEntity<?> changeTourPackageStatus(@RequestParam String ticketId, @RequestParam QueryStatus queryStatus) {
        log.info("Changing status of tour bookings {}, to {}", ticketId, queryStatus);
        adminTourPackageBookingService.changeTourPackageStatus(ticketId, queryStatus);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get-bookings")
    public ResponseEntity<List<ResponseUserQueryDTO>> getBookings(@RequestParam QueryStatus queryStatus) {
        log.info("Getting bookings from tour bookings with status {}", queryStatus);
        return ResponseEntity.ok(adminTourPackageBookingService.getBookings(queryStatus));
    }


}
