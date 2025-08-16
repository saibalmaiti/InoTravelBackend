package com.inohub.travel.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelBookingPaymentRequestDTO {
    private String bookingGroupCode;
    private String hotelName;
    private String hotelAddress;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int numberOfGuests;
    private double totalPrice;
    private double duePrice;
    private String razorPayOrderId;
}