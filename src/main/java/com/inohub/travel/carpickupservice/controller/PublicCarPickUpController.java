package com.inohub.travel.carpickupservice.controller;

import com.inohub.travel.carpickupservice.dto.PickUpRouteSearchResponse;
import com.inohub.travel.carpickupservice.entity.PickUpDropLocations;
import com.inohub.travel.carpickupservice.service.AdminCarPickupService;
import com.inohub.travel.carpickupservice.service.PublicCarPickUpService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Public Car PickUp Route Booking Services", description = "APIs for public to check routes and prices")
@RequestMapping("/v1/public/car-package-bookings")
public class PublicCarPickUpController {

    private final PublicCarPickUpService publicCarPickUpService;
    private final AdminCarPickupService adminCarPickupService;

    @GetMapping("/get-pickup-route")
    public ResponseEntity<List<PickUpRouteSearchResponse>> getPickupRoute(@RequestParam(value = "pickuplocation")Long pickUpLocationId, @RequestParam(value = "dropuplocation")Long dropLocationId, @RequestParam(value = "numberofpeople")Integer numberOfPeople) {
        List<PickUpRouteSearchResponse> pickupRoutes = publicCarPickUpService.getPickupRoute(pickUpLocationId, dropLocationId, numberOfPeople);
        return ResponseEntity.ok(pickupRoutes);
    }

    @GetMapping("/get-all-locations")
    public ResponseEntity<List<PickUpDropLocations>> getPickupRouteLocations() {
        List<PickUpDropLocations> pickUpDropLocations = adminCarPickupService.getAllPickUpDropLocations();
        return ResponseEntity.ok().body(pickUpDropLocations);
    }
}
