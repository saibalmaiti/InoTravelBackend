package com.example.travelbookingbackend.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class PaymentConfirmationRequest {
    @NotEmpty(message = "paymentId is missing")
    private String razorpayPaymentId;
    @NotBlank(message = "orderId is missing")
    private String razorpayOrderId;
    @NotBlank(message = "payment signature is missing")
    private String razorpaySignature;
}
