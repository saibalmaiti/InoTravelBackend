package com.inohub.travel.hotelservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingGroupResponseDTO {
    private String bookingGroupCode;
    private String razorpayOrderId; // optional: once created
    private double totalAmount;
    private double initialAmount;
    private String status; // e.g., PENDING, CONFIRMED, etc.
    private LocalDateTime createdAt;
}
