package com.inohub.travel.hotelservice.dto;

import com.inohub.travel.common.enums.RefundStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class HotelRefundDTO {
    private String bookingGroupCode;
    private double refundAmount;
    private RefundStatus status;
    private String failureReason;
    private double failedAmount;
}
