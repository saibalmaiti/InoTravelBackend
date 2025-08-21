package com.inohub.travel.hotelservice.controller;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.dto.PaymentConfirmationRequest;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.hotelservice.dto.*;
import com.inohub.travel.hotelservice.service.PrivateRoomBookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/private")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Private Hotel Services", description = "APIs for authenticated users to book hotels, manage payments, and view bookings")
public class PrivateHotelController {
    private final PrivateRoomBookingService privateRoomBookingService;

    @PostMapping("/{hotelId}/book-rooms")
    @Operation(
            summary = "Book rooms in a hotel",
            description = "Creates a booking for multiple rooms in a specific hotel"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Booking created successfully",
                    content = @Content(schema = @Schema(implementation = BookingGroupResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or payment failure",
                    content = @Content(schema = @Schema(example = "{\"error\": \"Bad Request\", \"message\": \"Invalid check-in or check-out dates\"}"))),
            @ApiResponse(responseCode = "404", description = "Hotel or room not found",
                    content = @Content(schema = @Schema(example = "{\"error\": \"Resource not found\", \"message\": \"Room not found with ID: 101\"}"))),
            @ApiResponse(responseCode = "409", description = "Room unavailable or booking conflict",
                    content = @Content(schema = @Schema(example = "{\"error\": \"Conflict\", \"message\": \"Only 2 rooms available for Room ID 105 on 2025-08-01\"}"))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(example = "{\"error\": \"Internal Server Error\", \"message\": \"Something went wrong. Please try again later.\"}")))
    })
    public ResponseEntity<BookingGroupResponseDTO> bookRooms(
            @Parameter(
                    description = "Hotel ID to book rooms in",
                    required = true
            )
            @PathVariable long hotelId,
            @Parameter(
                    description = "Booking request details",
                    required = true
            )
            @Valid @RequestBody CreateBookingGroupRequest request
    ) {
        String uid = getTokenUid();
        return ResponseEntity.ok(privateRoomBookingService.bookRoomGroup(request, uid, hotelId));
    }

    @PostMapping("/hotel/confirm-payment")
    @Operation(
            summary = "Confirm hotel payment",
            description = "Confirms payment for a hotel booking after successful payment processing"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Payment confirmed successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"message\": \"Payment confirmation successful\", \"paidAt\": \"2025-08-01T10:23:45\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid payment confirmation request or payment signature is invalid",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Bad Request\", \"message\": \"Payment signature is invalid. Possible fraud attempt.\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User not authorized to confirm this payment",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Unauthorized\", \"message\": \"Order does not belong to the user\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Booking group not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Resource not found\", \"message\": \"Booking group not found\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Payment already processed",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Payment Status Already Updated\", \"message\": \"Payment for this order has already been confirmed\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while confirming payment",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Internal Server Error\", \"message\": \"Something went wrong. Please try again later.\" }"
                            )
                    )
            )
    })

    public ResponseEntity<?> confirmHotelPayment(
            @Parameter(
                    description = "Payment confirmation details",
                    required = true
            )
            @RequestBody @Valid PaymentConfirmationRequest request
    ) {
        String uid = getTokenUid();
        LocalDateTime paidAt = privateRoomBookingService.confirmHotelPaymentFromClient(request, uid);
        return ResponseEntity.ok().body(Map.of("message", "Payment confirmation successful",
                "paidAt", paidAt));
    }

    @GetMapping("/get-bookings")
    @Operation(
            summary = "Get user bookings",
            description = "Retrieves paginated list of all bookings for the authenticated user with optional status filter"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Bookings retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PaginatedResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No bookings found for the user",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Resource not found\", \"message\": \"No booking found under user\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error while retrieving bookings",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Internal Server Error\", \"message\": \"Something went wrong. Please try again later.\" }"
                            )
                    )
            )
    })

    public ResponseEntity<PaginatedResponse<CombinedBookingResponseDTO>> getAllBookingsOfUser(
            @Parameter(
                    description = "Page number (0-based)"
            )
            @RequestParam(defaultValue = "0") int page,
            @Parameter(
                    description = "Number of results per page"
            )
            @RequestParam(defaultValue = "10") int size,
            @Parameter(
                    description = "Filter by booking statuses"
            )
            @RequestParam(required = false) List<BookingStatus> statuses
    ) {
        String uid = getTokenUid();
        return ResponseEntity.ok().body(privateRoomBookingService.getAllBookingsOfUser(uid, page, size, statuses));
    }

    @PostMapping("/hotel/cancel")
    @Operation(
            summary = "Cancel hotel bookings",
            description = "Cancels one or more hotel bookings and initiates refund process"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking(s) cancelled successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"message\": \"Booking(s) cancelled successfully\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid cancellation request",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Bad Request\", \"message\": \"Only confirmed rooms can be cancelled\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Booking not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Resource not found\", \"message\": \"Booking not found\" }"
                            )
                    )
            )
    })
    public ResponseEntity<Map<String, String>> cancelRoomBookings(
            @Parameter(
                    description = "Booking cancellation request",
                    required = true
            )
            @RequestBody BookingCancelRequestDTO request
    ) {
        String uid = getTokenUid();
        privateRoomBookingService.cancelBookings(request, uid);
        return ResponseEntity.ok(Map.of("message", "Booking(s) cancelled successfully"));
    }

    @GetMapping("/hotel/{bookingCode}/refund-status")
    @Operation(
            summary = "Get refund status",
            description = "Retrieves the refund status for a cancelled booking"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Refund status retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CancelStatusResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request – booking is not cancelled",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Bad Request\", \"message\": \"This booking is not cancelled\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized – booking does not belong to the user",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Unauthorized\", \"message\": \"This booking does not belong to the user\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Booking, cancellation log, or refund record not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Resource not found\", \"message\": \"Hotel refund record not found\" }"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error occurred",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "object",
                                    example = "{ \"error\": \"Internal Server Error\", \"message\": \"Something went wrong. Please try again later.\" }"
                            )
                    )
            )
    })
    public ResponseEntity<CancelStatusResponse> getRefundStatus(
            @Parameter(
                    description = "Booking code to check refund status",
                    required = true
            )
            @PathVariable String bookingCode
    ) {
        String uid = getTokenUid();
        return ResponseEntity.ok().body(privateRoomBookingService.getRefundStatus(uid, bookingCode));
    }

    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
