package com.inohub.travel.scheduleservice.scheduler;

import com.inohub.travel.scheduleservice.service.SchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingReminderScheduler {
    private final SchedulerService schedulerService;

    @Scheduled(cron = "0 0 10 * * *", zone = "Asia/Kolkata")
    public void checkInScheduler() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        log.info("Running Check-In Reminder Scheduler for {}", tomorrow);
        int notificationCount = schedulerService.checkInScheduler(tomorrow);
        log.info("Check-In Reminder Scheduler completed. Total notifications sent: {}", notificationCount);
    }

    @Scheduled(cron = "0 0 10 * * *", zone = "Asia/Kolkata")
    public void packageJourneyScheduler() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        log.info("Running Journey Reminder Scheduler for {}", tomorrow);
        int notificationCount = schedulerService.packageJourneyScheduler(tomorrow);
        log.info("JourneyReminder Scheduler completed. Total notifications sent: {}", notificationCount);
    }

    @Scheduled(cron = "0 0 11 * * *", zone = "Asia/Kolkata")
    public void paymentReminderScheduler() {
        log.info("Running Payment Reminder Scheduler for {}", LocalDate.now());
        int notificationCount = schedulerService.payemntSchedular();
        log.info("Payment Reminder Scheduler completed. Total notifications sent: {}", notificationCount);
    }
}
