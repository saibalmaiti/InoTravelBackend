package com.inohub.travel.common.util;

import com.inohub.travel.common.enums.PaymentType;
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

    public Order createOrder(int amount, String currency, String receipt, String bookingType, PaymentType aFinal) throws RazorpayException {
        log.info("Creating a order of currency: {} and amount: {} for receipt: {}", currency, amount, receipt);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount);
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", receipt);
        JSONObject notes = new JSONObject();
        notes.put("bookingType", bookingType);
        orderRequest.put("notes", notes);

        return razorpayClient.orders.create(orderRequest);
    }

    public boolean validatePayment(String orderId, String paymentId, String razorpaySignature) throws RazorpayException {
            JSONObject json = new JSONObject();
            json.put("razorpay_order_id", orderId);
            json.put("razorpay_payment_id", paymentId);
            json.put("razorpay_signature", razorpaySignature);

            return Utils.verifyPaymentSignature(json, secret);
    }

    public Refund createRefund(int amount, String receipt, String paymentId, String bookingType) throws RazorpayException {
        JSONObject refundRequest = new JSONObject();
        refundRequest.put("amount",amount);
        refundRequest.put("speed", "normal");
        refundRequest.put("receipt", receipt);
        JSONObject notes = new JSONObject();
        notes.put("bookingType", bookingType);
        refundRequest.put("notes", notes);

        return razorpayClient.payments.refund(paymentId, refundRequest);
    }

    public void capturePayment(String paymentId, int amount) throws RazorpayException {
        JSONObject captureRequest = new JSONObject();
        captureRequest.put("amount", amount); // amount in paise
        captureRequest.put("currency", "INR");
        razorpayClient.payments.capture(paymentId, captureRequest);
    }
}
