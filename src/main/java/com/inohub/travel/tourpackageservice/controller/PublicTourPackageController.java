package com.inohub.travel.tourpackageservice.controller;

import com.inohub.travel.tourpackageservice.dto.CreateTourBookingQueryDTO;
import com.inohub.travel.tourpackageservice.dto.TourPackageResponseDTO;
import com.inohub.travel.tourpackageservice.dto.TourPackageSearchResponse;
import com.inohub.travel.tourpackageservice.enums.TourType;
import com.inohub.travel.tourpackageservice.service.PublicTourPackageService;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/public")
@Tag(name = "Public Tour Service", description = "APIs for  public to search and view tours")
public class PublicTourPackageController {

    private final PublicTourPackageService publicTourPackageService;

    @GetMapping("/tour-package/search")
    public ResponseEntity<List<TourPackageSearchResponse>> searchPackage(@RequestParam String area, @RequestParam Integer month, @RequestParam(required = false) List<TourType> tourTypes, @RequestParam(required = false) Integer duration) {
        return ResponseEntity.ok(publicTourPackageService.searchPackage(area, month, tourTypes, duration));
    }

    @GetMapping("/tour-package/get/{id}")
    public ResponseEntity<TourPackageResponseDTO> getPackage(@PathVariable Long id) {
        log.info("Get tour package with id: {}", id);
        return ResponseEntity.ok(publicTourPackageService.getTourPackage(id));
    }

    @PostMapping("/tour-booking/create-query")
    public ResponseEntity<ResponseUserQueryDTO> createTourBookingQuery(@Valid @RequestBody CreateTourBookingQueryDTO createTourBookingQueryDTO) {
        if (createTourBookingQueryDTO.getContact() == null || createTourBookingQueryDTO.getContact().isBlank())
            throw new IllegalArgumentException("Email or Phone should be not blank");
        return ResponseEntity.ok(publicTourPackageService.createTourBookingQuery(createTourBookingQueryDTO));
    }
}
