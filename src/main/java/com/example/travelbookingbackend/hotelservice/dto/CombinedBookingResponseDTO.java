package com.example.travelbookingbackend.hotelservice.dto;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CombinedBookingResponseDTO {
    private String hotelName;
    private String bookingGroupCode;
    private BookingStatus status;
    private double totalPrice;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private LocalDate paidAt;
    private int numberOfGuests;
    private String razorpayPaymentId;
    private List<RoomBookingResponseDTO> roomBookingsList;
}
