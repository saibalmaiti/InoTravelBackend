package com.inohub.travel.webhooks.controller;

import com.inohub.travel.webhooks.service.RazorpayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/webhooks/razorpay")
@RequiredArgsConstructor
@Tag(name = "Razorpay Webhooks", description = "Webhook endpoints for processing Razorpay payment and refund events")
public class RazorpayWebhookController {

    private final RazorpayService razorpayService;

    @PostMapping("/refund")
    @Operation(
            summary = "Handle refund webhook",
            description = "Processes Razorpay refund webhook events. Validates the signature before processing."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Refund webhook processed successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(type = "string")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid signature or Invalid data",
                    content = @Content(schema = @Schema(hidden = true))

            )
    })
    public ResponseEntity<String> handleRefundWebhook(
            @Parameter(
                    description = "Webhook payload from Razorpay",
                    required = true
            )
            @RequestBody String payload,
            @Parameter(
                    description = "Razorpay webhook signature for verification",
                    required = true
            )
            @RequestHeader("X-Razorpay-Signature") String signature
    ) {

        if (razorpayService.verifySignature(payload, signature)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }

        razorpayService.processRefundEvent(payload);
        return ResponseEntity.ok("Refund webhook received");
    }

    @PostMapping("/payments-update")
    @Operation(
            summary = "Handle payment update webhook",
            description = "Processes Razorpay payment update webhook events. Validates the signature before processing."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Payment update webhook processed successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(type = "string")
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid signature or Invalid data",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<String> handlePaymentsUpdateWebhook(
            @Parameter(
                    description = "Webhook payload from Razorpay",
                    required = true
            )
            @RequestBody String payload,
            @Parameter(
                    description = "Razorpay webhook signature for verification",
                    required = true
            )
            @RequestHeader("X-Razorpay-Signature") String signature
    ) {
        if (razorpayService.verifySignature(payload, signature)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }
        razorpayService.processPaymentEvent(payload);
        return ResponseEntity.ok("Payment update webhook received");
    }
}
