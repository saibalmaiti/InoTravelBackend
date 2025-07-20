package com.example.travelbookingbackend.hotelservice.scheduler;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.common.enums.LedgerStatus;
import com.example.travelbookingbackend.hotelservice.entity.BookingGroup;
import com.example.travelbookingbackend.hotelservice.entity.RoomBookingV2;
import com.example.travelbookingbackend.hotelservice.repo.BookingGroupRepo;
import com.example.travelbookingbackend.hotelservice.repo.RoomBookingLedgeV2rRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {
    private final BookingGroupRepo bookingGroupRepo;
    private final RoomBookingLedgeV2rRepo roomBookingLedgeV2rRepo;

    @Transactional
    public void cleanupSingleBookingGroup() {
        List<BookingGroup> staleGroups = bookingGroupRepo.findStalePendingBookings(LocalDateTime.now().minusMinutes(30));
        log.info("Cleaning up {} stale booking groups", staleGroups.size());
        for (BookingGroup group : staleGroups) {
            try {
                group.setStatus(BookingStatus.CANCELLED);
                //todo: add cancel reason and add that
                for (RoomBookingV2 booking : group.getRoomBookings()) {
                    booking.setStatus(BookingStatus.CANCELLED);
                    //no need to update cancel count for scheduled cancel

                    //update the ledger entries
                    List<LocalDate> dates = booking.getCheckIn().datesUntil(booking.getCheckOut()).toList();
                    for (LocalDate date : dates) {
                        // Remove from PENDING
                        roomBookingLedgeV2rRepo.upsertLedger(
                                booking.getRoom().getId(),
                                booking.getId(),
                                date,
                                -booking.getNumberOfRooms(),
                                LedgerStatus.PENDING.name()
                        );
                        // Add to RELEASED
                        roomBookingLedgeV2rRepo.upsertLedger(
                                booking.getRoom().getId(),
                                booking.getId(),
                                date,
                                booking.getNumberOfRooms(),
                                LedgerStatus.RELEASED.name()
                        );
                    }
                }
                bookingGroupRepo.save(group);
            } catch (Exception e) {
                log.error("Failed to clean bookingGroup {}", group.getId(), e);
            }
            //delete all zero count entries
            roomBookingLedgeV2rRepo.deleteAllZeroBookedCountEntries();
        }
    }
}
