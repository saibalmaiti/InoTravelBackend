package com.inohub.travel.carservice.controller;

import com.inohub.travel.carservice.dto.CarPackageDetailsResponse;
import com.inohub.travel.carservice.dto.CarPackageSearchResponse;
import com.inohub.travel.carservice.enums.CarType;
import com.inohub.travel.carservice.service.PublicCarPackageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/public")
@RequiredArgsConstructor
@Tag(name = "Public Car Management Service", description = "APIs for public use to get data")
public class PublicCarPackageController {
    public final PublicCarPackageService publicCarPackageService;

    @GetMapping("/get-destinations")
    public ResponseEntity<List<String>> getDestinations() {
        return ResponseEntity.ok(publicCarPackageService.getDestinations());
    }

    @GetMapping("/get-states")
    public ResponseEntity<List<String>> getStates() {
        return ResponseEntity.ok(publicCarPackageService.getStates());
    }

    @GetMapping("/search/car-package")
    public ResponseEntity<List<CarPackageSearchResponse>> searchPackage(@RequestParam String area, @RequestParam Integer month, @RequestParam(required = false) List<CarType> carTypes, @RequestParam(required = false) Integer duration) {
        return ResponseEntity.ok(publicCarPackageService.searchPackage(area, month, carTypes, duration));
    }

    @GetMapping("/{id}/car-package/details")
    public ResponseEntity<CarPackageDetailsResponse> getCarPackageDetails(@PathVariable Long id) {
        return ResponseEntity.ok(publicCarPackageService.getCarPackageDetails(id));
    }


}
