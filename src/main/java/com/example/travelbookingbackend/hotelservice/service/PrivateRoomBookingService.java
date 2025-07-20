package com.example.travelbookingbackend.hotelservice.service;

import com.example.travelbookingbackend.common.dto.PaginatedResponse;
import com.example.travelbookingbackend.common.dto.PaymentConfirmationRequest;
import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.common.enums.LedgerStatus;
import com.example.travelbookingbackend.common.exception.*;
import com.example.travelbookingbackend.common.util.RazorpayUtil;
import com.example.travelbookingbackend.hotelservice.dto.*;
import com.example.travelbookingbackend.hotelservice.entity.*;
import com.example.travelbookingbackend.hotelservice.mapper.BookingMapper;
import com.example.travelbookingbackend.hotelservice.repo.*;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrivateRoomBookingService {
    private final RoomRepo roomRepo;
    private final HotelRepo hotelRepo;
    private final RoomBookingRepo roomBookingRepo;
    private final RoomBookingLedgerRepo roomBookingLedgerRepo;
    private final BookingGroupRepo bookingGroupRepo;
    private final RoomBookingV2Repo roomBookingV2Repo;
    private final RoomBookingLedgeV2rRepo roomBookingLedgeV2rRepo;
    private final BookingMapper bookingMapper;
    private final RazorpayUtil razorpayUtil;

    @Transactional
    public BookingResponseDTO bookRoom(CreateBookingRequest request, String uid, Long hotelId) {
        try {
            //Room id validation
            Room room = roomRepo.findById(request.getRoomId()).orElseThrow(
                    () -> new ResourceNotFoundException("Room not found"));
            //hotel id validation
            Hotel hotel = room.getHotel();
            if (hotel == null)
                throw new InvalidRequestException("Hotel not found");
            if (!hotel.getId().equals(hotelId))
                throw new InvalidRequestException("Room Does not belong to hotel");

            LocalDate checkIn = request.getCheckInDate();
            LocalDate checkOut = request.getCheckOutDate();
            int numRooms = request.getNumberOfRooms();
            //date validation
            if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now()) || checkIn.isEqual(checkOut)) {
                throw new InvalidRequestException("Invalid check-in or check-out dates");
            }
            // Check room availability for each date in range
            List<LocalDate> dates = checkIn.datesUntil(checkOut).toList();
            for (LocalDate date : dates) {
                int bookedCount = roomBookingLedgerRepo.getTotalBookedCountByRoomIdAndDateAndStatusIn(
                        room.getId(), date, List.of(LedgerStatus.PENDING, LedgerStatus.CONFIRMED)
                );
                if (bookedCount + numRooms > room.getTotalRooms()) {
                    throw new RoomUnavailableException("Only " + (room.getTotalRooms() - bookedCount) + " Room available for date: " + date);
                }
            }
            log.info("Room with id {} is available for the dates checkin:{} - checkout:{}", room.getId(), checkIn, checkOut);

            // Calculate price
            long numNights = ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalAmount = room.getPricePerNight()
                    .multiply(BigDecimal.valueOf(numRooms))
                    .multiply(BigDecimal.valueOf(numNights)).doubleValue();
            //generate a booking id
            String bookingCode = generateBookingId();

            //Razorpay order creation
            Order razorpayOrder = razorpayUtil.createOrder((int) (totalAmount*100), "INR", bookingCode);

            //create a room booking
            RoomBooking roomBooking = bookingMapper.toEntity(request);
            roomBooking.setUserId(uid);
            roomBooking.setRoom(room);
            roomBooking.setStatus(BookingStatus.PENDING);
            roomBooking.setTotalPrice(totalAmount);
            roomBooking.setBookingCode(bookingCode);
            roomBooking.setRazorpayOrderId(razorpayOrder.get("id"));
            RoomBooking createdBooking = roomBookingRepo.save(roomBooking);
            log.info("Booking created: {}", createdBooking.getBookingCode());

            // Create ledger entries
            int count = 0;
            for (LocalDate date : dates) {
                roomBookingLedgerRepo.upsertLedger(room.getId(), roomBooking.getId(), date, numRooms, LedgerStatus.PENDING.name());
                count++;
            }
            log.info(" {} : Ledger entries created", count);

            return bookingMapper.toDto(createdBooking);
        } catch (ResourceNotFoundException | RoomUnavailableException | InvalidRequestException e) {
            log.error("Booking failed: {}", e.getMessage());
            throw e;
        } catch (DataIntegrityViolationException e) {
            log.error("Ledger constraint violation or duplicate insert: {}", e.getMessage(), e);
            throw new RoomUnavailableException("Selected rooms are no longer available. Please try again.");
        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during booking", e);
            throw new BookingProcessingException("An error occurred while processing your booking. Please try again.");
        }
    }

    @Transactional
    public BookingGroupResponseDTO bookRoomGroup(CreateBookingGroupRequest request, String uid, Long hotelId) {
        try {
            List<CreateBookingRequest> roomRequests = request.getRoomBookings();
            // STEP 1: Extract common check-in and check-out dates
            LocalDate checkIn = roomRequests.get(0).getCheckInDate();
            LocalDate checkOut = roomRequests.get(0).getCheckOutDate();
            if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now()) || checkIn.isEqual(checkOut)) {
                throw new InvalidRequestException("Invalid check-in or check-out dates");
            }
            List<LocalDate> dates = checkIn.datesUntil(checkOut).toList();

            // STEP 2: Collect room IDs and fetch all rooms
            Set<Long> roomIds = roomRequests.stream()
                    .map(CreateBookingRequest::getRoomId)
                    .collect(Collectors.toSet());

            Map<Long, Room> roomMap = roomRepo.findAllById(roomIds).stream()
                    .collect(Collectors.toMap(Room::getId, Function.identity()));

            // STEP 3: Validate each room
            for (CreateBookingRequest r : roomRequests) {
                Room room = roomMap.get(r.getRoomId());
                if (room == null) {
                    throw new ResourceNotFoundException("Room not found with ID: " + r.getRoomId());
                }
                if (!room.getHotel().getId().equals(hotelId)) {
                    throw new InvalidRequestException("Room " + r.getRoomId() + " does not belong to the given hotel");
                }
            }

            //4. Preload booked count in bulk
            List<Object[]> bookedData = roomBookingLedgeV2rRepo.getBookedCountsGroupedByRoomAndDate(
                    new ArrayList<>(roomIds), dates, List.of(LedgerStatus.PENDING, LedgerStatus.CONFIRMED)
            );
            Map<String, Integer> roomDateCountMap = new HashMap<>();
            for (Object[] row : bookedData) {
                Long roomId = (Long) row[0];
                LocalDate date = (LocalDate) row[1];
                Long count = (Long) row[2];
                roomDateCountMap.put(roomId + "_" + date, count.intValue());
            }
            for (CreateBookingRequest r : roomRequests) {
                Room room = roomMap.get(r.getRoomId());
                for (LocalDate date : dates) {
                    String key = room.getId() + "_" + date;
                    int alreadyBooked = roomDateCountMap.getOrDefault(key, 0);
                    if (alreadyBooked + r.getNumberOfRooms() > room.getTotalRooms()) {
                        throw new RoomUnavailableException("Only " + (room.getTotalRooms() - alreadyBooked) +
                                " rooms available for Room ID " + room.getId() + " on " + date);
                    }
                }
            }

            // 5.Calculate total price
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalPrice = 0.0;
            for (CreateBookingRequest r : roomRequests) {
                Room room = roomMap.get(r.getRoomId());
                BigDecimal price = room.getPricePerNight()
                        .multiply(BigDecimal.valueOf(r.getNumberOfRooms()))
                        .multiply(BigDecimal.valueOf(nights));
                totalPrice += price.doubleValue();
            }

            //6. Razorpay order creation
            String bookingGroupCode = generateBookingGroupCode();
            Order razorpayOrder = razorpayUtil.createOrder((int) (totalPrice*100), "INR", bookingGroupCode);

            // 7. Create BookingGroup
            BookingGroup group = new BookingGroup();
            group.setBookingGroupCode(bookingGroupCode);
            group.setUserId(uid);
            group.setTotalPrice(totalPrice);
            group.setStatus(BookingStatus.PENDING);
            group.setRazorpayOrderId(razorpayOrder.get("id"));
            BookingGroup savedGroup = bookingGroupRepo.save(group);

            // 8.Create RoomBookings
            List<RoomBookingV2> roomBookings = new ArrayList<>();
            for (CreateBookingRequest r : roomRequests) {
                Room room = roomMap.get(r.getRoomId());
                RoomBookingV2 rb = new RoomBookingV2();
                rb.setBookingCode(generateBookingId());
                rb.setRoom(room);
                rb.setBookingGroup(savedGroup);
                rb.setCheckIn(checkIn);
                rb.setCheckOut(checkOut);
                rb.setNumberOfRooms(r.getNumberOfRooms());
                rb.setNumberOfGuests(r.getNumberOfGuests());
                rb.setUid(uid);
                rb.setStatus(BookingStatus.PENDING);
                rb.setTotalPrice(room.getPricePerNight()
                        .multiply(BigDecimal.valueOf(r.getNumberOfRooms()))
                        .multiply(BigDecimal.valueOf(nights)).doubleValue());
                roomBookings.add(rb);
            }
            roomBookingV2Repo.saveAll(roomBookings);

            // 9. Create ledger entries
            int count = 0;
            for (RoomBookingV2 rb : roomBookings) {
                for (LocalDate date : dates) {
                    roomBookingLedgeV2rRepo.upsertLedger(
                            rb.getRoom().getId(),
                            rb.getId(),
                            date,
                            rb.getNumberOfRooms(),
                            LedgerStatus.PENDING.name()
                    );
                    count++;
                }
            }
            log.info(" {} : Ledger entries created", count);
            BookingGroupResponseDTO bookingGroupResponseDTO = new BookingGroupResponseDTO();
            bookingGroupResponseDTO.setBookingGroupCode(savedGroup.getBookingGroupCode());
            bookingGroupResponseDTO.setStatus(savedGroup.getStatus().name());
            bookingGroupResponseDTO.setTotalAmount(savedGroup.getTotalPrice());
            bookingGroupResponseDTO.setRazorpayOrderId(savedGroup.getRazorpayOrderId());
            bookingGroupResponseDTO.setRoomBookings(roomIds.stream().toList());
            return bookingGroupResponseDTO;
        } catch (ResourceNotFoundException | RoomUnavailableException | InvalidRequestException e) {
            log.error("Booking failed: {}", e.getMessage());
            throw e;
        } catch (DataIntegrityViolationException e) {
            log.error("Ledger constraint violation or duplicate insert: {}", e.getMessage(), e);
            throw new RoomUnavailableException("Selected rooms are no longer available. Please try again.");
        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during booking", e);
            throw new BookingProcessingException("An error occurred while processing your booking. Please try again.");
        }
    }

    private String generateBookingId() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
        String randomPart = RandomStringUtils.randomAlphanumeric(6).toUpperCase();
        return "RBK-" + date + "-" + randomPart;
    }
    private String generateBookingGroupCode() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
        String randomPart = RandomStringUtils.randomAlphanumeric(6).toUpperCase();
        return "HBG-" + date + "-" + randomPart;
    }

    @Transactional
    public LocalDateTime confirmHotelPayment(PaymentConfirmationRequest request, String uid) {
        try {
            // 1. Find BookingGroup by razorpayOrderId
            BookingGroup bookingGroup = bookingGroupRepo.findByRazorpayOrderId(request.getRazorpayOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Booking group not found"));

            // 2. Ownership check
            if (!bookingGroup.getUserId().equals(uid)) {
                throw new UnAuthorizedAccessException("Order does not belong to the user");
            }

            // 3. Check if already confirmed by webhook(TOBE implemented)
            if (bookingGroup.getStatus() != BookingStatus.PENDING) {
                log.info("Booking group already confirmed by webhook");
                throw new PaymentAlreadyProcessedException("Booking group already confirmed by webhook");
            }

            //todo: confirm PaymentId using razorpaysdk
            boolean validSignature = razorpayUtil.validatePayment(
                    request.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    request.getRazorpaySignature()
            );
            if (!validSignature) {
                throw new InvalidRequestException("Payment signature is invalid. Possible fraud attempt.");
            }

            // 4. Update booking group and room booking status
            LocalDateTime paidAt = LocalDateTime.now();
            bookingGroup.setStatus(BookingStatus.CONFIRMED);
            bookingGroup.setPaidAt(paidAt);
            bookingGroup.setRazorpayPaymentId(request.getRazorpayPaymentId());
            bookingGroup.getRoomBookings().forEach(rb -> rb.setStatus(BookingStatus.CONFIRMED));
            List<RoomBookingV2> roomBookingList = bookingGroup.getRoomBookings();
            log.info("Confirmed booking group {} with {} room bookings", bookingGroup.getBookingGroupCode(), roomBookingList.size());

            //5. Update booking ledger
            for(RoomBookingV2 roomBooking : roomBookingList) {
                List<LocalDate> dates = roomBooking.getCheckIn().datesUntil(roomBooking.getCheckOut()).toList();
                for (LocalDate date : dates) {
                    //reduce for pending status
                    roomBookingLedgeV2rRepo.upsertLedger(
                            roomBooking.getRoom().getId(),
                            roomBooking.getId(),
                            date,
                            -roomBooking.getNumberOfRooms(),
                            LedgerStatus.PENDING.name()
                    );
                    //increase for confirm status
                    roomBookingLedgeV2rRepo.upsertLedger(
                            roomBooking.getRoom().getId(),
                            roomBooking.getId(),
                            date,
                            roomBooking.getNumberOfRooms(),
                            LedgerStatus.CONFIRMED.name()
                    );
                }
            }
            bookingGroupRepo.save(bookingGroup);
            return paidAt;
        } catch (ResourceNotFoundException | UnAuthorizedAccessException | InvalidRequestException e) {
            log.error("Payment confirmation failed: {}", e.getMessage());
            throw e;
        } catch (RazorpayException e) {
            log.error("Razorpay payment validation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (PaymentAlreadyProcessedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during confirming payment of id {} with issue {}",request.getRazorpayOrderId(), e.getMessage());
            throw new BookingProcessingException("An error occurred while confirming your booking payment. Please try again.");
        }
    }

    public PaginatedResponse<CombinedBookingResponseDTO> getAllBookingsOfUser(String uid, int page, int size, BookingStatus status) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<BookingGroup> bookingGroupPage;
        if (status != null) {
            bookingGroupPage = bookingGroupRepo.findByUserIdAndStatus(uid, status, pageable);
        } else {
            bookingGroupPage = bookingGroupRepo.findByUserId(uid, pageable);
        }
        if(bookingGroupPage.isEmpty())
            throw new ResourceNotFoundException("No booking found under user");
        List<CombinedBookingResponseDTO> content = bookingGroupPage.getContent().stream()
                .map(bookingMapper::toCombinedBookingResponseDTOWithDetails)
                .toList();
        PaginatedResponse<CombinedBookingResponseDTO> response = new PaginatedResponse<>();
        response.setContent(content);
        response.setPageNumber(page);
        response.setPageSize(size);
        response.setTotalElements(bookingGroupPage.getTotalElements());
        response.setTotalPages(bookingGroupPage.getTotalPages());
        response.setLast(bookingGroupPage.isLast());
        return response;
    }
}
