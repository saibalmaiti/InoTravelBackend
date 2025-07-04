package com.example.travelbookingbackend.common.util;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayUtil {
    private final RazorpayClient razorpayClient;

    public Order createOrder(int amount, String currency, String receipt) throws RazorpayException {
        log.info("Creating a order of currency: {} and amount: {} for receipt: {}", currency, amount, receipt);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount);
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", receipt);
        return razorpayClient.orders.create(orderRequest);
    }
}
