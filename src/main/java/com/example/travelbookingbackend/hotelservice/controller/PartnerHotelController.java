package com.example.travelbookingbackend.hotelservice.controller;

import com.example.travelbookingbackend.common.util.LocationService;
import com.example.travelbookingbackend.hotelservice.dto.CreateHotelRequest;
import com.example.travelbookingbackend.hotelservice.dto.HotelResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.UpdateHotelRequest;
import com.example.travelbookingbackend.hotelservice.service.PartnerHotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/partner")
@RequiredArgsConstructor
public class PartnerHotelController {
    private final PartnerHotelService partnerHotelService;
    private final LocationService locationService;

    @PostMapping("/createhotel")
    public ResponseEntity<?> createHotel(@RequestBody @Valid CreateHotelRequest createHotelRequest) {
        String uid = getTokenUid();
        long hotel_Id = partnerHotelService.createHotel(createHotelRequest, uid);
        return ResponseEntity.status(HttpStatus.CREATED).body(hotel_Id);
    }

    @GetMapping("/gethotels")
    public ResponseEntity<List<HotelResponseDTO>> getPartnerHotels() {
        String partnerId = getTokenUid(); // Extract Firebase UID
        List<HotelResponseDTO> hotels = partnerHotelService.getHotelsByPartner(partnerId);
        return ResponseEntity.ok(hotels);
    }

    @PatchMapping("/{hotelId}/updatehotel")
    public ResponseEntity<HotelResponseDTO> updateHotel(@PathVariable Long hotelId, @Valid @RequestBody UpdateHotelRequest updateHotelRequest) {
        String uid = getTokenUid();
        HotelResponseDTO hotelResponseDTO = partnerHotelService.updateHotel(hotelId, uid, updateHotelRequest);
        return ResponseEntity.ok(hotelResponseDTO);
    }

    @DeleteMapping("/{hotelId}/deletehotel")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long hotelId) {
        String uid = getTokenUid();
        partnerHotelService.deleteHotel(hotelId, uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/get-area")
    public ResponseEntity<List<String>> getAllArea() {
        return ResponseEntity.ok(locationService.getAllArea());
    }


    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
