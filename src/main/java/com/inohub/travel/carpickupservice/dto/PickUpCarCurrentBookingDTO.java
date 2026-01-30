package com.inohub.travel.carpickupservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PickUpCarCurrentBookingDTO {
    private String bookingId;
    private String pickUpLocation;
    private String dropOffLocation;
    private LocalDateTime journeyDateTime;
    private String userPhoneNumber;
    private String userName;
    private Double pickUpLatitude;
    private Double pickUpLongitude;
    private Double price;
}
