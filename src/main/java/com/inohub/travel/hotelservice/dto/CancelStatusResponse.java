package com.inohub.travel.hotelservice.dto;

import com.inohub.travel.common.enums.RefundStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
