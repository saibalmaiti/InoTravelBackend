package com.inohub.travel.carservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inohub.travel.common.enums.PaymentStatus;
import com.inohub.travel.common.enums.PaymentType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CarPackageBookingPaymentDTO {
    private double amount;
    private PaymentType paymentType;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private PaymentStatus status;
    private LocalDateTime paidAt;
}
