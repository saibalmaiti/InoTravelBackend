package com.inohub.travel.hotelanalytics.controller;

import com.inohub.travel.hotelanalytics.dto.*;
import com.inohub.travel.hotelanalytics.service.HotelAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/partner/analytics")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Hotel Analytics", description = "APIs for hotel analytics, booking summaries, and earnings reports")
public class HotelAnalyticsController {

    private final HotelAnalyticsService hotelAnalyticsService;

    @GetMapping("/{hotelId}/booking-summary")
    @Operation(
            summary = "Get booking summary for a hotel",
            description = "Retrieves booking statistics and summary for a specific hotel within a date range"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking summary retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HotelBookingSummaryDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Hotel not found",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<HotelBookingSummaryDTO> bookingSummary(
            @Parameter(
                    description = "Hotel ID",
                    required = true
            )
            @PathVariable Long hotelId,
            @Parameter(
                    description = "Start date for analysis (YYYY-MM-DD format)",
                    required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(
                    description = "End date for analysis (YYYY-MM-DD format)",
                    required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getBookingSummary(hotelId, from, to));
    }

    @GetMapping("/{hotelId}/earning-summary")
    @Operation(
            summary = "Get earnings summary for a hotel",
            description = "Retrieves earnings statistics and summary for a specific hotel within a date range"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Earnings summary retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HotelEarningSummaryDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<HotelEarningSummaryDTO> earningSummary(
            @Parameter(
                    description = "Hotel ID",
                    required = true
            )
            @PathVariable Long hotelId,
            @Parameter(
                    description = "Start date for analysis (YYYY-MM-DD format)",
                    required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(
                    description = "End date for analysis (YYYY-MM-DD format)",
                    required = true
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getEarningSummary(hotelId, from, to));
    }

    @GetMapping("/{hotelId}/earnings-by-month")
    @Operation(
            summary = "Get monthly earnings breakdown",
            description = "Retrieves monthly earnings breakdown for a specific hotel in a given year"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Monthly earnings retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = MonthlyEarningDto.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<List<MonthlyEarningDto>> earningsByMonth(
            @Parameter(
                    description = "Hotel ID",
                    required = true
            )
            @PathVariable Long hotelId,
            @Parameter(
                    description = "Year for analysis",
                    required = true
            )
            @RequestParam int year
    ) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getNetEarningsByMonth(hotelId, year));
    }

    @GetMapping("/{hotelId}/recent-bookings")
    @Operation(
            summary = "Get recent bookings",
            description = "Retrieves recent bookings for a specific hotel within the specified number of days"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Recent bookings retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = RecentBookingDto.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid parameters",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<List<RecentBookingDto>> recentBookings(
            @Parameter(
                    description = "Hotel ID",
                    required = true
            )
            @PathVariable Long hotelId,
            @Parameter(
                    description = "Number of days to look back",
                    required = true
            )
            @RequestParam int days
    ) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getRecentBookings(hotelId, days));
    }

    @GetMapping("/{hotelId}/today-checkins")
    @Operation(
            summary = "Get today's check-ins",
            description = "Retrieves check-ins for a specific hotel on a given date (defaults to today)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Today's check-ins retrieved successfully",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = TodayCheckInDto.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<List<TodayCheckInDto>> getTodayCheckIns(
            @Parameter(
                    description = "Hotel ID",
                    required = true
            )
            @PathVariable Long hotelId,
            @Parameter(
                    description = "Date for check-ins (YYYY-MM-DD format, defaults to today)"
            )
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getTodayCheckIns(hotelId, date));
    }

    @GetMapping("/search/booking")
    @Operation(
            summary = "Search booking by code",
            description = "Searches for a specific booking using the booking code"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Booking found successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = BookingGroupDetailsDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized access",
                    content = @Content(schema = @Schema(hidden = true))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Booking not found",
                    content = @Content(schema = @Schema(hidden = true))
            )
    })
    public ResponseEntity<BookingGroupDetailsDto> searchBooking(
            @Parameter(
                    description = "Booking code to search for",
                    required = true
            )
            @RequestParam String bookingCode
    ) {
        String uid = getTokenUid();
        return ResponseEntity.ok().body(hotelAnalyticsService.searchBooking(uid, bookingCode));
    }


    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
