package com.inohub.travel.adminservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inohub.travel.adminservice.dto.AdminHotelCancelNotificationDTO;
import com.inohub.travel.adminservice.dto.AwaitingHotelBookingDTO;
import com.inohub.travel.adminservice.dto.HotelBookingPaymentRequestDTO;
import com.inohub.travel.adminservice.mapper.AwaitingHotelBookingMapper;
import com.inohub.travel.common.enums.*;
import com.inohub.travel.common.exception.*;
import com.inohub.travel.common.util.RazorpayUtil;
import com.inohub.travel.hotelservice.entity.*;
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
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.inohub.travel.common.constants.AppConstants.FINAL_BOOKING_EXPIRY_DURATION;
import static com.inohub.travel.common.enums.NotificationEventType.HOTEL_BOOKING_CANCELLED_BY_ADMIN;
import static com.inohub.travel.common.enums.NotificationEventType.HOTEL_BOOKING_FINAL_PAYMENT_REQUEST;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminHotelBookingService {
    private final BookingGroupRepo bookingGroupRepo;
    private final UserRepo userRepo;
    private final RoomBookingLedgeV2rRepo roomBookingLedgeV2rRepo;
    private final BookingCancellationLogRepo bookingCancellationLogRepo;
    private final HotelBookingPaymentRepo hotelBookingPaymentRepo;
    private final AwaitingHotelBookingMapper awaitingHotelBookingMapper;
    private final RazorpayUtil razorpayUtil;

    private final ObjectMapper mapper;
    private final NotificationPublisher notificationPublisher;
    private final HotelRefundRepo hotelRefundRepo;

    public long countAwaitingHotelBookings() {
        return bookingGroupRepo.countBookingGroupByStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
    }

    public List<AwaitingHotelBookingDTO> getAwaitingHotelBookings() {
        List<BookingGroup> bookingGroupList = bookingGroupRepo.findBookingGroupByStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
        return bookingGroupList.stream().map(awaitingHotelBookingMapper::toAwaitingHotelBookingDTOWithAll).toList();
    }

    @Transactional
    public void confirmBooking(long bookingId) {
        try {
            BookingGroup bookingGroup = bookingGroupRepo.findById(bookingId)
                    .orElseThrow(() -> new ResourceNotFoundException("Booking group not found"));
            if (!BookingStatus.AWAITING_ADMIN_CONFIRMATION.equals(bookingGroup.getStatus()))
                throw new BookingAlreadyConfirmed("This booking has already been confirmed and payment captured by another admin");
            List<HotelBookingPayment> bookingPayments = bookingGroup.getPayments();
            double dueAmount = bookingGroup.getTotalPrice() - bookingPayments.stream().mapToDouble(HotelBookingPayment::getAmount).sum();
            Order razorpayOrder = razorpayUtil.createOrder((int) (dueAmount * 100), "INR", bookingGroup.getBookingGroupCode(), "HOTEL", PaymentType.FINAL);
            //create final payment order and payment entry
            HotelBookingPayment hotelBookingPayment = new HotelBookingPayment();
            hotelBookingPayment.setAmount(dueAmount);
            hotelBookingPayment.setPaymentType(PaymentType.FINAL);
            hotelBookingPayment.setRazorpayOrderId(razorpayOrder.get("id"));
            hotelBookingPayment.setStatus(PaymentStatus.PENDING);
            hotelBookingPayment.setBookingGroup(bookingGroup);

            bookingGroup.setStatus(BookingStatus.AWAITING_CUSTOMER_PAYMENT);
            bookingGroup.setExpiryAt(LocalDateTime.now().plus(FINAL_BOOKING_EXPIRY_DURATION));
            //save bookingGroup
            Hotel hotel = bookingGroup.getHotel();
            sendHotelBookingAdminConfirmationNotification(bookingGroup, hotel, hotelBookingPayment);
            bookingGroupRepo.save(bookingGroup);
            hotelBookingPaymentRepo.save(hotelBookingPayment);
            //send a mail to customer
        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during booking confirmation by admin", e);
            throw new BookingProcessingException("An unexpected error occurred while confirming the booking. Please try again.");
        }
    }

    private void sendHotelBookingAdminConfirmationNotification (BookingGroup bookingGroup, Hotel hotel, HotelBookingPayment hotelBookingPayment) {
        User customerUser = userRepo.findById(bookingGroup.getUserId()).orElse(null);
        NotificationDTO notificationDTO = new NotificationDTO();
        HotelBookingPaymentRequestDTO hotelBookingPaymentRequestDTO = new HotelBookingPaymentRequestDTO();
        hotelBookingPaymentRequestDTO.setBookingGroupCode(bookingGroup.getBookingGroupCode());
        hotelBookingPaymentRequestDTO.setHotelName(hotel.getName());
        hotelBookingPaymentRequestDTO.setHotelAddress(hotel.getAddress());
        hotelBookingPaymentRequestDTO.setCheckInDate(bookingGroup.getRoomBookings().get(0).getCheckIn());
        hotelBookingPaymentRequestDTO.setCheckOutDate(bookingGroup.getRoomBookings().get(0).getCheckOut());
        hotelBookingPaymentRequestDTO.setNumberOfGuests(bookingGroup.getRoomBookings().get(0).getNumberOfGuests());
        hotelBookingPaymentRequestDTO.setTotalPrice(bookingGroup.getTotalPrice());
        hotelBookingPaymentRequestDTO.setDuePrice(hotelBookingPayment.getAmount());
        hotelBookingPaymentRequestDTO.setRazorPayOrderId(hotelBookingPayment.getRazorpayOrderId());
        if (customerUser != null) {
            notificationDTO.setReceiverName(customerUser.getName());
            notificationDTO.setEmail(customerUser.getEmail());
            notificationDTO.setMobileNumber(customerUser.getPhoneNumber());
            notificationDTO.setNotificationEventType(HOTEL_BOOKING_FINAL_PAYMENT_REQUEST);
            Map<String, Object> payloadMap = mapper.convertValue(hotelBookingPaymentRequestDTO, new TypeReference<>() {
            });
            notificationDTO.setPayload(payloadMap);
            notificationPublisher.publishNotification(notificationDTO);
        }
        else
            log.error("Could not find customer details while sending hotel final payment request notification");
    }

    @Transactional
    public void cancelBooking(long bookingId, String reason, String adminId) {
        try {
            BookingGroup bookingGroup = bookingGroupRepo.findById(bookingId)
                    .orElseThrow(() -> new ResourceNotFoundException("Booking group not found"));
            if (!BookingStatus.AWAITING_ADMIN_CONFIRMATION.equals(bookingGroup.getStatus()))
                throw new BookingAlreadyConfirmed("This booking has already been processed");
            List<RoomBookingV2> bookings = bookingGroup.getRoomBookings();
            HotelBookingPayment hotelBookingPayment = bookingGroup.getPayments().stream().filter(p -> p.getPaymentType() == PaymentType.TOKEN).findFirst().orElse(null);
            int totalBookedRooms = 0;
            for (RoomBookingV2 booking : bookings) {
                totalBookedRooms += booking.getNumberOfRooms();
                booking.setStatus(BookingStatus.REJECTED);
                booking.setCancelledRooms(booking.getNumberOfRooms());
                List<LocalDate> dates = booking.getCheckIn().datesUntil(booking.getCheckOut()).toList();
                for (LocalDate date : dates) {
                    // Remove from PAYMENT_AUTHORIZED
                    roomBookingLedgeV2rRepo.upsertLedger(booking.getRoom().getId(), booking.getId(), date, -booking.getNumberOfRooms(), LedgerStatus.PAYMENT_AUTHORIZED.name());
                    // Add to REJECTED
                    roomBookingLedgeV2rRepo.upsertLedger(booking.getRoom().getId(), booking.getId(), date, booking.getNumberOfRooms(), LedgerStatus.REJECTED.name());
                }
            }
            //update the bookings and ledger
            bookingGroup.setStatus(BookingStatus.REJECTED);
            bookingGroupRepo.save(bookingGroup);
            //put a cancellation log entry
            BookingCancellationLog logEntry = BookingCancellationLog.builder()
                    .bookingGroup(bookingGroup)
                    .cancelledBy(adminId)
                    .cancelledRooms(totalBookedRooms)
                    .reason(reason)
                    .cancelledAt(LocalDateTime.now())
                    .build();
            bookingCancellationLogRepo.save(logEntry);
            HotelRefund hotelRefund = null;
            if (hotelBookingPayment == null)
                log.error("Could not find token payment details for booking id {}", bookingId);
            else {
                Refund refund = razorpayUtil.createRefund((int) hotelBookingPayment.getAmount() * 100, bookingGroup.getBookingGroupCode(), hotelBookingPayment.getRazorpayPaymentId(), "HOTEL");
                hotelRefund = new HotelRefund();
                hotelRefund.setBookingGroupCode(bookingGroup.getBookingGroupCode());
                hotelRefund.setRazorpayPaymentId(hotelBookingPayment.getRazorpayPaymentId());
                hotelRefund.setRefundAmount(hotelBookingPayment.getAmount());
                hotelRefund.setRazorpayRefundId(refund.get("id"));
                hotelRefund.setStatus(RefundStatus.INITIATED);
                hotelRefundRepo.save(hotelRefund);
            }
            sendRejectedBookingNotification(bookingGroup, bookingGroup.getHotel(), hotelRefund);
        } catch (RazorpayException e) {
            //todo: need check how to determine if the wallet balance is low
            log.error("Razorpay refund creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("UnexpectedError cancelling booking: {}", e.getMessage());
            throw new BookingProcessingException("Unexpected error rejecting booking");
        }
    }
    private void sendRejectedBookingNotification(BookingGroup bookingGroup, Hotel hotel, HotelRefund hotelRefund) {
        User customerUser = userRepo.findById(bookingGroup.getUserId()).orElse(null);
        NotificationDTO notificationDTO = new NotificationDTO();
        AdminHotelCancelNotificationDTO adminCancelNotificationDTO = new AdminHotelCancelNotificationDTO();
        adminCancelNotificationDTO.setBookingId(bookingGroup.getBookingGroupCode());
        adminCancelNotificationDTO.setHotelName(hotel.getName());
        adminCancelNotificationDTO.setHotelAddress(hotel.getAddress());
        adminCancelNotificationDTO.setCheckInDate(bookingGroup.getRoomBookings().get(0).getCheckIn());
        adminCancelNotificationDTO.setCheckOutDate(bookingGroup.getRoomBookings().get(0).getCheckOut());
        if(hotelRefund != null)
            adminCancelNotificationDTO.setRefundAmount(hotelRefund.getRefundAmount());

        if (customerUser != null) {
            notificationDTO.setReceiverName(customerUser.getName());
            notificationDTO.setEmail(customerUser.getEmail());
            notificationDTO.setMobileNumber(customerUser.getPhoneNumber());
            notificationDTO.setNotificationEventType(HOTEL_BOOKING_CANCELLED_BY_ADMIN);
            Map<String, Object> payloadMap = mapper.convertValue(adminCancelNotificationDTO, new TypeReference<>() {});
            notificationDTO.setPayload(payloadMap);
            notificationPublisher.publishNotification(notificationDTO);
        }
        else
            log.error("Could not find customer details while sending hotel request rejection notification");

    }
}
