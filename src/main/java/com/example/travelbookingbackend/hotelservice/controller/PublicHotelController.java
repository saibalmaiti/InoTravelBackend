package com.example.travelbookingbackend.hotelservice.controller;

import com.example.travelbookingbackend.common.dto.PaginatedResponse;
import com.example.travelbookingbackend.hotelservice.dto.HotelSearchResultDTO;
import com.example.travelbookingbackend.hotelservice.dto.PublicHotelResponseDTO;
import com.example.travelbookingbackend.hotelservice.service.PublicHotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/public")
public class PublicHotelController {
    private final PublicHotelService publicHotelService;


    @GetMapping("/search-hotel")
    public ResponseEntity<PaginatedResponse<HotelSearchResultDTO>> searchHotels(
            @RequestParam String location,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam int requiredRoomCount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(required = false) List<String> amenities
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(publicHotelService.searchHotels(location, checkIn, checkOut, requiredRoomCount,minPrice, maxPrice, tags, amenities, pageable));
    }

    @GetMapping("/{id}/get-hotel")
    public ResponseEntity<PublicHotelResponseDTO> getHotelById(@PathVariable Long id, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                                                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return ResponseEntity.ok(publicHotelService.getHotelById(id, checkIn, checkOut));
    }

    @GetMapping("/get-location")
    public ResponseEntity<List<String>> getLocations() {
        return ResponseEntity.ok(publicHotelService.getLocations());
    }

}
