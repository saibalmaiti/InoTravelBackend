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
public class BookingConfirmationDTO {
    private Long id;
    private String pickUpLocation;
    private String dropLocation;
    private LocalDateTime pickUpTime;
    private Integer numberOfPeople;
    private String bookingId;
    private LocalDateTime createdAt;
    private String status;
    private Double price;
    private String driverName;
    private String driverPhone;
    private String carPlateNumber;
    private String carModel;
    private Double latitude;
    private Double longitude;
    private Double distance;
    private String encodedPolyline;
}
