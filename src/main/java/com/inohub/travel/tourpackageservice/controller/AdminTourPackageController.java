package com.inohub.travel.tourpackageservice.controller;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.tourpackageservice.dto.TourPackageCreateDTO;
import com.inohub.travel.tourpackageservice.dto.TourPackageListResponseDTO;
import com.inohub.travel.tourpackageservice.dto.UpdateTourPackageRequestDTO;
import com.inohub.travel.tourpackageservice.service.AdminTourPackageService;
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

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/partner") //todo: needs to be changed to admin later
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin Tour Management Service", description = "APIs for authenticated admin to add, modify tour packages")
public class AdminTourPackageController {
    private final AdminTourPackageService adminTourPackageService;

    @PostMapping("/tour-package/create")
    public ResponseEntity<?> createTourPackage(@RequestBody @Valid TourPackageCreateDTO tourPackageCreateDTO) {
        log.info("Creating Tour Package");
        adminTourPackageService.createTourPackage(tourPackageCreateDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/tour-package/get-all")
    public ResponseEntity<PaginatedResponse<TourPackageListResponseDTO>> getAllTourPackage(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        log.info("Getting Tour Packages");
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(adminTourPackageService.getTourPackage(pageable));
    }

    @PatchMapping("/tour-package/status/{id}")
    public ResponseEntity<?> changeCarPackageStatus(@RequestParam boolean status, @PathVariable long id) {
        log.info("Changing status of Tour Package of {} to {}", id, status);
        adminTourPackageService.changeCarPackageStatus(id, status);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


    @PatchMapping("/tour-package/season-status/{id}")
    public ResponseEntity<?> changeTourPackageSeasonStatus(@RequestParam boolean status, @PathVariable long id) {
        log.info("Changing status of Tour Season Price Status of {} to {}", id, status);
        adminTourPackageService.changeTourPackageSeasonStatus(id, status);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("tour-package/update")
    public ResponseEntity<?> updateTourPackage(@RequestBody UpdateTourPackageRequestDTO updateTourPackageRequestDTO) {
        log.info("Updating Tour Package, id={}", updateTourPackageRequestDTO.getPackageId());
        adminTourPackageService.updateTourPackage(updateTourPackageRequestDTO);
        return ResponseEntity.ok().build();
    }
}
