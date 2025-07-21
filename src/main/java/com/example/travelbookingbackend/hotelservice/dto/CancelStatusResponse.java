package com.example.travelbookingbackend.hotelservice.dto;

import com.example.travelbookingbackend.common.enums.RefundStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Ref;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancelStatusResponse {
    private RefundStatus refundStatus;
    private double refundAmount;
    private String cancelReason;
    private LocalDateTime cancelAt;
}
