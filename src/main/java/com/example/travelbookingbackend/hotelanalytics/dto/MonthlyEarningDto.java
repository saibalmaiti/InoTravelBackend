package com.example.travelbookingbackend.hotelanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyEarningDto {
    int month;
    double netEarnings;
    double refundAmounts;
}