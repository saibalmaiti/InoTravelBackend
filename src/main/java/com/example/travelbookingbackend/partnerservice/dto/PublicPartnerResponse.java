package com.example.travelbookingbackend.partnerservice.dto;

import com.example.travelbookingbackend.common.enums.PartnerStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PublicPartnerResponse {

    private String uid;
    private String address;
    private String gstNumber;
    private String panNumber;
    private PartnerStatus status;
    private String email;
    private String phoneNumber;
    private String rejectionReason;
}
