package com.inohub.travel.adminservice.dto;

import com.inohub.travel.common.enums.PartnerStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PartnerApprovalResponse {
    private String id;
    private PartnerStatus status;
    private String email;
}
