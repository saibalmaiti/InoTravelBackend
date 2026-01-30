package com.inohub.travel.carpickupservice.controller;

import com.inohub.travel.carpickupservice.dto.NewPickupRouteRequest;
import com.inohub.travel.carpickupservice.dto.UpdatePickUpRoute;
import com.inohub.travel.carpickupservice.entity.PickUpDropLocations;
import com.inohub.travel.carpickupservice.entity.PickupRoute;
import com.inohub.travel.carpickupservice.service.AdminCarPickupService;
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
@Tag(name = "Admin Car PickUp Route Management Services", description = "APIs for authenticated admin to manage pickup routes")
@RequestMapping("/v1/private/car-package-bookings") //todo: need to change to admin
public class AdminCarPickupRouteController {

    private final AdminCarPickupService adminCarPickupService;

    @PostMapping("/add-route")
    public ResponseEntity<PickupRoute> addNewRoute(@RequestBody NewPickupRouteRequest newPickupRouteRequest) {
        PickupRoute pickupRoute = adminCarPickupService.createPickupRoute(newPickupRouteRequest);
        return ResponseEntity.ok().body(pickupRoute);
    }

    @GetMapping("/get-all-route")
    public ResponseEntity<List<PickupRoute>> getPickupRoute() {
        List<PickupRoute> pickupRoutes = adminCarPickupService.getAllPickupRoute();
        return ResponseEntity.ok().body(pickupRoutes);
    }
    @GetMapping("/get-all-locations")
    public ResponseEntity<List<PickUpDropLocations>> getPickupRouteLocations() {
        List<PickUpDropLocations> pickUpDropLocations = adminCarPickupService.getAllPickUpDropLocations();
        return ResponseEntity.ok().body(pickUpDropLocations);
    }
    @PatchMapping("/update-pickup-route")
    public ResponseEntity<PickupRoute> updatePickUpRoute(@RequestParam("id") Long id, @RequestBody UpdatePickUpRoute updatePickUpRoute) {
        PickupRoute pickupRoute = adminCarPickupService.updatePickUpRoute(id, updatePickUpRoute);
        return ResponseEntity.ok().body(pickupRoute);
    }

    @DeleteMapping("/delete-pickup-route")
    public ResponseEntity<Void> deletePickUpRoute(@RequestParam("id") Long id) {
        adminCarPickupService.deletePickUpRoute(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete-location")
    public ResponseEntity<Void> deletePickUpRouteLocation(@RequestParam("id") Long id) {
        adminCarPickupService.deletePickupLocation(id);
        return ResponseEntity.ok().build();
    }
}
