package com.example.travelbookingbackend.webhooks.controller;

import com.example.travelbookingbackend.webhooks.serevice.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/webhooks/razorpay")
@RequiredArgsConstructor
public class RazorpayWebhookController {

    private final RazorpayService razorpayService;

    @PostMapping("/refund")
    public ResponseEntity<String> handleRefundWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature) {

        if (razorpayService.verifySignature(payload, signature)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }

        razorpayService.processRefundEvent(payload);
        return ResponseEntity.ok("Refund webhook received");
    }

    @PostMapping("/payments-update")
    public ResponseEntity<String> handlePaymentsUpdateWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature) {
        if (razorpayService.verifySignature(payload, signature)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }
        razorpayService.processPaymentEvent(payload);
        return ResponseEntity.ok("Payment update webhook received");
    }
}
