package com.example.travelbookingbackend.hotelanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelEarningSummaryDTO {
    private double totalIncome;
    private double totalRefund;
    private double processedRefund;
    private double netEarnings;
}
