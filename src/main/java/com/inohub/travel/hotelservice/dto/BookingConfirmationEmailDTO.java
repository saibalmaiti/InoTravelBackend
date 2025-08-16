package com.inohub.travel.hotelservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingConfirmationEmailDTO {
    private String bookingGroupCode;
    private String hotelName;
    private String hotelAddress;
    private String contact;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int numberOfGuests;
    private double totalPrice;
    private double paidPrice;
}
