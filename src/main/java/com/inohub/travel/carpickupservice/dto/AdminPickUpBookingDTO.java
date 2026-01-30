package com.inohub.travel.carpickupservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminPickUpBookingDTO {
    private Long id;
    private String bookingGroupCode;
    private LocalDateTime journeyStartDate;
    private Double price;
    private String pickUpLocation;
    private String dropOffLocation;
    private String encodedPolyline;
    private Double distance;
    private Integer numberOfPeople;

}
