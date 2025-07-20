package com.example.travelbookingbackend.common.util;

import com.razorpay.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayUtil {
    private final RazorpayClient razorpayClient;

    @Value("${razorpay.secret}")
    private String secret;

    public Order createOrder(int amount, String currency, String receipt) throws RazorpayException {
        log.info("Creating a order of currency: {} and amount: {} for receipt: {}", currency, amount, receipt);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount);
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", receipt);
        return razorpayClient.orders.create(orderRequest);
    }

    public boolean validatePayment(String orderId, String paymentId, String razorpaySignature) throws RazorpayException {
            JSONObject json = new JSONObject();
            json.put("razorpay_order_id", orderId);
            json.put("razorpay_payment_id", paymentId);
            json.put("razorpay_signature", razorpaySignature);

            return Utils.verifyPaymentSignature(json, secret);
    }

    public Refund createRefund(int amount, String receipt, String paymentId) throws RazorpayException {
        JSONObject refundRequest = new JSONObject();
        refundRequest.put("amount",amount);
        refundRequest.put("speed", "normal");
        refundRequest.put("receipt", receipt);

        return razorpayClient.payments.refund(paymentId);
    }
}
