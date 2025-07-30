package com.inohub.travel.adminservice.service;

import com.inohub.travel.adminservice.dto.PartnerApprovalRequest;
import com.inohub.travel.adminservice.dto.PartnerApprovalResponse;
import com.inohub.travel.adminservice.dto.PartnerReviewDTO;
import com.inohub.travel.adminservice.mapper.PartnerApprovalResponseMapper;
import com.inohub.travel.adminservice.mapper.PartnerReviewDTOMapper;
import com.inohub.travel.common.enums.PartnerStatus;
import com.inohub.travel.common.enums.Role;
import com.inohub.travel.common.exception.PartnerDoesNotExsistException;
import com.inohub.travel.partnerservice.entity.Partner;
import com.inohub.travel.partnerservice.repository.PartnerRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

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
