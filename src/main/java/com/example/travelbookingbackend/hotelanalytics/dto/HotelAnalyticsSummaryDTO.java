package com.example.travelbookingbackend.hotelanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelAnalyticsSummaryDTO {
    private long totalBookings;
    private long confirmedBookings;
    private long cancelledBookings;

    private long totalIncome; // From confirmed
    private long refundedAmount;
    private long netEarnings;
}
