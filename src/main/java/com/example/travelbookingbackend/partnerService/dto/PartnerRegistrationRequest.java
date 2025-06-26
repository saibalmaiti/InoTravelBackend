package com.example.travelbookingbackend.partnerService.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartnerRegistrationRequest {
    @NotBlank
    private String gstNumber;

    @NotBlank
    private String panNumber;

    @NotBlank
    private String address;

    @NotBlank
    private String phone;
}