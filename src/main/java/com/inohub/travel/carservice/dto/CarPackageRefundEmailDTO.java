package com.inohub.travel.carservice.dto;

import com.inohub.travel.common.enums.RefundStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class CarPackageRefundEmailDTO {
    private String bookingGroupCode;
    private double refundAmount;
    private RefundStatus status;
    private String failureReason;
    private double failedAmount;
}