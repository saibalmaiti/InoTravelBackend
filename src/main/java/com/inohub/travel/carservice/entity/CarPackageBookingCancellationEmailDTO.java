package com.inohub.travel.carservice.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarPackageBookingCancellationEmailDTO {
    private String bookingId;
    private String packageTitle;
    private String destination;
    private LocalDate startDate;
    private boolean eligibleForRefund;
    private Double refundAmount;
}
