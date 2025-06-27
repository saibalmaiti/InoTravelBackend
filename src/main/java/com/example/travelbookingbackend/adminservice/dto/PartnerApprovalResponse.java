package com.example.travelbookingbackend.adminservice.dto;

import com.example.travelbookingbackend.common.enums.PartnerStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PartnerApprovalResponse {
    private String uid;
    private PartnerStatus status;
    private String email;
}
