package com.example.travelbookingbackend.hotelanalytics.controller;

import com.example.travelbookingbackend.hotelanalytics.dto.*;
import com.example.travelbookingbackend.hotelanalytics.service.HotelAnalyticsService;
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
public class HotelAnalyticsController {

    private final HotelAnalyticsService hotelAnalyticsService;

    @GetMapping("/{hotelId}/booking-summary")
    public ResponseEntity<HotelBookingSummaryDTO> bookingSummary(@PathVariable Long hotelId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getBookingSummary(hotelId, from, to));
    }

    @GetMapping("/{hotelId}/earning-summary")
    public ResponseEntity<HotelEarningSummaryDTO> earningSummary(@PathVariable Long hotelId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getEarningSummary(hotelId, from, to));
    }

    @GetMapping("/{hotelId}/earnings-by-month")
    public ResponseEntity<List<MonthlyEarningDto>> earningsByMonth(@PathVariable Long hotelId, @RequestParam int year) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getNetEarningsByMonth(hotelId, year));
    }

    @GetMapping("/{hotelId}/recent-bookings")
    public ResponseEntity<List<RecentBookingDto>> recentBookings(@PathVariable Long hotelId, @RequestParam int days) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getRecentBookings(hotelId,days));
    }

    @GetMapping("/{hotelId}/today-checkins")
    public ResponseEntity<List<TodayCheckInDto>> getTodayCheckIns(@PathVariable Long hotelId, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        String uid = getTokenUid();
        hotelAnalyticsService.validateUser(hotelId, uid);
        return ResponseEntity.ok().body(hotelAnalyticsService.getTodayCheckIns(hotelId, date));
    }

    @GetMapping("/search/booking")
    public ResponseEntity<BookingGroupDetailsDto> searchBooking(@RequestParam String bookingCode) {
        String uid = getTokenUid();
        return ResponseEntity.ok().body(hotelAnalyticsService.searchBooking(uid, bookingCode));
    }


    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
