package com.example.travelbookingbackend.hotelanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TodayCheckInDto {
    String bookingGroupCode;
    String guestName;
    String guestPhone;
    String guestEmail;
    LocalDate checkIn;
    LocalDate checkOut;
    Map<String, Integer> rooms; // roomType → count
}
