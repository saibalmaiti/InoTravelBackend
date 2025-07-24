package com.example.travelbookingbackend.hotelanalytics.dto;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.common.enums.RefundStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingGroupDetailsDto {
    private String bookingGroupCode;
    private BookingStatus status;
    private double totalAmount;
    private LocalDateTime createdAt;

    private String customerName;
    private String customerPhone;
    private String customerEmail;

    private String hotelName;
    private LocalDate checkinDate;
    private LocalDate checkoutDate;
    private int numberOfGuests;
    private Map<String, Integer> roomTypes;

    private String paymentId;
    private RefundStatus refundStatus;
    private double refundAmount;
    private String refundId;


}
