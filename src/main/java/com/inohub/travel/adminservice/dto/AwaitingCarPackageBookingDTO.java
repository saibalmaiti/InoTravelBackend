package com.inohub.travel.adminservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AwaitingCarPackageBookingDTO {
    private Long bookingId;
    private String bookingGroupCode;
    private String packageName;
    private String destination;
    private String pickUpLocation;
    private String dropOffLocation;
    private LocalDate journeyDate;
    private Integer durationDays;
    private String carModel;
    private Double totalPrice;
}
