package com.inohub.travel.carservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarPackageBookingResponse {
    private String bookingGroupCode;
    private String razorpayOrderId;
    private double totalAmount;
    private double initialAmount;
    private String status; // e.g., PENDING, CONFIRMED, etc.
    private LocalDateTime createdAt;
}
