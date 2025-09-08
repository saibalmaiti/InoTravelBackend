package com.inohub.travel.carservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.enums.BookingStatus;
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
public class CombinedCarPackageBookingResponseDTO {
    private String carPackageName;
    private String carType;
    private String carModel;
    private String bookingGroupCode;
    private double totalPrice;
    private String pickUpLocation;
    private Destination destination;
    private LocalDate journeyStartDate;
    private Integer duration;
    private BookingStatus status;
    private LocalDateTime paidAt;
    private LocalDateTime expiredAt;
    private List<CarPackageBookingPaymentDTO> payments;
    private CarDetailsDTO carDetailsDTO;
}
