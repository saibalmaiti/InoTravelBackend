package com.inohub.travel.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarPackageBookingPaymentRequestDTO {
    private String bookingGroupCode;
    private String packageName;
    private String carType;
    private LocalDate journeyStartDate;
    private Integer durationDays;
    private double totalPrice;
    private double duePrice;
    private String razorPayOrderId;
}
