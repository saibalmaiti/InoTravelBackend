package com.inohub.travel.hotelservice.dto;

import com.inohub.travel.common.enums.BookingStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CombinedBookingResponseDTO {
    private String hotelName;
    private String hotelContact;
    private String hotelAddress;
    private String bookingGroupCode;
    private BookingStatus status;
    private double totalPrice;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private LocalDateTime paidAt;
    private LocalDateTime expiredAt;
    private int numberOfGuests;
    private List<HotelBookingPaymentDTO> payments;
    private List<RoomBookingResponseDTO> roomBookingsList;
}
