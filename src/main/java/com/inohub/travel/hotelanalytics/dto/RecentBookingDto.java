package com.inohub.travel.hotelanalytics.dto;

import com.inohub.travel.common.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecentBookingDto {
    String bookingGroupCode;
    String guestName;
    String guestPhone;
    String guestEmail;
    LocalDate checkIn;
    LocalDate checkOut;
    int totalRooms;
    double amount;
    BookingStatus status;
}
