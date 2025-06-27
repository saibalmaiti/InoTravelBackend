package com.example.travelbookingbackend.partnerservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartnerUpdateRequest {
    private String gstNumber;
    private String panNumber;
}