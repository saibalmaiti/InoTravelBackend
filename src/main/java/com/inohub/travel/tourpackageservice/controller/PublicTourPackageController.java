package com.inohub.travel.tourpackageservice.controller;

import com.inohub.travel.tourpackageservice.dto.TourPackageSearchResponse;
import com.inohub.travel.tourpackageservice.enums.TourType;
import com.inohub.travel.tourpackageservice.service.PublicTourPackageService;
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
@RequestMapping("/v1/public")
@Tag(name = "Public Tour Service", description = "APIs for  public to search and view tours")
public class PublicTourPackageController {

    private final PublicTourPackageService publicTourPackageService;

    @GetMapping("/tour-package/search")
    public ResponseEntity<List<TourPackageSearchResponse>> searchPackage(@RequestParam String area, @RequestParam Integer month, @RequestParam(required = false) List<TourType> tourTypes, @RequestParam(required = false) Integer duration) {
        return ResponseEntity.ok(publicTourPackageService.searchPackage(area, month, tourTypes, duration));
    }
}
