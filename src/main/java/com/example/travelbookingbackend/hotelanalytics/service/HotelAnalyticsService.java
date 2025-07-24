package com.example.travelbookingbackend.hotelanalytics.service;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.common.enums.RefundStatus;
import com.example.travelbookingbackend.common.exception.ResourceNotFoundException;
import com.example.travelbookingbackend.common.exception.UnAuthorizedAccessException;
import com.example.travelbookingbackend.hotelanalytics.dto.*;
import com.example.travelbookingbackend.hotelservice.entity.*;
import com.example.travelbookingbackend.hotelservice.repo.BookingGroupRepo;
import com.example.travelbookingbackend.hotelservice.repo.HotelRefundRepo;
import com.example.travelbookingbackend.hotelservice.repo.HotelRepo;
import com.example.travelbookingbackend.hotelservice.repo.RoomBookingV2Repo;
import com.example.travelbookingbackend.profileservice.entity.User;
import com.example.travelbookingbackend.profileservice.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelAnalyticsService {

    private final BookingGroupRepo bookingGroupRepo;
    private final HotelRepo hotelRepo;
    private final RoomBookingV2Repo roomBookingV2Repo;
    private final HotelRefundRepo hotelRefundRepo;
    private final UserRepo userRepo;

    public void validateUser(Long hotelId, String uid) {
        //basic validation
        Hotel hotel = hotelRepo.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));
        if (!hotel.getPartner().getId().equals(uid))
            throw new UnAuthorizedAccessException("Hotel does not belong to the partner");
    }

    public HotelBookingSummaryDTO getBookingSummary(Long hotelId, LocalDate from, LocalDate to) {
        Hotel hotel = hotelRepo.findById(hotelId).orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));
        Map<BookingStatus, Long> statusCounts = bookingGroupRepo
                .countBookingsGroupedByStatus(
                        hotelId,
                        List.of(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED),
                        from,
                        to
                ).stream()
                .collect(Collectors.toMap(
                        row -> (BookingStatus) row[0],
                        row -> (Long) row[1]
                ));

        long confirmedBookings = statusCounts.getOrDefault(BookingStatus.CONFIRMED, 0L) + statusCounts.getOrDefault(BookingStatus.COMPLETED, 0L);
        long cancelledBookings = statusCounts.getOrDefault(BookingStatus.CANCELLED, 0L);
        long totalBookings = confirmedBookings + cancelledBookings;
        //calculating occupancy
        double occupancyRate = 0.0;
        Long bookedRoomNights = roomBookingV2Repo.getTotalBookedRoomNightsPostgres(hotelId, from, to);
        log.debug("Total booked room nights: {}", bookedRoomNights);
        bookedRoomNights = bookedRoomNights != null ? bookedRoomNights : 0L;
        int totalRooms = hotel.getRooms().stream().mapToInt(Room::getTotalRooms).sum();
        long totalDays = ChronoUnit.DAYS.between(from, to);
        log.debug("Total rooms: {}", totalRooms);
        log.debug("Total days: {}", totalDays);
        long totalAvailableRoomNights = totalRooms * totalDays;
        log.debug("Total available room nights: {}", totalAvailableRoomNights);
        if (totalAvailableRoomNights != 0)
            occupancyRate = ((bookedRoomNights * 100.0) / totalAvailableRoomNights);

        HotelBookingSummaryDTO bookingSummaryDTO = new HotelBookingSummaryDTO();
        bookingSummaryDTO.setTotalBookings(totalBookings);
        bookingSummaryDTO.setConfirmedBookings(confirmedBookings);
        bookingSummaryDTO.setCancelledBookings(cancelledBookings);
        bookingSummaryDTO.setOccupancyRate(occupancyRate);

        return bookingSummaryDTO;
    }

    public HotelEarningSummaryDTO getEarningSummary(Long hotelId, LocalDate from, LocalDate to) {
        Map<BookingStatus, Double> earningByStatus = bookingGroupRepo.getEarningGroupByStatus(hotelId, List.of(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED), from, to)
                .stream().collect(Collectors.toMap(row -> (BookingStatus) row[0], row -> (Double) row[1]));
        double netEarnings = earningByStatus.getOrDefault(BookingStatus.CONFIRMED, 0.0) + earningByStatus.getOrDefault(BookingStatus.COMPLETED, 0.0);
        double totalRefund = earningByStatus.getOrDefault(BookingStatus.CANCELLED, 0.0);
        double totalIncome = netEarnings + totalRefund;
        Double result = hotelRefundRepo.sumRefundByStatusHotelIdInRange(hotelId, RefundStatus.COMPLETED, from, to);
        double processedRefund = result != null ? result : 0.0;
        return new HotelEarningSummaryDTO(totalIncome, totalRefund, processedRefund, netEarnings);
    }

    public List<MonthlyEarningDto> getNetEarningsByMonth(Long hotelId, int year) {
        Map<Integer, Double> incomeMap = new HashMap<>();
        for (Object[] row : bookingGroupRepo.getMonthlyBookingIncome(hotelId, year)) {
            int month = ((Number) row[0]).intValue();
            double income = ((Number) row[1]).longValue();
            incomeMap.put(month, income);
        }

        Map<Integer, Double> refundMap = new HashMap<>();
        for (Object[] row : hotelRefundRepo.getMonthlyRefunds(hotelId, year)) {
            int month = ((Number) row[0]).intValue();
            double refund = ((Number) row[1]).longValue();
            refundMap.put(month, refund);
        }

        List<MonthlyEarningDto> result = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            double income = incomeMap.getOrDefault(month, 0.0);
            double refund = refundMap.getOrDefault(month, 0.0);
            double net = income - refund;
            result.add(new MonthlyEarningDto(month, net, refund));
        }

        return result;
    }

    public List<RecentBookingDto> getRecentBookings(Long hotelId, int days) {
        if (days <= 0 || days > 31)
            throw new IllegalArgumentException("Invalid day range");
        LocalDateTime from = LocalDate.now().minusDays(days).atStartOfDay();

        List<BookingGroup> groups = bookingGroupRepo.findRecentBookingsByHotelSince(hotelId, from);
        Set<String> userIds = groups.stream().map(BookingGroup::getUserId).collect(Collectors.toSet());
        Map<String, User> users = userRepo.findAllById(userIds).stream().collect(Collectors.toMap(User::getUid, Function.identity()));

        return groups.stream().map(bg -> {
            LocalDate checkIn = bg.getRoomBookings().stream()
                    .map(RoomBookingV2::getCheckIn)
                    .min(LocalDate::compareTo)
                    .orElse(null);

            LocalDate checkOut = bg.getRoomBookings().stream()
                    .map(RoomBookingV2::getCheckOut)
                    .max(LocalDate::compareTo)
                    .orElse(null);

            int totalRooms = bg.getRoomBookings().stream()
                    .mapToInt(RoomBookingV2::getNumberOfRooms)
                    .sum();
            User user = users.get(bg.getUserId());

            return new RecentBookingDto(
                    bg.getBookingGroupCode(),
                    user != null ? user.getName() : "",
                    user != null ? user.getPhoneNumber() : "",
                    user != null ? user.getEmail() : "",
                    checkIn,
                    checkOut,
                    totalRooms,
                    bg.getTotalPrice(),
                    bg.getStatus()
            );
        }).collect(Collectors.toList());
    }

    public List<TodayCheckInDto> getTodayCheckIns(Long hotelId, LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date != null)
            today = date;
        List<RoomBookingV2> roomBookings = roomBookingV2Repo.findTodayCheckInsByHotel(hotelId, today);

        Set<String> userIds = roomBookings.stream()
                .map(rb -> rb.getBookingGroup().getUserId())
                .collect(Collectors.toSet());

        Map<String, User> users = userRepo.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getUid, Function.identity()));

        Map<String, List<RoomBookingV2>> groupedByBooking = roomBookings.stream()
                .collect(Collectors.groupingBy(rb -> rb.getBookingGroup().getBookingGroupCode()));
        return groupedByBooking.entrySet().stream().map(entry -> {
            String bookingGroupCode = entry.getKey();
            List<RoomBookingV2> groupBookings = entry.getValue();
            BookingGroup bg = groupBookings.get(0).getBookingGroup();
            User user = users.get(bg.getUserId());

            Map<String, Integer> roomSummary = groupBookings.stream()
                    .collect(Collectors.toMap(
                            rb -> rb.getRoom().getName(),
                            RoomBookingV2::getNumberOfRooms
                    ));

            LocalDate checkIn = groupBookings.stream()
                    .map(RoomBookingV2::getCheckIn)
                    .min(LocalDate::compareTo)
                    .orElse(null);

            LocalDate checkOut = groupBookings.stream()
                    .map(RoomBookingV2::getCheckOut)
                    .max(LocalDate::compareTo)
                    .orElse(null);

            return new TodayCheckInDto(
                    bookingGroupCode,
                    user != null ? user.getName() : "",
                    user != null ? user.getPhoneNumber() : "",
                    user != null ? user.getEmail() : "",
                    checkIn,
                    checkOut,
                    roomSummary
            );
        }).collect(Collectors.toList());

    }


    public BookingGroupDetailsDto searchBooking(String uid, String bookingCode) {
        BookingGroup bookingGroup = bookingGroupRepo.findByBookingGroupCode(bookingCode).orElseThrow(() -> new ResourceNotFoundException("Invalid booking code"));
        Hotel hotel = bookingGroup.getHotel();
        if(hotel==null || !hotel.getPartner().getId().equals(uid))
            throw new UnAuthorizedAccessException("This booking is not under any of your hotel");
        List<RoomBookingV2> roomBookingV2List = bookingGroup.getRoomBookings();
        User user = userRepo.findById(bookingGroup.getUserId()).orElse(null);
        HotelRefund hotelRefund = hotelRefundRepo.findByBookingGroupCode(bookingCode).orElse(null);

        BookingGroupDetailsDto bookingGroupDetailsDto = new BookingGroupDetailsDto();
        bookingGroupDetailsDto.setBookingGroupCode(bookingGroup.getBookingGroupCode());
        bookingGroupDetailsDto.setStatus(bookingGroup.getStatus());
        bookingGroupDetailsDto.setTotalAmount(bookingGroup.getTotalPrice());
        bookingGroupDetailsDto.setCreatedAt(bookingGroup.getCreatedAt());
        bookingGroupDetailsDto.setHotelName(hotel.getName());
        bookingGroupDetailsDto.setCheckinDate(roomBookingV2List.get(0).getCheckIn());
        bookingGroupDetailsDto.setCheckoutDate(roomBookingV2List.get(0).getCheckOut());
        bookingGroupDetailsDto.setNumberOfGuests(roomBookingV2List.get(0).getNumberOfGuests());
        bookingGroupDetailsDto.setPaymentId(bookingGroup.getRazorpayPaymentId());
        Map<String, Integer> roomType = roomBookingV2List.stream().collect(Collectors.toMap((roomBooking)->roomBooking.getRoom().getName(), RoomBookingV2::getNumberOfRooms));
        bookingGroupDetailsDto.setRoomTypes(roomType);
        if(user!=null) {
            bookingGroupDetailsDto.setCustomerName(user.getName());
            bookingGroupDetailsDto.setCustomerPhone(user.getPhoneNumber());
            bookingGroupDetailsDto.setCustomerEmail(user.getEmail());
        }
        if(hotelRefund!=null) {
            bookingGroupDetailsDto.setRefundAmount(hotelRefund.getRefundAmount());
            bookingGroupDetailsDto.setRefundStatus(hotelRefund.getStatus());
            bookingGroupDetailsDto.setRefundId(hotelRefund.getRazorpayRefundId());
        }
        return bookingGroupDetailsDto;
    }
}
