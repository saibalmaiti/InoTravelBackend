package com.inohub.travel.carpickupservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingConfirmationDTO {
    private String pickUpLocation;
    private String dropLocation;
    private LocalDateTime pickUpTime;
    private Integer numberOfPeople;
    private String bookingId;
    private LocalDateTime createdAt;
    private String status;
    private Double price;
}
