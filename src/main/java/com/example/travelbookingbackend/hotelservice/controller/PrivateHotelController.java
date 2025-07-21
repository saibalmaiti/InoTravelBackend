package com.example.travelbookingbackend.hotelservice.controller;

import com.example.travelbookingbackend.common.dto.PaginatedResponse;
import com.example.travelbookingbackend.common.dto.PaymentConfirmationRequest;
import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.hotelservice.dto.*;
import com.example.travelbookingbackend.hotelservice.service.PrivateRoomBookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private")
public class PrivateHotelController {
    private final PrivateRoomBookingService privateRoomBookingService;

    @Deprecated(forRemoval = true)
    @PostMapping("/{hotelId}/book-room")
    public ResponseEntity<BookingResponseDTO> bookRoom(@PathVariable long hotelId, @Valid @RequestBody CreateBookingRequest request) {
        String uid = getTokenUid();
        return ResponseEntity.ok(privateRoomBookingService.bookRoom(request, uid, hotelId));
    }

    @PostMapping("/{hotelId}/book-rooms")
    public ResponseEntity<BookingGroupResponseDTO> bookRooms(@PathVariable long hotelId, @Valid @RequestBody CreateBookingGroupRequest request) {
        String uid = getTokenUid();
        return ResponseEntity.ok(privateRoomBookingService.bookRoomGroup(request, uid, hotelId));
    }

    @PostMapping("/hotel/confirm-payment")
    public ResponseEntity<?> confirmHotelPayment(@RequestBody @Valid PaymentConfirmationRequest request) {
        String uid = getTokenUid();
        LocalDateTime paidAt = privateRoomBookingService.confirmHotelPaymentFromClient(request, uid);
        return ResponseEntity.ok().body(Map.of("message", "Payment confirmation successful",
                "paidAt", paidAt));
    }

    @GetMapping("/get-bookings")
    public ResponseEntity<PaginatedResponse<CombinedBookingResponseDTO>> getAllBookingsOfUser(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) BookingStatus status) {
        String uid = getTokenUid();
        return ResponseEntity.ok().body(privateRoomBookingService.getAllBookingsOfUser(uid, page, size, status));
    }

    @PostMapping("/hotel/cancel")
    public ResponseEntity<Map<String, String>> cancelRoomBookings(@RequestBody BookingCancelRequestDTO request) {
        String uid = getTokenUid();
        privateRoomBookingService.cancelBookings(request, uid);
        return ResponseEntity.ok(Map.of("message", "Booking(s) cancelled successfully"));
    }

    @GetMapping("/hotel/{bookingCode}/refund-status")
    public ResponseEntity<CancelStatusResponse> getRefundStatus(@PathVariable String bookingCode) {
        String uid = getTokenUid();
        return ResponseEntity.ok().body(privateRoomBookingService.getRefundStatus(uid,bookingCode));
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
