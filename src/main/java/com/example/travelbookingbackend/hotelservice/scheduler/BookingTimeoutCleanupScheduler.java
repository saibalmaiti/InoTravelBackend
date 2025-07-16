package com.example.travelbookingbackend.hotelservice.scheduler;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.common.enums.LedgerStatus;
import com.example.travelbookingbackend.hotelservice.entity.BookingGroup;
import com.example.travelbookingbackend.hotelservice.entity.RoomBookingV2;
import com.example.travelbookingbackend.hotelservice.repo.BookingGroupRepo;
import com.example.travelbookingbackend.hotelservice.repo.RoomBookingLedgeV2rRepo;
import com.example.travelbookingbackend.hotelservice.repo.RoomBookingV2Repo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingTimeoutCleanupScheduler {

    private final SchedulerService schedulerService;
    private final BookingGroupRepo bookingGroupRepo;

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
