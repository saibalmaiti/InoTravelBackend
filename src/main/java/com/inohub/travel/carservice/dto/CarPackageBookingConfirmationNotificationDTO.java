package com.inohub.travel.carservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarPackageBookingConfirmationNotificationDTO {
    private String bookingGroupCode;
    private String packageName;
    private String destination;
    private LocalDate journeyDate;
    private Integer durationDays;
    private String carModel;
    private Integer carCapacity;
    private Double paidPrice;
    private Double totalPrice;

}
