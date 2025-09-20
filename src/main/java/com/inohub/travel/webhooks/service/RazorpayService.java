package com.inohub.travel.webhooks.service;

import com.inohub.travel.carservice.service.PrivateCarPackageService;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.enums.RefundStatus;
import com.inohub.travel.hotelservice.service.PrivateRoomBookingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RazorpayService {
    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    private final PrivateRoomBookingService privateRoomBookingService;
    private final PrivateCarPackageService privateCarPackageService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean verifySignature(String payload, String razorpaySignature) {
        log.info("Verifying Razorpay Signature");
        try {
            return !Utils.verifyWebhookSignature(payload, razorpaySignature, webhookSecret);
        } catch (Exception e) {
            return true;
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
            RefundStatus refundStatus;
            if (notes != null)
                bookingType = notes.has("bookingType") ? notes.get("bookingType").asText() : "";
            switch (bookingType) {
                case "HOTEL":
                    log.info("Processing HOTEL refund event");
                    refundStatus = "processed".equalsIgnoreCase(status) ? RefundStatus.COMPLETED : RefundStatus.FAILED;
                    privateRoomBookingService.updateRefundStatus(refundId, paymentId, refundStatus, failureReason);
                    break;
                case "CAR-PACKAGE":
                    log.info("Processing CAR refund event");
                    refundStatus = "processed".equalsIgnoreCase(status) ? RefundStatus.COMPLETED : RefundStatus.FAILED;
                    privateCarPackageService.updateRefundStatus(refundId, paymentId, refundStatus, failureReason);
                    break;
                default:
                    log.error("booking type not found dropping refund event: {}", payload);
                    break;
            }
        } catch (Exception e) {
            log.error("Error processing refund webhook event: {}", e.getMessage());
        }
    }

    public void processPaymentEvent(String payload) {
        try {
            log.info("Processing payment event: {}", payload);
            JsonNode root = objectMapper.readTree(payload);
            String event = root.get("event").asText();
            if (!"payment.captured".equals(event)) {
                return;
            }
            JsonNode payment = root.at("/payload/payment/entity");
            String razorpayOrderId = payment.get("order_id").asText();
            String razorpayPaymentId = payment.get("id").asText();
            JsonNode notes = payment.get("notes");
            String bookingType = "";
            if (notes != null)
                bookingType = notes.has("bookingType") ? notes.get("bookingType").asText() : "";
            if (razorpayOrderId == null || razorpayPaymentId == null) {
                log.warn("Missing critical fields in payment webhook: orderId={}, paymentId={}", razorpayOrderId, razorpayPaymentId);
                return;
            }
            switch (bookingType) {
                case "HOTEL":
                    log.info("Hotel booking confirmed via webhook for order: {}", razorpayOrderId);
                    privateRoomBookingService.confirmHotelPaymentFromWebhook(razorpayOrderId, razorpayPaymentId);
                    break;
                case "CAR":
                    log.info("Car booking webhook handling not yet implemented");
                    //todo:temporary
                    privateCarPackageService.confirmCarPackagePaymentFromWebhook(razorpayOrderId, razorpayPaymentId);
                    break;
                case "CAR-PACKAGE":
                    log.info("Car booking webhook handling not yet implemented");
                    privateCarPackageService.confirmCarPackagePaymentFromWebhook(razorpayOrderId, razorpayPaymentId);
                    break;
                default:
                    log.error("booking type not found dropping payment event: {}", payload);
                    break;
            }
        } catch (Exception e) {
            log.error("Error processing payment webhook event: {}", e.getMessage());
        }
    }
}
