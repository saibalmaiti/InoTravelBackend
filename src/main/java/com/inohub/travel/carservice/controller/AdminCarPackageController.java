package com.inohub.travel.carservice.controller;

import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.service.AdminCarPackageService;
import com.inohub.travel.common.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/partner/") //todo: needs to be changed to admin later
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin Car Management Service", description = "APIs for authenticated admin to add, modify car packages")
public class AdminCarPackageController {
    private final AdminCarPackageService adminCarPackageService;

    @PostMapping("/car-package/add")
    public ResponseEntity<?> addCarPackage(@RequestBody @Valid CreateCarPackageRequest createCarPackageRequest) {
        log.info("Creating Car Package");
        adminCarPackageService.addCarPackage(createCarPackageRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/car-package/get-all")
    public ResponseEntity<PaginatedResponse<CarPackageDetailsListResponse>> getAllCarPackages(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        log.info("Get All Car Package");
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(adminCarPackageService.getAllCarPackages(pageable));
    }

    @PatchMapping("/car-package/status/{id}")
    public ResponseEntity<?> changeCarPackageStatus(@RequestParam boolean status, @PathVariable long id) {
        log.info("Changing status of Car Package of {} to {}", id, status);
        adminCarPackageService.changeCarPackageStatus(id, status);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/car-package/season-status/{id}")
    public ResponseEntity<?> chageCarPackageSeasonStatus(@RequestParam boolean status, @PathVariable long id) {
        log.info("Changing status of Car Season Price Status of {} to {}", id, status);
        adminCarPackageService.changeCarPackageSeasonStatus(id, status);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/car-package/update")
    public ResponseEntity<?> updateCarPackage(@RequestParam @Valid UpdateCarPackageDTO updateCarPackageDTO) {
        log.info("Updating Car Package");
        adminCarPackageService.updateCarPackage(updateCarPackageDTO);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/car-package/update-price/{carPackageId}/{carId}")
    public ResponseEntity<?> updateCarPackagePrice(@PathVariable Long carId, @PathVariable Long carPackageId, @RequestBody @Valid List<SeasonPriceDTO> updateCarPriceDTOs) {
        log.info("Updating Car Package Price of carId: {} and packageId: {}", carId, carPackageId);
        adminCarPackageService.updateCarPackagePrice(carPackageId, carId, updateCarPriceDTOs);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/car-package/add-car/{carPackageId}")
    public ResponseEntity<?> addCarToCarPackage(@PathVariable Long carPackageId, @RequestParam @Valid CarTypeDTO carTypeDTO) {
        log.info("Adding New Car to Car Package: {}", carPackageId);
        adminCarPackageService.addCarToCarPackage(carPackageId, carTypeDTO);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/car-package/remove-car/{carPackageId}/{carId}")
    public ResponseEntity<?> removeCarFromPackage(@PathVariable Long carPackageId, @PathVariable Long carId) {
        log.info("Removing car: {} from car package: {}", carPackageId, carId);
        adminCarPackageService.removeCarFromPackage(carPackageId,carId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


    @DeleteMapping("/car-package/delete/{id}")
    public ResponseEntity<?> deleteCarPackage(@PathVariable long id) {
        log.info("Permanently Deleting Car Package of {}", id);
        adminCarPackageService.deleteCarPackage(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
