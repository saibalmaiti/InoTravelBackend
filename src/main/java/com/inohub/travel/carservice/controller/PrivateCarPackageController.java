package com.inohub.travel.carservice.controller;

import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.service.PrivateCarPackageService;
import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.dto.PaymentConfirmationRequest;
import com.inohub.travel.common.enums.BookingStatus;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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
        String uid = getTokenUid();
        return ResponseEntity.ok(privateCarPackageService.createCarPackageBooking(createCarPackageBookingDTO, uid));
    }

    @PostMapping("/car-package-booking/confirm-payment")
    public ResponseEntity<?> confirmCarPackagePayment(@RequestBody @Valid PaymentConfirmationRequest paymentConfirmationRequest) {
        log.info("Confirm car package payment : {}", paymentConfirmationRequest.getRazorpayOrderId());
        LocalDateTime paidAt = privateCarPackageService.confirmCarPackagePaymentFromClient(paymentConfirmationRequest);
        return ResponseEntity.ok().body(Map.of("message", "Payment confirmation successful",
                "paidAt", paidAt));
    }

    @GetMapping("/car-package-booking/get-all")
    public ResponseEntity<PaginatedResponse<CombinedCarPackageBookingResponseDTO>> getAllBookingsOfUser(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) List<BookingStatus> statuses) {
        String uid = getTokenUid();
        log.info("Getting car package bookings for user: {}", uid);
        return ResponseEntity.ok().body(privateCarPackageService.getAllBookingsOfUser(uid, page, size, statuses));
    }

    @PostMapping("/car-package-booking/cancel")
    public ResponseEntity<Map<String, String>> cancelCarPackageBookings(@RequestBody @Valid CancelCarPackageBookingRequest cancelCarPackageBookingRequest) {
        String uid = getTokenUid();
        log.info("Cancel car package booking: {} by {}", cancelCarPackageBookingRequest.getBookingGroupCode(), uid);
        privateCarPackageService.cancelCarPackageBooking(cancelCarPackageBookingRequest, uid);
        return ResponseEntity.ok(Map.of("message", "Car package booking cancelled successfully"));

    }
    @GetMapping("/car-package-booking/{bookingCode}/refund-status")
    public  ResponseEntity<CancelStatusResponse> refundStatus(@PathVariable String bookingCode) {
        String uid = getTokenUid();
        return ResponseEntity.ok().body(privateCarPackageService.getRefundStatus(uid, bookingCode));
    }


    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }

}
