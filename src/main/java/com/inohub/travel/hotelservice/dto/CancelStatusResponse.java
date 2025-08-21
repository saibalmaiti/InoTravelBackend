package com.inohub.travel.hotelservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inohub.travel.common.enums.RefundStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CancelStatusResponse {
    private RefundStatus refundStatus;
    private double refundAmount;
    private double refundPending;
    private double refundFailed;
    private String failureReason;
    private String cancelReason;
    private LocalDateTime cancelAt;
}
