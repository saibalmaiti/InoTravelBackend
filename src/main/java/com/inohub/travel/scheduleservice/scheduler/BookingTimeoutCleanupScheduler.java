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
        log.info("Starting booking timeout cleanup");
        try {
            schedulerService.cleanupSingleBookingGroup();
        } catch (Exception e) {
            log.error("Failed to clean with reason: {}", e.getMessage());
        }

        log.info("Clean up process complete");
    }
}
