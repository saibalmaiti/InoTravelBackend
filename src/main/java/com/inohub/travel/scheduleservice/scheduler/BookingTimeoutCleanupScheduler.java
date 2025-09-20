package com.inohub.travel.scheduleservice.scheduler;

import com.inohub.travel.scheduleservice.service.SchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingTimeoutCleanupScheduler {

    private final SchedulerService schedulerService;

    @Scheduled(fixedDelayString = "${booking.cleanup.interval:600000}")
    public void cleanup() {
        log.info("Starting hotel booking timeout cleanup");
        try {
            schedulerService.cleanupSingleBookingGroup();
        } catch (Exception e) {
            log.error("Failed to clean hotel bookings with reason: {}", e.getMessage());
        }

        log.info("Hotel clean up process complete");
    }

    @Scheduled(fixedDelayString = "${booking.cleanup.interval:600000}")
    public void cleanupCarPackageBooking() {
        log.info("Starting car package booking timeout cleanup");
        try {
            schedulerService.cleanupCarPackage();
        } catch (Exception e) {
            log.error("Failed to clean car package bookings with reason: {}", e.getMessage());
        }

        log.info("Car package clean up process complete");
    }
}
