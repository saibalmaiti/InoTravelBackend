package com.inohub.travel.partnerservice.controller;

import com.inohub.travel.partnerservice.dto.PartnerRegistrationRequest;
import com.inohub.travel.partnerservice.dto.PartnerUpdateRequest;
import com.inohub.travel.partnerservice.dto.PublicPartnerResponse;
import com.inohub.travel.partnerservice.service.PartnerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private/partner")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Partner Management", description = "APIs for partner registration and profile management")
public class PartnerPublicController {

    private final PartnerService partnerService;

    @PostMapping("/register")
    @Operation(
            summary = "Register a new partner",
            description = "Registers a new partner account with the provided business information"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Partner registered successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PublicPartnerResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or partner already exists",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Data Not Found",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<PublicPartnerResponse> register(
            @Parameter(
                    description = "Partner registration data",
                    required = true
            )
            @RequestBody @Valid PartnerRegistrationRequest partnerRegistrationRequest
    ) {
        String uid = getTokenUid();
        PublicPartnerResponse response = partnerService.registerPartner(uid, partnerRegistrationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/partner-profile")
    @Operation(
            summary = "Get partner profile",
            description = "Retrieves the profile information for the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Partner profile retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PublicPartnerResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Partner/User not found",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<PublicPartnerResponse> getPartnerProfile() {
        String uid = getTokenUid();
        PublicPartnerResponse response = partnerService.getPartnerProfile(uid);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/update-profile")
    @Operation(
            summary = "Update partner profile",
            description = "Updates the profile information for the authenticated partner"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Partner profile updated successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PublicPartnerResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Partner/User not found"
            )
    })
    public ResponseEntity<PublicPartnerResponse> updatePartnerProfile(
            @Parameter(
                    description = "Partner profile update data",
                    required = true
            )
            @RequestBody PartnerUpdateRequest partnerUpdateRequest
    ) {
        String uid = getTokenUid();
        PublicPartnerResponse response = partnerService.updatePartnerProfile(uid, partnerUpdateRequest);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
