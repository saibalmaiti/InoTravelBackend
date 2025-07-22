package com.example.travelbookingbackend.hotelanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelBookingSummaryDTO {
    private long totalBookings;
    private long confirmedBookings;
    private long cancelledBookings;
    private double occupancyRate;
}
