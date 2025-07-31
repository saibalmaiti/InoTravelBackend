package com.inohub.travel.adminservice.controller;

import com.inohub.travel.adminservice.dto.PartnerApprovalRequest;
import com.inohub.travel.adminservice.dto.PartnerApprovalResponse;
import com.inohub.travel.adminservice.dto.PartnerReviewDTO;
import com.inohub.travel.adminservice.service.PartnerManagementService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private/partner") //this need to be updated to admin to press admin security later
@Tag(name = "Admin Partner Management", description = "APIs for admin management of partner approvals and reviews")
@Hidden
public class PartnerManagementController {

    private final PartnerManagementService partnerManagementService;

    @PostMapping("/{id}/approve")
    @Operation(
        summary = "Approve a partner",
        description = "Approves a partner registration request with optional comments"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Partner approved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = PartnerApprovalResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Partner not found"
        )
    })
    public ResponseEntity<PartnerApprovalResponse> approvePartner(
        @Parameter(
            description = "Partner UID to approve",
            required = true
        )
        @PathVariable("id") String uid,
        @Parameter(
            description = "Approval request data",
            required = true
        )
        @RequestBody PartnerApprovalRequest request
    ) {
        return ResponseEntity.ok(partnerManagementService.validatePartner(uid, request));
    }

    @PostMapping("/{id}/rejected")
    @Operation(
        summary = "Reject a partner",
        description = "Rejects a partner registration request with rejection reason"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Partner rejected successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = PartnerApprovalResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Partner not found"
        )
    })
    public ResponseEntity<PartnerApprovalResponse> rejectPartner(
        @Parameter(
            description = "Partner UID to reject",
            required = true
        )
        @PathVariable("id") String uid,
        @Parameter(
            description = "Rejection request data",
            required = true
        )
        @RequestBody PartnerApprovalRequest request
    ) {
        return ResponseEntity.ok(partnerManagementService.rejectPartner(uid, request));
    }

    @GetMapping("/all-partner-request")
    @Operation(
        summary = "Get all partner requests",
        description = "Retrieves all partner registration requests pending review"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Partner requests retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "array")
            )
        )
    })
    public ResponseEntity<List<PartnerReviewDTO>> getAllPartnerRequest(){
        return ResponseEntity.ok(partnerManagementService.getAllPartnerForReview());
    }

}
