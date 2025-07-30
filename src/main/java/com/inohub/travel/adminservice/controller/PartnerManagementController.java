package com.inohub.travel.adminservice.controller;

import com.inohub.travel.adminservice.dto.PartnerApprovalRequest;
import com.inohub.travel.adminservice.dto.PartnerApprovalResponse;
import com.inohub.travel.adminservice.dto.PartnerReviewDTO;
import com.inohub.travel.adminservice.service.PartnerManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private/partner") //this need to be updated to admin to press admin security later
public class PartnerManagementController {

    private final PartnerManagementService partnerManagementService;

    @PostMapping("/{id}/approve")
    public ResponseEntity<PartnerApprovalResponse> approvePartner(@PathVariable("id") String uid, @RequestBody PartnerApprovalRequest request) {
        return ResponseEntity.ok(partnerManagementService.validatePartner(uid, request));
    }

    @PostMapping("/{id}/rejected")
    public ResponseEntity<PartnerApprovalResponse> rejectPartner(@PathVariable("id") String uid, @RequestBody PartnerApprovalRequest request) {
        return ResponseEntity.ok(partnerManagementService.rejectPartner(uid, request));
    }

    @GetMapping("/all-partner-request")
    public  ResponseEntity<List<PartnerReviewDTO>> getAllPartnerRequest(){
        return ResponseEntity.ok(partnerManagementService.getAllPartnerForReview());
    }

}
