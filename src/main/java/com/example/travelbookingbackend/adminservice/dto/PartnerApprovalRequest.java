package com.example.travelbookingbackend.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartnerApprovalRequest {
    private String approver;
    private String comment;
}
