package com.inohub.travel.carservice.controller;

import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.service.AdminCarPackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/partner/") //todo: needs to be changed to admin later
public class AdminCarPackageController {
    private final AdminCarPackageService adminCarPackageService;

    @PostMapping("/car-package/add")
    public ResponseEntity<?> addCarPackage(@RequestBody CarPackage carPackage) {
        adminCarPackageService.addCarPackage(carPackage);
        return ResponseEntity.ok().build();
    }
}
