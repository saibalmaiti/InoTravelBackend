package com.inohub.travel.carservice.controller;

import com.inohub.travel.carservice.dto.CreateCarPackageRequest;
import com.inohub.travel.carservice.service.AdminCarPackageService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/partner/") //todo: needs to be changed to admin later
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin Car Management Service", description = "APIs for authenticated admin to add, modify car packages")
public class AdminCarPackageController {
    private final AdminCarPackageService adminCarPackageService;

    @PostMapping("/car-package/add")
    public ResponseEntity<?> addCarPackage(@RequestBody @Valid CreateCarPackageRequest createCarPackageRequest) {
        adminCarPackageService.addCarPackage(createCarPackageRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
