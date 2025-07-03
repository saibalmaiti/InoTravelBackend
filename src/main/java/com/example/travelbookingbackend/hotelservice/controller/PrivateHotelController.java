package com.example.travelbookingbackend.hotelservice.controller;

import com.example.travelbookingbackend.hotelservice.dto.BookingResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.CreateBookingRequest;
import com.example.travelbookingbackend.hotelservice.service.PrivateRoomBookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private")
public class PrivateHotelController {
    private final PrivateRoomBookingService privateRoomBookingService;

    @PostMapping("/{hotelId}/book-room")
    public ResponseEntity<BookingResponseDTO> bookRoom(@PathVariable long hotelId, @Valid @RequestBody CreateBookingRequest request) {
        String uid = getTokenUid();
        return ResponseEntity.ok(privateRoomBookingService.bookRoom(request, uid, hotelId));
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
