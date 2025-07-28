package com.example.travelbookingbackend.hotelservice.scheduler;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.common.enums.LedgerStatus;
import com.example.travelbookingbackend.common.enums.NotificationEventType;
import com.example.travelbookingbackend.hotelservice.entity.BookingGroup;
import com.example.travelbookingbackend.hotelservice.entity.RoomBookingV2;
import com.example.travelbookingbackend.hotelservice.repo.BookingGroupRepo;
import com.example.travelbookingbackend.hotelservice.repo.RoomBookingLedgeV2rRepo;
import com.example.travelbookingbackend.notificationservice.dto.NotificationDTO;
import com.example.travelbookingbackend.notificationservice.pubsub.NotificationPublisher;
import com.example.travelbookingbackend.profileservice.entity.User;
import com.example.travelbookingbackend.profileservice.repository.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {
    private final BookingGroupRepo bookingGroupRepo;
    private final RoomBookingLedgeV2rRepo roomBookingLedgeV2rRepo;

    private final NotificationPublisher notificationPublisher;
    private final UserRepo userRepo;

    @Transactional
    public void cleanupSingleBookingGroup() {
        List<BookingGroup> staleGroups = bookingGroupRepo.findStalePendingBookings(LocalDateTime.now().minusMinutes(30));
        log.info("Cleaning up {} stale booking groups", staleGroups.size());
        for (BookingGroup group : staleGroups) {
            try {
                group.setStatus(BookingStatus.EXPIRED);

                for (RoomBookingV2 booking : group.getRoomBookings()) {
                    booking.setStatus(BookingStatus.EXPIRED);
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
        }
        //delete all zero count entries
        roomBookingLedgeV2rRepo.deleteAllZeroBookedCountEntries();
    }

    @Transactional
    public int checkInScheduler(LocalDate tomorrow) {
        List<BookingGroup> bookingGroups = bookingGroupRepo.findConfirmedByCheckInDate(tomorrow);
        Set<String> userIdList = bookingGroups.stream().map(BookingGroup::getUserId).collect(Collectors.toSet());
        Map<String, User> userList = userRepo.findAllById(userIdList).stream().collect(Collectors.toMap(User::getUid, Function.identity()));
        for(BookingGroup bookingGroup : bookingGroups) {
            NotificationDTO notificationDTO = new NotificationDTO();
            User user = userList.get(bookingGroup.getUserId());
            notificationDTO.setReceiverName(user.getName());
            notificationDTO.setEmail(user.getEmail());
            notificationDTO.setMobileNumber(user.getPhoneNumber());
            notificationDTO.setNotificationEventType(NotificationEventType.HOTEL_CHECKIN_TOMORROW);
            Map<String, Object> payload = new HashMap<>();
            payload.put("bookingId", bookingGroup.getBookingGroupCode());
            payload.put("hotelName", bookingGroup.getHotel().getName());
            payload.put("location", bookingGroup.getHotel().getAddress());
            payload.put("mobileNumber", bookingGroup.getHotel().getPartner().getUser().getPhoneNumber());
            notificationDTO.setPayload(payload);
            notificationPublisher.publishNotification(notificationDTO);
        }
        return bookingGroups.size();
    }
}
