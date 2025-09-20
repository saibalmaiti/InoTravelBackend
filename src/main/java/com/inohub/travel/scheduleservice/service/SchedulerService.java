package com.inohub.travel.scheduleservice.service;

import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarPackageBooking;
import com.inohub.travel.carservice.repo.CarPackageBookingRepo;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.enums.LedgerStatus;
import com.inohub.travel.common.enums.NotificationEventType;
import com.inohub.travel.hotelservice.entity.BookingGroup;
import com.inohub.travel.hotelservice.entity.RoomBookingV2;
import com.inohub.travel.hotelservice.repo.BookingGroupRepo;
import com.inohub.travel.hotelservice.repo.RoomBookingLedgeV2rRepo;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.partnerservice.entity.PartnerCarPackageBooking;
import com.inohub.travel.partnerservice.repository.PartnerCarPackageBookingRepo;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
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

    private final CarPackageBookingRepo carPackageBookingRepo;
    private final PartnerCarPackageBookingRepo partnerCarPackageBookingRepo;

    @Transactional
    public void cleanupSingleBookingGroup() {
        List<BookingGroup> staleGroups = bookingGroupRepo.findStalePendingBookings(LocalDateTime.now());
        log.info("Cleaning up {} stale booking groups", staleGroups.size());
        for (BookingGroup group : staleGroups) {
            try {

                for (RoomBookingV2 booking : group.getRoomBookings()) {
                    booking.setStatus(BookingStatus.EXPIRED);
                    //no need to update cancel count for scheduled cancel

                    //update the ledger entries
                    List<LocalDate> dates = booking.getCheckIn().datesUntil(booking.getCheckOut()).toList();
                    for (LocalDate date : dates) {
                        if(group.getStatus() == BookingStatus.PENDING) {
                            // Remove from PENDING or PAYMENT_AUTHORIZED based on booking group status
                            roomBookingLedgeV2rRepo.upsertLedger(
                                    booking.getRoom().getId(),
                                    booking.getId(),
                                    date,
                                    -booking.getNumberOfRooms(),
                                    LedgerStatus.PENDING.name()
                            );
                        } else {
                            roomBookingLedgeV2rRepo.upsertLedger(
                                    booking.getRoom().getId(),
                                    booking.getId(),
                                    date,
                                    -booking.getNumberOfRooms(),
                                    LedgerStatus.PAYMENT_AUTHORIZED.name()
                            );
                        }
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
                group.setStatus(BookingStatus.EXPIRED);
                bookingGroupRepo.save(group);
            } catch (Exception e) {
                log.error("Failed to clean bookingGroup {}", group.getId(), e);
            }
        }
        //delete all zero count entries
        int recordDeleteCount = roomBookingLedgeV2rRepo.deleteAllZeroBookedCountEntries();
        log.info("Deleted {} ledger entries with zero count", recordDeleteCount);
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

    //todo: notification is yet to be implemented
    public int payemntSchedular() {

        return 0;
    }

    @Transactional
    public int packageJourneyScheduler(LocalDate tomorrow) {
        List<CarPackageBooking> carPackageBookings = carPackageBookingRepo.findConfirmedByJourneyStartDate(tomorrow);
        for(CarPackageBooking carPackageBooking : carPackageBookings) {
            NotificationDTO notificationDTO = new NotificationDTO();
            User user = carPackageBooking.getUser();
            notificationDTO.setReceiverName(user.getName());
            notificationDTO.setEmail(user.getEmail());
            notificationDTO.setMobileNumber(user.getPhoneNumber());
            notificationDTO.setNotificationEventType(NotificationEventType.CAR_PACKAGE_CHECKIN_TOMORROW);
            CarPackage carPackage = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarPackage();
            PartnerCarPackageBooking partnerCarPackageBooking = carPackageBooking.getPartnerBooking();
            Map<String, Object> payload = new HashMap<>();
            payload.put("bookingId", carPackageBooking.getBookingGroupCode());
            payload.put("packageName", carPackage.getTitle());
            payload.put("destination", carPackage.getDestination().getName() + ", " + carPackage.getDestination().getState());
            payload.put("pickupLocation", carPackage.getPickupLocation());
            payload.put("driverNumber", partnerCarPackageBooking.getCar().getDriverPhoneNumber());
            payload.put("carNumber",partnerCarPackageBooking.getCar().getCarPlateNumber());
            payload.put("driverName", partnerCarPackageBooking.getCar().getDriverName());
            notificationDTO.setPayload(payload);
            notificationPublisher.publishNotification(notificationDTO);
        }
    return carPackageBookings.size();
    }

    public void cleanupCarPackage() {
        List<CarPackageBooking> staleBookings = carPackageBookingRepo.findExpiredBookings(LocalDateTime.now());
        log.info("Cleaning up {} stale car package bookings", staleBookings.size());

            for (CarPackageBooking carPackageBooking : staleBookings) {
                try {
                    if(carPackageBooking.getStatus() == BookingStatus.AWAITING_CUSTOMER_PAYMENT && carPackageBooking.getPartnerBooking()!=null) {
                        //change partner booking record status
                        PartnerCarPackageBooking partnerCarPackageBooking = carPackageBooking.getPartnerBooking();
                        partnerCarPackageBooking.setStatus(LedgerStatus.RELEASED);
                        partnerCarPackageBookingRepo.save(partnerCarPackageBooking);
                    }

                    carPackageBooking.setStatus(BookingStatus.EXPIRED);
                    carPackageBookingRepo.save(carPackageBooking);
                } catch (Exception e) {
                    log.error("Failed to clean car package {}", carPackageBooking.getId(), e);
                }
            }
    }
}
