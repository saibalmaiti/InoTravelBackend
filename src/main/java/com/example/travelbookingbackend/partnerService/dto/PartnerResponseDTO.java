package com.example.travelbookingbackend.partnerService.dto;

import com.example.travelbookingbackend.common.enums.PartnerStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartnerResponseDTO {
    private PartnerStatus status;
    private String email;
}
