package com.inohub.travel.partnerservice.controller;

import com.inohub.travel.partnerservice.dto.AddCarRequest;
import com.inohub.travel.partnerservice.dto.CarDetailsDTO;
import com.inohub.travel.partnerservice.dto.UpdateCarRequest;
import com.inohub.travel.partnerservice.service.PartnerCarService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/partner")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Partner Car Registration", description = "APIs for authenticated partner to register and manage car")
public class PartnerPrivateController {
    private final PartnerCarService partnerCarService;

    @PostMapping("/car/add")
    public ResponseEntity<?> addCar(@RequestBody @Valid AddCarRequest addCarRequest) {
        String partnerId = getTokenUid();
        log.info("Adding a new car for partner {}", partnerId);
        partnerCarService.addCar(addCarRequest, partnerId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/car/get-all")
    public ResponseEntity<List<CarDetailsDTO>> getCarDetails() {
        String partnerId = getTokenUid();
        log.info("Getting car details for partner {}", partnerId);
        return ResponseEntity.ok(partnerCarService.getAllCars(partnerId));
    }

    @PatchMapping("/car/update")
    public ResponseEntity<?> updateCar(@RequestBody @Valid UpdateCarRequest updateCarRequest) {
        String partnerId = getTokenUid();
        log.info("Updating car for partner {}, carId: {}", partnerId, updateCarRequest.getCarId());
        partnerCarService.updateCarDetails(partnerId, updateCarRequest);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/car/{carId}/update-status")
    public ResponseEntity<?> updateCarStatus(@PathVariable Long carId) {
        String partnerId = getTokenUid();
        log.info("Updating car status for partner {}, carId: {}", partnerId, carId);
        partnerCarService.updateActiveStatus(partnerId, carId);
        return ResponseEntity.ok().build();
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
