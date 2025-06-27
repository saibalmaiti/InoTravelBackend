package com.example.travelbookingbackend.adminservice.dto;

import com.example.travelbookingbackend.common.enums.PartnerStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartnerReviewDTO {
    private String id;
    private String name;
    private String email;
    private String phoneNumber;
    private String gstNumber;
    private String panNumber;
    private String address;
    private PartnerStatus status;
    private String imageUrl;
    private LocalDateTime submittedAt;
}
