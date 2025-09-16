package com.inohub.travel.adminservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inohub.travel.adminservice.dto.AdminCarDetailsDTO;
import com.inohub.travel.adminservice.dto.AdminCarPackageCancelNotificationDTO;
import com.inohub.travel.adminservice.dto.AwaitingCarPackageBookingDTO;
import com.inohub.travel.adminservice.dto.CarPackageBookingPaymentRequestDTO;
import com.inohub.travel.adminservice.mapper.AdminCarDetailsMapper;
import com.inohub.travel.adminservice.mapper.AwaitingCarPackageBookingMapper;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.repo.CarPackageBookingPaymentsRepo;
import com.inohub.travel.carservice.repo.CarPackageBookingRepo;
import com.inohub.travel.carservice.repo.CarPackageCancellationLogRepo;
import com.inohub.travel.carservice.repo.CarPackageRefundRepo;
import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.enums.*;
import com.inohub.travel.common.exception.BookingAlreadyConfirmed;
import com.inohub.travel.common.exception.BookingProcessingException;
import com.inohub.travel.common.exception.PaymentProcessingException;
import com.inohub.travel.common.exception.ResourceNotFoundException;
import com.inohub.travel.common.util.RazorpayUtil;
import com.inohub.travel.notificationservice.dto.NotificationDTO;
import com.inohub.travel.notificationservice.pubsub.NotificationPublisher;
import com.inohub.travel.partnerservice.entity.CarDetails;
import com.inohub.travel.partnerservice.entity.PartnerCarPackageBooking;
import com.inohub.travel.partnerservice.mapper.CarDetailsMapper;
import com.inohub.travel.partnerservice.repository.CarDetailsRepo;
import com.inohub.travel.partnerservice.repository.PartnerCarPackageBookingRepo;
import com.inohub.travel.profileservice.entity.User;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static com.inohub.travel.common.constants.AppConstants.FINAL_BOOKING_EXPIRY_DURATION;
import static com.inohub.travel.common.enums.NotificationEventType.*;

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
    private final CarPackageCancellationLogRepo carPackageCancellationLogRepo;
    private final CarPackageRefundRepo carPackageRefundRepo;

    private final CarDetailsRepo carDetailsRepo;
    private final PartnerCarPackageBookingRepo partnerCarPackageBookingRepo;
    private final AdminCarDetailsMapper adminCarDetailsMapper;

    public long countAwaitingCarPackageBookings() {
        return carPackageBookingRepo.countPackageBookingByStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
    }

    @Transactional
    public List<AwaitingCarPackageBookingDTO> getAwaitingCarPackageBookings() {
        List<CarPackageBooking> carPackageBookings = carPackageBookingRepo.findAllByStatus(BookingStatus.AWAITING_ADMIN_CONFIRMATION);
        return carPackageBookings.stream().map(awaitingCarPackageBookingMapper::toAwaitingCarPackageBookingDTO).toList();
    }

    @Transactional
    public void confirmCarPackageBooking(long bookingId, long carId) {
        try {
            CarPackageBooking carPackageBooking = carPackageBookingRepo.findById(bookingId).orElseThrow(() -> new ResourceNotFoundException("Car package booking not found"));
            CarDetails carDetails = carDetailsRepo.findById(carId).orElseThrow(() -> new ResourceNotFoundException("Car not found"));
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

            //create partner booking record
            PartnerCarPackageBooking partnerCarPackageBooking = new PartnerCarPackageBooking();
            partnerCarPackageBooking.setCar(carDetails);
            partnerCarPackageBooking.setCarPackageBooking(carPackageBooking);
            partnerCarPackageBooking.setStartDate(carPackageBooking.getJourneyStartDate());
            partnerCarPackageBooking.setEndDate(carPackageBooking.getJourneyEndDate());
            partnerCarPackageBooking.setStatus(LedgerStatus.PAYMENT_AUTHORIZED);
            partnerCarPackageBookingRepo.save(partnerCarPackageBooking);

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
            notificationPublisher.publishNotification(notificationDTO);
        }
        else
            log.error("Could not find customer details while sending car package final payment request notification");
    }

    @Transactional
    public void cancelBooking(long bookingId, String reason, String tokenUid) {
        try {
            CarPackageBooking carPackageBooking = carPackageBookingRepo.findById(bookingId).orElseThrow(()-> new ResourceNotFoundException("Car package booking not found"));
            if (!BookingStatus.AWAITING_ADMIN_CONFIRMATION.equals(carPackageBooking.getStatus()))
                throw new BookingAlreadyConfirmed("This booking has already been processed");
            CarPackageBookingPayments carPackageBookingPayments = carPackageBooking.getCarPackageBookingPayments().stream().filter(p -> p.getPaymentType() == PaymentType.TOKEN).findFirst().orElse(null);
            //update the bookings and ledger
            carPackageBooking.setStatus(BookingStatus.REJECTED);
            carPackageBookingRepo.save(carPackageBooking);
            CarPackageCancellationLog logEntry = CarPackageCancellationLog.builder()
                    .carPackageBooking(carPackageBooking)
                    .cancelledBy(tokenUid)
                    .reason(reason)
                    .cancelledAt(LocalDateTime.now())
                    .build();
            carPackageCancellationLogRepo.save(logEntry);
            CarPackageRefund carPackageRefund = null;
            if (carPackageBookingPayments == null)
                log.error("Could not find token payment details for booking id {}", bookingId);
            else {
                Refund refund = razorpayUtil.createRefund((int) carPackageBookingPayments.getAmount() * 100, carPackageBookingPayments.getRazorpayPaymentId(), "CAR-PACKAGE");
                carPackageRefund = new CarPackageRefund();
                carPackageRefund.setBookingGroupCode(carPackageBooking.getBookingGroupCode());
                carPackageRefund.setRazorpayPaymentId(carPackageBookingPayments.getRazorpayPaymentId());
                carPackageRefund.setRazorpayRefundId(refund.get("id"));
                carPackageRefund.setRefundAmount(carPackageBookingPayments.getAmount());
                carPackageRefund.setStatus(RefundStatus.INITIATED);
                carPackageRefundRepo.save(carPackageRefund);
            }
            //send notification
            sendRejectedCarPackageBookingNotification(carPackageBooking, carPackageRefund);
        } catch (RazorpayException e) {
            //todo: need check how to determine if the wallet balance is low
            log.error("Razorpay refund creation failed: {}", e.getMessage());
            throw new PaymentProcessingException(e.getMessage());
        } catch (Exception e) {
            log.error("UnexpectedError cancelling booking: {}", e.getMessage());
            throw new BookingProcessingException("Unexpected error rejecting car package booking");
        }
    }

    private void sendRejectedCarPackageBookingNotification(CarPackageBooking carPackageBooking, CarPackageRefund carPackageRefund) {
        CarPackage carPackage = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarPackage();
        User customerUser = carPackageBooking.getUser();
        AdminCarPackageCancelNotificationDTO adminCancelNotificationDTO = new AdminCarPackageCancelNotificationDTO();
        adminCancelNotificationDTO.setBookingId(carPackageBooking.getBookingGroupCode());
        adminCancelNotificationDTO.setPackageName(carPackage.getTitle());
        adminCancelNotificationDTO.setDestination(carPackage.getDestination().getName() + ", " + carPackage.getDestination().getState());
        adminCancelNotificationDTO.setDurationDays(carPackage.getDurationDays());
        adminCancelNotificationDTO.setStartDate(carPackageBooking.getJourneyStartDate());
        if(carPackageRefund != null)
            adminCancelNotificationDTO.setRefundAmount(carPackageRefund.getRefundAmount());
        NotificationDTO notificationDTO = new NotificationDTO();
        if (customerUser != null) {
            notificationDTO.setReceiverName(customerUser.getName());
            notificationDTO.setEmail(customerUser.getEmail());
            notificationDTO.setMobileNumber(customerUser.getPhoneNumber());
            notificationDTO.setNotificationEventType(CAR_PACKAGE_CANCELLED_BY_ADMIN);
            Map<String, Object> payloadMap = mapper.convertValue(adminCancelNotificationDTO, new TypeReference<>() {});
            notificationDTO.setPayload(payloadMap);
            notificationPublisher.publishNotification(notificationDTO);
        }
        else
            log.error("Could not find customer details while sending hotel request rejection notification");

    }

    public PaginatedResponse<AdminCarDetailsDTO> searchCarPackageBooking(Long bookingId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        CarPackageBooking carPackageBooking = carPackageBookingRepo.findById(bookingId).orElseThrow(() -> new ResourceNotFoundException("Car package booking not found"));
        CarType carType = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarType();
        Page<CarDetails> carDetailsPage = carDetailsRepo.findAllAvailableCar(carPackageBooking.getJourneyStartDate(), carPackageBooking.getJourneyEndDate(), carType.getCarType(), carType.getCarName(), pageable);
        List<AdminCarDetailsDTO> carDetailsList = carDetailsPage.getContent().stream().map(adminCarDetailsMapper::toAdminCarDetailsDTO).toList();
        return new PaginatedResponse<>(
                carDetailsList,
                carDetailsPage.getNumber(),
                carDetailsPage.getSize(),
                carDetailsPage.getTotalElements(),
                carDetailsPage.getTotalPages(),
                carDetailsPage.isLast()
        );
    }
}
