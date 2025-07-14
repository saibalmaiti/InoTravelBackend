package com.example.travelbookingbackend.common.dto;

import lombok.Data;

@Data
public class PaymentConfirmationRequest {
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private String razorpaySignature;
}
