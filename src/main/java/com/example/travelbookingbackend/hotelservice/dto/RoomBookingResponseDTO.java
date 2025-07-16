package com.example.travelbookingbackend.hotelservice.dto;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RoomBookingResponseDTO {
    private  String roomName;
    private String roomBookingCode;
    private int numberOfRooms;
    private int cancelledRooms;
    private BookingStatus status;
    private double totalPrice;

}
