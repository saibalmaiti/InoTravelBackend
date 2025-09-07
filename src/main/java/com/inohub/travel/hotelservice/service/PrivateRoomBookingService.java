package com.inohub.travel.hotelservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.dto.PaymentConfirmationRequest;
import com.inohub.travel.common.enums.*;
import com.inohub.travel.common.exception.*;
import com.inohub.travel.common.util.RazorpayUtil;
import com.inohub.travel.hotelservice.dto.*;
import com.inohub.travel.hotelservice.entity.*;
import com.inohub.travel.hotelservice.mapper.BookingMapper;
import com.inohub.travel.hotelservice.repo.*;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.awt.print.Book;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static com.inohub.travel.common.constants.AppConstants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrivateRoomBookingService {
    private final RoomRepo roomRepo;
    private final HotelRepo hotelRepo;
    private final BookingGroupRepo bookingGroupRepo;
    private final RoomBookingV2Repo roomBookingV2Repo;
    private final RoomBookingLedgeV2rRepo roomBookingLedgeV2rRepo;
    private final BookingCancellationLogRepo bookingCancellationLogRepo;
    private final HotelRefundRepo hotelRefundRepo;
    private final HotelBookingPaymentRepo hotelBookingPaymentRepo;
    private final BookingMapper bookingMapper;
    private final RazorpayUtil razorpayUtil;
    private final UserRepo userRepo;

    private final ObjectMapper mapper;
    private final NotificationPublisher notificationPublisher;


    @Transactional
    public BookingGroupResponseDTO bookRoomGroup(CreateBookingGroupRequest request, String uid, Long hotelId) {
        try {
            Hotel hotel = hotelRepo.findById(hotelId).orElseThrow(()-> new ResourceNotFoundException("Hotel not found"));
            List<CreateBookingRequest> roomRequests = request.getRoomBookings();
            // STEP 1: Extract common check-in and check-out dates
            LocalDate checkIn = roomRequests.get(0).getCheckInDate();
            LocalDate checkOut = roomRequests.get(0).getCheckOutDate();
            if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now()) || checkIn.isEqual(checkOut)) {
                throw new InvalidRequestException("Invalid check-in or check-out dates");
            }
            List<LocalDate> dates = checkIn.datesUntil(checkOut).toList();

            // STEP 2: Collect room IDs and fetch all rooms
            Set<Long> roomIds = roomRequests.stream().map(CreateBookingRequest::getRoomId).collect(Collectors.toSet());

            Map<Long, Room> roomMap = roomRepo.findAllById(roomIds).stream().collect(Collectors.toMap(Room::getId, Function.identity()));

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
            List<Object[]> bookedData = roomBookingLedgeV2rRepo.getBookedCountsGroupedByRoomAndDate(new ArrayList<>(roomIds), dates, List.of(LedgerStatus.PENDING, LedgerStatus.CONFIRMED, LedgerStatus.PAYMENT_AUTHORIZED));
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
                        throw new RoomUnavailableException("Only " + (room.getTotalRooms() - alreadyBooked) + " rooms available for Room ID " + room.getId() + " on " + date);
                    }
                }
            }

            // 5.Calculate total price
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalPrice = 0.0;
            for (CreateBookingRequest r : roomRequests) {
                Room room = roomMap.get(r.getRoomId());
                BigDecimal price = room.getPricePerNight().multiply(BigDecimal.valueOf(r.getNumberOfRooms())).multiply(BigDecimal.valueOf(nights));
                totalPrice += price.doubleValue();
            }

            //6. Razorpay order creation
            String bookingGroupCode = generateBookingGroupCode();
            //create order of initial payment with max of 10% or 499.0
            double initialPayment = Math.max((totalPrice * COMMISSION_PERCENTAGE), DEFAULT_INITIAL_HOTEL_PAYMENT);
            Order razorpayOrder = razorpayUtil.createOrder((int) (initialPayment * 100), "INR", bookingGroupCode, "HOTEL", PaymentType.TOKEN);

            // 7. Create BookingGroup
            BookingGroup group = new BookingGroup();
            group.setBookingGroupCode(bookingGroupCode);
            group.setUserId(uid);
            group.setTotalPrice(totalPrice);
            group.setStatus(BookingStatus.PENDING);
            group.setHotel(hotel);
            // create token payment entry
            HotelBookingPayment hotelBookingPayment = new HotelBookingPayment();
            hotelBookingPayment.setAmount(initialPayment);
            hotelBookingPayment.setPaymentType(PaymentType.TOKEN);
            hotelBookingPayment.setRazorpayOrderId(razorpayOrder.get("id"));
            hotelBookingPayment.setStatus(PaymentStatus.PENDING);
            hotelBookingPayment.setBookingGroup(group);
            group.setExpiryAt(LocalDateTime.now().plus(INTIAL_BOOKING_EXPIRY_DURATION));
            BookingGroup savedGroup = bookingGroupRepo.save(group);
            hotelBookingPaymentRepo.save(hotelBookingPayment);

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
                rb.setTotalPrice(room.getPricePerNight().multiply(BigDecimal.valueOf(r.getNumberOfRooms())).multiply(BigDecimal.valueOf(nights)).doubleValue());
                roomBookings.add(rb);
            }
            roomBookingV2Repo.saveAll(roomBookings);

            // 9. Create ledger entries
            int count = 0;
            for (RoomBookingV2 rb : roomBookings) {
                for (LocalDate date : dates) {
                    roomBookingLedgeV2rRepo.upsertLedger(rb.getRoom().getId(), rb.getId(), date, rb.getNumberOfRooms(), LedgerStatus.PENDING.name());
                    count++;
                }
            }
            log.info(" {} : Ledger entries created", count);
            BookingGroupResponseDTO bookingGroupResponseDTO = new BookingGroupResponseDTO();
            bookingGroupResponseDTO.setBookingGroupCode(savedGroup.getBookingGroupCode());
            bookingGroupResponseDTO.setStatus(savedGroup.getStatus().name());
            bookingGroupResponseDTO.setTotalAmount(savedGroup.getTotalPrice());
            bookingGroupResponseDTO.setRazorpayOrderId(razorpayOrder.get("id"));
            bookingGroupResponseDTO.setInitialAmount(initialPayment);
            bookingGroupResponseDTO.setCreatedAt(savedGroup.getCreatedAt());
            return bookingGroupResponseDTO;
        } catch (ResourceNotFoundException | RoomUnavailableException | InvalidRequestException e) {
            log.error("Booking failed: {}", e.getMessage());
            throw e;
        } catch (DataIntegrityViolationException e) {
            log.error("Ledger constraint violation or duplicate insert: {}", e.getMessage(), e);
            throw new RoomUnavailableException("Selected rooms are no longer available. Please try again.");
        }
        catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        }
            catch (Exception e) {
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
    public LocalDateTime confirmHotelPaymentFromClient(PaymentConfirmationRequest request, String uid) {
        try {
            // 1. Find BookingGroup by razorpayOrderId
            HotelBookingPayment hotelBookingPayment = hotelBookingPaymentRepo.findByRazorpayOrderId(request.getRazorpayOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Payment Record not found with the order id"));

            BookingGroup bookingGroup = hotelBookingPayment.getBookingGroup();
            // 2. Ownership check not req
//            if (!bookingGroup.getUserId().equals(uid)) {
//                throw new UnAuthorizedAccessException("Order does not belong to the user");
//            }
            // 3. Check if already confirmed by webhook
            if (bookingGroup.getStatus() != BookingStatus.PENDING && bookingGroup.getStatus() != BookingStatus.AWAITING_CUSTOMER_PAYMENT) {
                log.info("Booking group already confirmed by webhook");
                return hotelBookingPayment.getPaidAt();
            }
            boolean validSignature = razorpayUtil.validatePayment(request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());
            if (!validSignature) {
                throw new InvalidRequestException("Payment signature is invalid. Possible fraud attempt.");
            }

            return confirmBookingGroupPayment(bookingGroup, hotelBookingPayment, request.getRazorpayPaymentId(), "CLIENT");

        } catch (ResourceNotFoundException | UnAuthorizedAccessException | InvalidRequestException e) {
            log.error("Payment confirmation failed: {}", e.getMessage());
            throw e;
        } catch (RazorpayException e) {
            log.error("Razorpay payment validation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (PaymentAlreadyProcessedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during confirming payment of id {} with issue {}", request.getRazorpayOrderId(), e.getMessage());
            throw new BookingProcessingException("An error occurred while confirming your booking payment. Please try again.");
        }
    }

    @Transactional
    public void confirmHotelPaymentFromWebhook(String razorpayOrderId, String razorpayPaymentId) {
        try {
            HotelBookingPayment hotelBookingPayment = hotelBookingPaymentRepo.findByRazorpayOrderId(razorpayOrderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Payment Record not found with the order id"));

            BookingGroup bookingGroup = hotelBookingPayment.getBookingGroup();

            if (bookingGroup.getStatus() != BookingStatus.PENDING && bookingGroup.getStatus() != BookingStatus.AWAITING_CUSTOMER_PAYMENT) {
                log.info("Booking group payment already confirmed, skipping webhook.");
                return;
            }

            confirmBookingGroupPayment(bookingGroup, hotelBookingPayment, razorpayPaymentId, "WEBHOOK");
        } catch (Exception e) {
            log.error("Error during webhook payment confirmation for order {}: {}", razorpayOrderId, e.getMessage());
            throw new BookingProcessingException("Webhook processing failed. Manual reconciliation may be needed.");
        }
    }

    private LocalDateTime confirmBookingGroupPayment(BookingGroup bookingGroup, HotelBookingPayment hotelBookingPayment, String razorpayPaymentId, String source) {
        LocalDateTime paidAt = LocalDateTime.now();
        Hotel hotel = bookingGroup.getHotel();
        User partnerUser = null;
        if(hotel.getPhone() == null)
            partnerUser = hotel.getPartner().getUser();
        //
        if(BookingStatus.PENDING.equals(bookingGroup.getStatus()) && PaymentType.TOKEN.equals(hotelBookingPayment.getPaymentType())) {
            bookingGroup.setStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
            bookingGroup.getRoomBookings().forEach(rb -> rb.setStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION));
            hotelBookingPayment.setRazorpayPaymentId(razorpayPaymentId);
            hotelBookingPayment.setPaidAt(paidAt);
            hotelBookingPayment.setStatus(PaymentStatus.SUCCESS);
            List<RoomBookingV2> roomBookingList = bookingGroup.getRoomBookings();
            for (RoomBookingV2 roomBooking : roomBookingList) {
                List<LocalDate> dates = roomBooking.getCheckIn().datesUntil(roomBooking.getCheckOut()).toList();
                for (LocalDate date : dates) {
                    //reduce for pending status
                    roomBookingLedgeV2rRepo.upsertLedger(roomBooking.getRoom().getId(), roomBooking.getId(), date, -roomBooking.getNumberOfRooms(), LedgerStatus.PENDING.name());
                    //increase for confirm status
                    roomBookingLedgeV2rRepo.upsertLedger(roomBooking.getRoom().getId(), roomBooking.getId(), date, roomBooking.getNumberOfRooms(), LedgerStatus.PAYMENT_AUTHORIZED.name());
                }
            }
            hotelBookingPaymentRepo.save(hotelBookingPayment);
            bookingGroupRepo.save(bookingGroup);
            sendHotelBookingNotification(bookingGroup, hotel, partnerUser,NotificationEventType.HOTEL_BOOKING_TOKEN_PAID, hotelBookingPayment.getAmount());
            log.info("Token payment confirmation for hotel booking from {} for group {} with {} rooms", source, bookingGroup.getBookingGroupCode(), bookingGroup.getRoomBookings().size());
            return paidAt;
        } else if(BookingStatus.AWAITING_CUSTOMER_PAYMENT.equals(bookingGroup.getStatus()) && PaymentType.FINAL.equals(hotelBookingPayment.getPaymentType())) {
            //
            bookingGroup.setStatus(BookingStatus.CONFIRMED);
            bookingGroup.getRoomBookings().forEach(rb -> rb.setStatus(BookingStatus.CONFIRMED));
            hotelBookingPayment.setRazorpayPaymentId(razorpayPaymentId);
            hotelBookingPayment.setPaidAt(paidAt);
            hotelBookingPayment.setStatus(PaymentStatus.SUCCESS);
            List<RoomBookingV2> roomBookingList = bookingGroup.getRoomBookings();
            for (RoomBookingV2 roomBooking : roomBookingList) {
                List<LocalDate> dates = roomBooking.getCheckIn().datesUntil(roomBooking.getCheckOut()).toList();
                for (LocalDate date : dates) {
                    //reduce for pending status
                    roomBookingLedgeV2rRepo.upsertLedger(roomBooking.getRoom().getId(), roomBooking.getId(), date, -roomBooking.getNumberOfRooms(), LedgerStatus.PAYMENT_AUTHORIZED.name());
                    //increase for confirm status
                    roomBookingLedgeV2rRepo.upsertLedger(roomBooking.getRoom().getId(), roomBooking.getId(), date, roomBooking.getNumberOfRooms(), LedgerStatus.CONFIRMED.name());
                }
            }
            hotelBookingPaymentRepo.save(hotelBookingPayment);
            bookingGroupRepo.save(bookingGroup);
            sendHotelBookingNotification(bookingGroup, hotel, partnerUser, NotificationEventType.HOTEL_BOOKING_CONFIRMED, hotelBookingPayment.getAmount());
            log.info("Final payment confirmation for hotel booking from {} for group {} with {} rooms", source, bookingGroup.getBookingGroupCode(), bookingGroup.getRoomBookings().size());
            return paidAt;
        }
        else
            throw new IllegalStateException("Bookings are or payment types are not in supported status");
    }
    private void sendHotelBookingNotification(BookingGroup bookingGroup, Hotel hotel, User partnerUser, NotificationEventType notificationEventType, Double paidPrice) {
        User customerUser = userRepo.findById(bookingGroup.getUserId()).orElse(null);
        NotificationDTO notificationDTO = new NotificationDTO();
        BookingConfirmationEmailDTO bookingConfirmationEmailDTO = new BookingConfirmationEmailDTO();
        bookingConfirmationEmailDTO.setBookingGroupCode(bookingGroup.getBookingGroupCode());
        bookingConfirmationEmailDTO.setHotelName(hotel.getName());
        bookingConfirmationEmailDTO.setHotelAddress(hotel.getAddress());
        bookingConfirmationEmailDTO.setContact(hotel.getPhone() == null ? partnerUser.getPhoneNumber() : hotel.getPhone());
        bookingConfirmationEmailDTO.setCheckInDate(bookingGroup.getRoomBookings().get(0).getCheckIn());
        bookingConfirmationEmailDTO.setCheckOutDate(bookingGroup.getRoomBookings().get(0).getCheckOut());
        bookingConfirmationEmailDTO.setNumberOfGuests(bookingGroup.getRoomBookings().get(0).getNumberOfGuests());
        bookingConfirmationEmailDTO.setTotalPrice(bookingGroup.getTotalPrice());
        bookingConfirmationEmailDTO.setPaidPrice(paidPrice);
        if (customerUser != null) {
            notificationDTO.setReceiverName(customerUser.getName());
            notificationDTO.setEmail(customerUser.getEmail());
            notificationDTO.setMobileNumber(customerUser.getPhoneNumber());
            notificationDTO.setNotificationEventType(notificationEventType);
            Map<String, Object> payloadMap = mapper.convertValue(bookingConfirmationEmailDTO, new TypeReference<>() {
            });
            notificationDTO.setPayload(payloadMap);
            notificationPublisher.publishNotification(notificationDTO);
        }
        else
            log.error("Could not find customer details while sending hotel booking/request confirmation notification");
    }

    public PaginatedResponse<CombinedBookingResponseDTO> getAllBookingsOfUser(String uid, int page, int size, List<BookingStatus> statuses) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<BookingGroup> bookingGroupPage;
        if (statuses != null) {
            bookingGroupPage = bookingGroupRepo.findByUserIdAndStatusIn(uid, statuses, pageable);
        } else {
            bookingGroupPage = bookingGroupRepo.findByUserId(uid, pageable);
        }
        if (bookingGroupPage.isEmpty()) throw new ResourceNotFoundException("No booking found under user");
        List<CombinedBookingResponseDTO> content = bookingGroupPage.getContent().stream().map(bookingMapper::toCombinedBookingResponseDTOWithDetails).toList();
        PaginatedResponse<CombinedBookingResponseDTO> response = new PaginatedResponse<>();
        response.setContent(content);
        response.setPageNumber(page);
        response.setPageSize(size);
        response.setTotalElements(bookingGroupPage.getTotalElements());
        response.setTotalPages(bookingGroupPage.getTotalPages());
        response.setLast(bookingGroupPage.isLast());
        return response;
    }

    @Transactional
    public void cancelBookings(BookingCancelRequestDTO request, String uid) {
        try {
            BookingGroup bookingGroup = bookingGroupRepo.findByBookingGroupCode(request.getBookingGroupCode()).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
            if (!bookingGroup.getUserId().equals(uid))
                throw new UnAuthorizedAccessException("This booking does not belong to the user");
            // Check if already cancelled
            if (bookingGroup.getStatus() == BookingStatus.CANCELLED || bookingGroup.getStatus() == BookingStatus.REJECTED || bookingGroup.getStatus() == BookingStatus.EXPIRED)
                throw new InvalidRequestException("This booking has already been cancelled");
            // Cancel only if confirmed
            if (bookingGroup.getStatus() != BookingStatus.CONFIRMED && bookingGroup.getStatus() != BookingStatus.AWAITING_ADMIN_CONFIRMATION && bookingGroup.getStatus() != BookingStatus.AWAITING_CUSTOMER_PAYMENT)
                throw new InvalidRequestException("Only paid rooms can be cancelled");
            if (bookingGroup.getStatus() == BookingStatus.AWAITING_CUSTOMER_PAYMENT && LocalDateTime.now().isAfter(bookingGroup.getExpiryAt()))
                throw new InvalidRequestException("Your booking request has expired");

            List<HotelBookingPayment> hotelBookingPayments = bookingGroup.getPayments();
            // Determine refund eligibility
            List<RoomBookingV2> bookings = bookingGroup.getRoomBookings();
            LocalDate earliestCheckIn = bookings.stream().sorted(Comparator.comparing(RoomBookingV2::getCheckIn)).findFirst().map(RoomBookingV2::getCheckIn).orElseThrow(() -> new BookingProcessingException("Invalid room bookings"));
            int totalBookedRooms = 0;
            BookingStatus initialBookingStatus = bookingGroup.getStatus();
            // Cancel each room booking and update ledger if Confirmed earlier than it will go from confirm to cancelled or it will go from payment authorized to cancelled
            if (bookingGroup.getStatus() == BookingStatus.AWAITING_CUSTOMER_PAYMENT || bookingGroup.getStatus() == BookingStatus.AWAITING_ADMIN_CONFIRMATION) {
                for (RoomBookingV2 booking : bookings) {
                    totalBookedRooms += booking.getNumberOfRooms();
                    booking.setStatus(BookingStatus.CANCELLED);
                    booking.setCancelledRooms(booking.getNumberOfRooms());
                    List<LocalDate> dates = booking.getCheckIn().datesUntil(booking.getCheckOut()).toList();
                    for (LocalDate date : dates) {
                        // Remove from PAYMENT_AUTHORIZED
                        roomBookingLedgeV2rRepo.upsertLedger(booking.getRoom().getId(), booking.getId(), date, -booking.getNumberOfRooms(), LedgerStatus.PAYMENT_AUTHORIZED.name());
                        // Add to CANCELLED
                        roomBookingLedgeV2rRepo.upsertLedger(booking.getRoom().getId(), booking.getId(), date, booking.getNumberOfRooms(), LedgerStatus.CANCELLED.name());
                    }
                }
            } else {
                for (RoomBookingV2 booking : bookings) {
                    totalBookedRooms += booking.getNumberOfRooms();
                    booking.setStatus(BookingStatus.CANCELLED);
                    booking.setCancelledRooms(booking.getNumberOfRooms());
                    List<LocalDate> dates = booking.getCheckIn().datesUntil(booking.getCheckOut()).toList();
                    for (LocalDate date : dates) {
                        // Remove from CONFIRMED
                        roomBookingLedgeV2rRepo.upsertLedger(booking.getRoom().getId(), booking.getId(), date, -booking.getNumberOfRooms(), LedgerStatus.CONFIRMED.name());
                        // Add to CANCELLED
                        roomBookingLedgeV2rRepo.upsertLedger(booking.getRoom().getId(), booking.getId(), date, booking.getNumberOfRooms(), LedgerStatus.CANCELLED.name());
                    }
                }
            }
            // Update booking group status
            bookingGroup.setStatus(BookingStatus.CANCELLED);
            bookingGroupRepo.save(bookingGroup);
            // Save cancellation reason (if provided)
            BookingCancellationLog logEntry = BookingCancellationLog.builder()
                    .bookingGroup(bookingGroup)
                    .cancelledBy(uid)
                    .cancelledRooms(totalBookedRooms)
                    .reason(request.getCancelReason())
                    .cancelledAt(LocalDateTime.now())
                    .build();
            bookingCancellationLogRepo.save(logEntry);
            //issue refund and keep entries
            double refundAmount = 0.0;
            boolean eligibleForRefund = true;
            if (initialBookingStatus == BookingStatus.CONFIRMED) {
                /* Currently the refund policy is full refund if canceled on or before 10 days, this rule applies to only confirm bookings*/
                eligibleForRefund = LocalDate.now().isBefore(earliestCheckIn.minusDays(FULL_HOTEL_REFUND_LIMIT));
                if (eligibleForRefund) {
                    log.info("Issuing refund for full amount and booking code: {}", bookingGroup.getBookingGroupCode());
                    List<HotelRefund> hotelRefunds = new ArrayList<>();
                    for (HotelBookingPayment hotelBookingPayment : hotelBookingPayments) {
                        //todo:work around if one refund got some issue stop or retry
                        Refund refund = razorpayUtil.createRefund((int) hotelBookingPayment.getAmount() * 100, hotelBookingPayment.getRazorpayPaymentId(), "HOTEL");
                        HotelRefund hotelRefund = new HotelRefund();
                        hotelRefund.setBookingGroupCode(bookingGroup.getBookingGroupCode());
                        hotelRefund.setRazorpayPaymentId(hotelBookingPayment.getRazorpayPaymentId());
                        hotelRefund.setRefundAmount(hotelBookingPayment.getAmount());
                        hotelRefund.setRazorpayRefundId(refund.get("id"));
                        hotelRefund.setStatus(RefundStatus.INITIATED);
                        hotelRefunds.add(hotelRefund);
                        refundAmount += hotelBookingPayment.getAmount();
                    }
                    hotelRefundRepo.saveAll(hotelRefunds);
                }
                else
                    log.info("No refund for booking code: {}, exceeded refund limit", bookingGroup.getBookingGroupCode());
            } else {
                List<HotelRefund> hotelRefunds = new ArrayList<>();
                log.info("Issuing refund for token amount and booking code: {}", bookingGroup.getBookingGroupCode());
                for (HotelBookingPayment hotelBookingPayment : hotelBookingPayments) {
                    if (hotelBookingPayment.getPaymentType() == PaymentType.TOKEN) {
                        Refund refund = razorpayUtil.createRefund((int) hotelBookingPayment.getAmount() * 100, hotelBookingPayment.getRazorpayPaymentId(), "HOTEL");
                        HotelRefund hotelRefund = new HotelRefund();
                        hotelRefund.setBookingGroupCode(bookingGroup.getBookingGroupCode());
                        hotelRefund.setRazorpayPaymentId(hotelBookingPayment.getRazorpayPaymentId());
                        hotelRefund.setRefundAmount(hotelBookingPayment.getAmount());
                        hotelRefund.setRazorpayRefundId(refund.get("id"));
                        hotelRefund.setStatus(RefundStatus.INITIATED);
                        hotelRefunds.add(hotelRefund);
                        refundAmount += hotelBookingPayment.getAmount();
                    }
                }
                hotelRefundRepo.saveAll(hotelRefunds);
            }
            sendBookingCancellationNotification(bookingGroup, eligibleForRefund, refundAmount);
        } catch (InvalidRequestException | UnAuthorizedAccessException e) {
            log.error("Error cancelling booking: {}", e.getMessage());
            throw e;
        } catch (RazorpayException e) {
            //todo: need check how to determine if the wallet balance is low
            log.error("Razorpay refund creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("UnexpectedError cancelling booking: {}", e.getMessage());
            throw new BookingProcessingException("Unexpected error cancelling booking");
        }
    }
    private void sendBookingCancellationNotification(BookingGroup bookingGroup, boolean eligibleForRefund, double refundAmount) {
        BookingCancellationEmailDTO bookingCancellationEmailDTO = new BookingCancellationEmailDTO();
        bookingCancellationEmailDTO.setBookingId(bookingGroup.getBookingGroupCode());
        bookingCancellationEmailDTO.setHotelName(bookingGroup.getHotel().getName());
        bookingCancellationEmailDTO.setHotelAddress(bookingGroup.getHotel().getAddress());
        bookingCancellationEmailDTO.setCheckInDate(bookingGroup.getRoomBookings().get(0).getCheckIn());
        bookingCancellationEmailDTO.setCheckOutDate(bookingGroup.getRoomBookings().get(0).getCheckOut());
        bookingCancellationEmailDTO.setEligibleForRefund(eligibleForRefund);
        bookingCancellationEmailDTO.setRefundAmount(refundAmount);
        User customer = userRepo.findById(bookingGroup.getUserId()).orElse(null);
        NotificationDTO notificationDTO = new NotificationDTO();
        if(customer != null) {
            notificationDTO.setReceiverName(customer.getName());
            notificationDTO.setEmail(customer.getEmail());
            notificationDTO.setMobileNumber(customer.getPhoneNumber());
            notificationDTO.setNotificationEventType(NotificationEventType.HOTEL_BOOKING_CANCELLED);
            Map<String, Object> payloadMap = mapper.convertValue(bookingCancellationEmailDTO, new TypeReference<>() {
            });
            notificationDTO.setPayload(payloadMap);
            notificationPublisher.publishNotification(notificationDTO);
        }
        else
            log.error("Could not find customer details while sending hotel booking cancellation notification");
    }

    public void updateRefundStatus(String refundId, String paymentId,RefundStatus refundStatus, String reason) {
        HotelRefund hotelRefund = hotelRefundRepo.findByRazorpayRefundId(refundId).orElseThrow(() -> new ResourceNotFoundException("Refund record not found"));
        if(!hotelRefund.getRazorpayPaymentId().equals(paymentId))
            throw new InvalidRequestException("Payment id mismatch");
        hotelRefund.setStatus(refundStatus);
        if (reason != null)
            hotelRefund.setFailureReason(reason);
        hotelRefundRepo.save(hotelRefund);
        sendRefundCompleteNotification(hotelRefund);
    }
    private void sendRefundCompleteNotification(HotelRefund hotelRefund) {
        BookingGroup bookingGroup = bookingGroupRepo.findByBookingGroupCode(hotelRefund.getBookingGroupCode()).orElse(null);
        if(bookingGroup != null) {
            List<HotelRefund> hotelRefunds = hotelRefundRepo.findAllByBookingGroupCode(hotelRefund.getBookingGroupCode());
            boolean allCompleted = true;
            boolean allFailed = true;
            boolean noInitiated = true;
            for (HotelRefund refund : hotelRefunds) {
                RefundStatus status = refund.getStatus();
                if (status != RefundStatus.COMPLETED)
                    allCompleted = false;
                if (status != RefundStatus.FAILED)
                    allFailed = false;
                if (status == RefundStatus.INITIATED)
                    noInitiated = false;
                // Early exit if all three are already false
                if (!allCompleted && !allFailed && !noInitiated)
                    break;
            }
            if(noInitiated) {
                HotelRefundDTO hotelRefundDTO = new HotelRefundDTO();
                hotelRefundDTO.setBookingGroupCode(hotelRefund.getBookingGroupCode());
                hotelRefundDTO.setRefundAmount(hotelRefunds.stream().mapToDouble(HotelRefund::getRefundAmount).sum());
                if(allCompleted) {
                    log.info("Hotel refund completed successfully, Booking code: {}", bookingGroup.getBookingGroupCode());
                    hotelRefundDTO.setStatus(RefundStatus.COMPLETED);
                }
                else if(allFailed) {
                    log.error("Hotel refund failed, Booking code: {}", bookingGroup.getBookingGroupCode());
                    hotelRefundDTO.setStatus(RefundStatus.FAILED);
                    hotelRefundDTO.setFailureReason(combineFailureReasons(hotelRefunds));
                }
                else {
                    log.error("Hotel refund partially failed, Booking code: {}", bookingGroup.getBookingGroupCode());
                    hotelRefundDTO.setStatus(RefundStatus.PARTIALLY_FAILED);
                    hotelRefundDTO.setFailureReason(combineFailureReasons(hotelRefunds));
                    hotelRefundDTO.setFailedAmount(hotelRefunds.stream().filter(refund -> refund.getStatus() == RefundStatus.FAILED).mapToDouble(HotelRefund::getRefundAmount).sum());
                }
                Map<String, Object> payloadMap = mapper.convertValue(hotelRefundDTO, new TypeReference<>() {
                });

                User customer = userRepo.findById(bookingGroup.getUserId()).orElse(null);
                if (customer != null) {
                    NotificationDTO notificationDTO = new NotificationDTO();
                    notificationDTO.setReceiverName(customer.getName());
                    notificationDTO.setEmail(customer.getEmail());
                    notificationDTO.setMobileNumber(customer.getPhoneNumber());
                    notificationDTO.setNotificationEventType(NotificationEventType.HOTEL_REFUND_COMPLETED);
                    notificationDTO.setPayload(payloadMap);
                    notificationPublisher.publishNotification(notificationDTO);
                } else
                    log.error("Could not find customer details while sending hotel refund completion notification");
            } else
                log.info("Skipping mail sending as whole refund is not completed. Booking Code: {}", bookingGroup.getBookingGroupCode());
        }
        else
            log.error("Could not find booking details while sending hotel refund completion notification");
    }

    private String combineFailureReasons(@NotNull List<HotelRefund> hotelRefunds) {
        return hotelRefunds.stream()
                .map(HotelRefund::getFailureReason)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collector.of(
                        ArrayList<String>::new,
                        List::add,
                        (left, right) -> {
                            left.addAll(right);
                            return left;
                        },
                        reasons -> {
                            if (reasons.isEmpty()) {
                                return "";
                            } else if (reasons.size() == 1) {
                                return reasons.get(0);
                            } else if (reasons.size() == 2) {
                                return reasons.get(0) + " and " + reasons.get(1);
                            } else {
                                return String.join(", ", reasons.subList(0, reasons.size() - 1))
                                        + ", and " + reasons.get(reasons.size() - 1);
                            }
                        }
                ));
    }

    public CancelStatusResponse getRefundStatus(String uid, String bookingGroupCode) {
        BookingGroup bookingGroup = bookingGroupRepo.findByBookingGroupCode(bookingGroupCode).orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!bookingGroup.getUserId().equals(uid))
            throw new UnAuthorizedAccessException("This booking does not belong to the user");
        if (bookingGroup.getStatus() != BookingStatus.CANCELLED && bookingGroup.getStatus() != BookingStatus.REJECTED)
            throw new InvalidRequestException("This booking is not cancelled");
        BookingCancellationLog bookingCancellationLog = bookingCancellationLogRepo.findByBookingGroup(bookingGroup).orElseThrow(() -> new ResourceNotFoundException("Booking cancellation log not found"));
        List<HotelRefund> hotelRefunds = hotelRefundRepo.findAllByBookingGroupCode(bookingGroupCode);
        if(hotelRefunds == null || hotelRefunds.isEmpty())
            throw new ResourceNotFoundException("Hotel refund record not found");
        RefundStatus combinedRefundStatus = getCombinedRefundStatus(hotelRefunds);
        double refundAmount = 0.0;
        double refundPending = hotelRefunds.stream().mapToDouble(HotelRefund::getRefundAmount).sum();
        double refundFailed = 0.0;
        String failureReason = null;
        switch (combinedRefundStatus) {
            case COMPLETED -> {
                refundAmount = refundPending;
                refundPending = 0.0;
            }
            case PARTIALLY_COMPLETED -> {
                refundAmount = hotelRefunds.stream().filter(hotelRefund -> hotelRefund.getStatus() == RefundStatus.COMPLETED).mapToDouble(HotelRefund::getRefundAmount).sum();
                refundPending -= refundAmount;
            }
            case PARTIALLY_FAILED -> {
                refundAmount = hotelRefunds.stream().filter(hotelRefund -> hotelRefund.getStatus() == RefundStatus.COMPLETED).mapToDouble(HotelRefund::getRefundAmount).sum();
                refundFailed = hotelRefunds.stream().filter(hotelRefund -> hotelRefund.getStatus() == RefundStatus.FAILED).mapToDouble(HotelRefund::getRefundAmount).sum();
                refundPending = refundPending - refundAmount - refundFailed;
                failureReason = combineFailureReasons(hotelRefunds);
            }
            case FAILED -> {
                refundFailed = refundPending;
                refundPending = 0.0;
                failureReason = combineFailureReasons(hotelRefunds);
            }
        }
        CancelStatusResponse cancelStatusResponse = new CancelStatusResponse();
        cancelStatusResponse.setRefundStatus(combinedRefundStatus);
        cancelStatusResponse.setCancelReason(bookingCancellationLog.getReason());
        cancelStatusResponse.setCancelAt(bookingCancellationLog.getCancelledAt());
        cancelStatusResponse.setRefundAmount(refundAmount);
        cancelStatusResponse.setRefundPending(refundPending);
        cancelStatusResponse.setRefundFailed(refundFailed);
        cancelStatusResponse.setFailureReason(failureReason);

        return cancelStatusResponse;
    }

    private RefundStatus getCombinedRefundStatus(List<HotelRefund> hotelRefunds) {
        RefundStatus combinedStatus;
        boolean hasInitialized = false;
        boolean hasCompleted = false;
        boolean hasFailed = false;
        for (HotelRefund refund : hotelRefunds) {
            switch (refund.getStatus()) {
                case INITIATED:
                    hasInitialized = true;
                    break;
                case COMPLETED:
                    hasCompleted = true;
                    break;
                case FAILED:
                    hasFailed = true;
                    break;
            }
        }
        if (hasFailed && !hasInitialized && !hasCompleted) {
            combinedStatus = RefundStatus.FAILED;
        } else if (hasCompleted && !hasInitialized && !hasFailed) {
            combinedStatus = RefundStatus.COMPLETED;
        } else if (hasInitialized && !hasCompleted && !hasFailed) {
            combinedStatus = RefundStatus.INITIATED;
        } else if (hasFailed) {
            combinedStatus = RefundStatus.PARTIALLY_FAILED;
        } else if (hasCompleted) {
            combinedStatus = RefundStatus.PARTIALLY_COMPLETED;
        } else {
            throw new IllegalStateException("Unexpected status combination");
        }
        return combinedStatus;
    }

}
