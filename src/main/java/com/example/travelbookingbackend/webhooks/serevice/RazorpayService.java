package com.example.travelbookingbackend.webhooks.serevice;

import com.example.travelbookingbackend.common.enums.RefundStatus;
import com.example.travelbookingbackend.hotelservice.service.PrivateRoomBookingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class RazorpayService {
    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    private final PrivateRoomBookingService privateRoomBookingService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean verifySignature(String payload, String razorpaySignature) {
        log.info("Verifying Razorpay Signature");
        try {
            return Utils.verifyWebhookSignature(payload, razorpaySignature, webhookSecret);
        } catch (Exception e) {
            return false;
        }
    }

    public void processRefundEvent(String payload) {
        try {
            log.info("Processing refund event: {}", payload);
            JsonNode root = objectMapper.readTree(payload);
            String event = root.get("event").asText();

            if (!"refund.processed".equals(event) && !"refund.failed".equals(event)) {
                return;
            }
            JsonNode refund = root.at("/payload/refund/entity");
            String refundId = refund.get("id").asText();
            String paymentId = refund.get("payment_id").asText();
            String status = refund.get("status").asText();
            String failureReason = refund.has("failure_reason") ? refund.get("failure_reason").asText() : null;

            JsonNode notes = refund.get("notes");
            String bookingType = "";
            if(notes != null)
                bookingType = notes.has("bookingType") ? notes.get("bookingType").asText() : "";
            switch (bookingType) {
                case "HOTEL":
                    log.info("Processing HOTEL refund event");
                    RefundStatus refundStatus = "processed".equalsIgnoreCase(status) ? RefundStatus.COMPLETED : RefundStatus.FAILED;
                    privateRoomBookingService.updateRefundStatus(refundId,paymentId,refundStatus,failureReason);
                    break;
                case "CAR":
                    log.info("Processing CAR refund event");
                    break;
                default:
                    log.info("booking type not found dropping event: {}", payload);
                    break;
            }
        } catch (Exception e) {
            log.error("Error processing refund webhook event: {}", e.getMessage());
        }
    }
}
