package com.example.travelbookingbackend.adminservice.service;

import com.example.travelbookingbackend.adminservice.dto.PartnerApprovalRequest;
import com.example.travelbookingbackend.adminservice.dto.PartnerApprovalResponse;
import com.example.travelbookingbackend.adminservice.dto.PartnerReviewDTO;
import com.example.travelbookingbackend.adminservice.mapper.PartnerApprovalResponseMapper;
import com.example.travelbookingbackend.adminservice.mapper.PartnerReviewDTOMapper;
import com.example.travelbookingbackend.common.enums.PartnerStatus;
import com.example.travelbookingbackend.common.enums.Role;
import com.example.travelbookingbackend.common.exception.PartnerDoesNotExsistException;
import com.example.travelbookingbackend.partnerservice.entity.Partner;
import com.example.travelbookingbackend.partnerservice.repository.PartnerRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerManagementService {

    private final PartnerRepository partnerRepository;
    private final PartnerApprovalResponseMapper partnerApprovalResponseMapper;
    private final PartnerReviewDTOMapper partnerReviewDTOMapper;

    @Transactional
    public PartnerApprovalResponse validatePartner(String firebaseUid, PartnerApprovalRequest request) {
        Partner partner = partnerRepository.findById(firebaseUid).orElseThrow(
                () -> new PartnerDoesNotExsistException("Partner not found"));

        setUserRole(firebaseUid, Role.PARTNER);
        partner.setStatus(PartnerStatus.APPROVED);
        partner.getUser().setRole(Role.PARTNER);
        Partner updatedPartner = partnerRepository.save(partner);
        return partnerApprovalResponseMapper.toPartnerApprovalResponse(updatedPartner);
    }
    @Transactional
    public PartnerApprovalResponse rejectPartner(String firebaseUid, PartnerApprovalRequest request) {
        Partner partner = partnerRepository.findById(firebaseUid).orElseThrow(
                () -> new PartnerDoesNotExsistException("Partner not found"));
        partner.setStatus(PartnerStatus.REJECTED);
        partner.setRejectionReason(request.getComment());
        Partner updatedPartner = partnerRepository.save(partner);
        return partnerApprovalResponseMapper.toPartnerApprovalResponse(updatedPartner);
    }

    public List<PartnerReviewDTO> getAllPartnerForReview() {
        List<Partner> partnerList = partnerRepository.findAllByStatus(PartnerStatus.PENDING);
        if(!partnerList.isEmpty()){
            return partnerList.stream().map(partnerReviewDTOMapper::toPartnerReviewDTO).toList();
        }
        return List.of();
    }

    private void setUserRole(String firebaseUid, Role role) {
        Map<String, Object> claims = Map.of("role", role.toString());
        try {
            FirebaseAuth.getInstance().setCustomUserClaims(firebaseUid, claims);
        } catch (FirebaseAuthException e) {
            log.error("Error setting partner claim, {}", e.getMessage());
            throw new RuntimeException("Failed to set custom claim", e);
        }
    }
}
