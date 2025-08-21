package com.inohub.travel.adminservice.dto;

import com.inohub.travel.hotelservice.entity.RoomBookingV2;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AwaitingHotelBookingDTO {
    private Long bookingId;
    private String bookingGroupCode;
    private String hotelName;
    private String phoneNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private List<Map<String, String>> roomBookings;
    private LocalDateTime createdAt;

}
