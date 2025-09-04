package com.inohub.travel.adminservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inohub.travel.adminservice.dto.AwaitingCarPackageBookingDTO;
import com.inohub.travel.adminservice.dto.CarPackageBookingPaymentRequestDTO;
import com.inohub.travel.adminservice.dto.HotelBookingPaymentRequestDTO;
import com.inohub.travel.adminservice.mapper.AwaitingCarPackageBookingMapper;
import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarPackageBooking;
import com.inohub.travel.carservice.entity.CarPackageBookingPayments;
import com.inohub.travel.carservice.entity.CarType;
import com.inohub.travel.carservice.repo.CarPackageBookingPaymentsRepo;
import com.inohub.travel.carservice.repo.CarPackageBookingRepo;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.enums.PaymentStatus;
import com.inohub.travel.common.enums.PaymentType;
import com.inohub.travel.common.exception.BookingAlreadyConfirmed;
import com.inohub.travel.common.exception.BookingProcessingException;
import com.inohub.travel.common.exception.PaymentProcessingException;
import com.inohub.travel.common.exception.ResourceNotFoundException;
import com.inohub.travel.common.util.RazorpayUtil;
import com.inohub.travel.hotelservice.entity.HotelBookingPayment;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.profileservice.entity.User;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.inohub.travel.common.constants.AppConstants.FINAL_BOOKING_EXPIRY_DURATION;
import static com.inohub.travel.common.enums.NotificationEventType.CAR_PACKAGE_FINAL_PAYMENT_REQUEST;
import static com.inohub.travel.common.enums.NotificationEventType.HOTEL_BOOKING_FINAL_PAYMENT_REQUEST;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCarPackageBookingService {
    private final CarPackageBookingRepo carPackageBookingRepo;
    private final AwaitingCarPackageBookingMapper awaitingCarPackageBookingMapper;
    private final RazorpayUtil razorpayUtil;
    private final CarPackageBookingPaymentsRepo carPackageBookingPaymentsRepo;
    private final ObjectMapper mapper;
    private final NotificationPublisher notificationPublisher;

    public long countAwaitingCarPackageBookings() {
        return carPackageBookingRepo.countPackageBookingByStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
    }

    @Transactional
    public List<AwaitingCarPackageBookingDTO> getAwaitingCarPackageBookings() {
        List<CarPackageBooking> carPackageBookings = carPackageBookingRepo.findAllByStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
        return carPackageBookings.stream().map(awaitingCarPackageBookingMapper::toAwaitingCarPackageBookingDTO).toList();
    }

    @Transactional
    public void confirmCarPackageBooking(long bookingId) {
        try {
            CarPackageBooking carPackageBooking = carPackageBookingRepo.findById(bookingId).orElseThrow(() -> new ResourceNotFoundException("Car package booking not found"));
            if (!BookingStatus.AWAITING_ADMIN_CONFIRMATION.equals(carPackageBooking.getStatus()))
                throw new BookingAlreadyConfirmed("This booking has already been confirmed by another admin");
            List<CarPackageBookingPayments> carPackageBookingPayments = carPackageBooking.getCarPackageBookingPayments();
            double dueAmount = carPackageBooking.getTotalPrice() - carPackageBookingPayments.stream().mapToDouble(CarPackageBookingPayments::getAmount).sum();
            Order razorpayOrder = razorpayUtil.createOrder((int) (dueAmount * 100), "INR", carPackageBooking.getBookingGroupCode(), "CAR-PACKAGE", PaymentType.FINAL);
            //create final payment order and payment entry
            CarPackageBookingPayments carPackageBookingPayment = new CarPackageBookingPayments();
            carPackageBookingPayment.setAmount(dueAmount);
            carPackageBookingPayment.setPaymentType(PaymentType.FINAL);
            carPackageBookingPayment.setRazorpayOrderId(razorpayOrder.get("id"));
            carPackageBookingPayment.setStatus(PaymentStatus.PENDING);
            carPackageBookingPayment.setCarPackageBooking(carPackageBooking);

            carPackageBooking.setStatus(BookingStatus.AWAITING_CUSTOMER_PAYMENT);
            carPackageBooking.setExpiryAt(LocalDateTime.now().plus(FINAL_BOOKING_EXPIRY_DURATION));
            //save bookingGroup
            carPackageBookingRepo.save(carPackageBooking);
            carPackageBookingPaymentsRepo.save(carPackageBookingPayment);
            sendCarPackageBookingAdminConfirmationNotification(carPackageBooking,carPackageBookingPayment);

        } catch (ResourceNotFoundException e) {
            log.error(e.getMessage());
            throw e;
        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during booking confirmation by admin", e);
            throw new BookingProcessingException("An unexpected error occurred while confirming the booking. Please try again.");
        }
    }

    private void sendCarPackageBookingAdminConfirmationNotification(CarPackageBooking carPackageBooking, CarPackageBookingPayments carPackageBookingPayment) {
        User customerUser = carPackageBooking.getUser();
        CarPackage carPackage = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarPackage();
        CarType carType = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarType();
        NotificationDTO notificationDTO = new NotificationDTO();
        CarPackageBookingPaymentRequestDTO carPackageBookingPaymentRequestDTO = new CarPackageBookingPaymentRequestDTO();
        carPackageBookingPaymentRequestDTO.setBookingGroupCode(carPackageBooking.getBookingGroupCode());
        carPackageBookingPaymentRequestDTO.setPackageName(carPackage.getTitle());
        carPackageBookingPaymentRequestDTO.setCarType(carType.getCarName());
        carPackageBookingPaymentRequestDTO.setJourneyStartDate(carPackageBooking.getJourneyStartDate());
        carPackageBookingPaymentRequestDTO.setDurationDays(carPackage.getDurationDays());
        carPackageBookingPaymentRequestDTO.setDuePrice(carPackageBookingPayment.getAmount());
        carPackageBookingPaymentRequestDTO.setTotalPrice(carPackageBooking.getTotalPrice());
        carPackageBookingPaymentRequestDTO.setRazorPayOrderId(carPackageBookingPaymentRequestDTO.getRazorPayOrderId());
        if(customerUser != null) {
            notificationDTO.setReceiverName(customerUser.getName());
            notificationDTO.setEmail(customerUser.getEmail());
            notificationDTO.setMobileNumber(customerUser.getPhoneNumber());
            notificationDTO.setNotificationEventType(CAR_PACKAGE_FINAL_PAYMENT_REQUEST);
            Map<String, Object> payloadMap = mapper.convertValue(carPackageBookingPaymentRequestDTO, new TypeReference<>() {
            });
            notificationDTO.setPayload(payloadMap);
        }
        else
            log.error("Could not find customer details while sending car package final payment request notification");
    }
}
