package com.inohub.travel.hotelanalytics.dto;

import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.enums.RefundStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inohub.travel.hotelservice.dto.HotelBookingPaymentDTO;
import com.inohub.travel.hotelservice.entity.HotelRefund;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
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

    private List<HotelBookingPaymentDTO> paymentsList;
    private List<HotelRefund> hotelRefundList;


}
